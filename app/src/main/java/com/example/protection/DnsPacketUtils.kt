package com.example.protection

import java.nio.ByteBuffer

object DnsPacketUtils {

    data class ParsedDnsQuery(
        val domainName: String,
        val ipHeaderLength: Int,
        val srcIp: ByteArray,
        val dstIp: ByteArray,
        val srcPort: Int,
        val dstPort: Int,
        val dnsPayload: ByteArray
    )

    fun parseIpv4UdpDnsQuery(packet: ByteArray, length: Int): ParsedDnsQuery? {
        if (length < 28) return null
        val version = (packet[0].toInt() ushr 4) and 0x0F
        if (version != 4) return null

        val ipHeaderLength = (packet[0].toInt() and 0x0F) * 4
        if (ipHeaderLength < 20 || length < ipHeaderLength + 8 + 12) return null

        val protocol = packet[9].toInt() and 0xFF
        if (protocol != 17) return null // UDP only

        val srcPort = ((packet[ipHeaderLength].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLength + 1].toInt() and 0xFF)
        val dstPort = ((packet[ipHeaderLength + 2].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLength + 3].toInt() and 0xFF)

        if (dstPort != 53) return null

        val udpLength = ((packet[ipHeaderLength + 4].toInt() and 0xFF) shl 8) or
            (packet[ipHeaderLength + 5].toInt() and 0xFF)
        val dnsStart = ipHeaderLength + 8
        val dnsLength = (udpLength - 8).coerceAtMost(length - dnsStart)
        if (dnsLength < 12) return null

        val dnsPayload = packet.copyOfRange(dnsStart, dnsStart + dnsLength)
        val qName = parseDnsQName(dnsPayload) ?: return null

        return ParsedDnsQuery(
            domainName = qName,
            ipHeaderLength = ipHeaderLength,
            srcIp = packet.copyOfRange(12, 16),
            dstIp = packet.copyOfRange(16, 20),
            srcPort = srcPort,
            dstPort = dstPort,
            dnsPayload = dnsPayload
        )
    }

    fun parseDnsQName(dnsPayload: ByteArray): String? {
        if (dnsPayload.size < 13) return null
        var offset = 12
        val labels = mutableListOf<String>()
        while (offset < dnsPayload.size) {
            val labelLen = dnsPayload[offset].toInt() and 0xFF
            offset++
            if (labelLen == 0) break
            if ((labelLen and 0xC0) != 0 || offset + labelLen > dnsPayload.size) {
                return null
            }
            val label = String(dnsPayload, offset, labelLen, Charsets.US_ASCII)
            labels.add(label)
            offset += labelLen
        }
        return if (labels.isEmpty()) null else labels.joinToString(".")
    }

    fun buildNxDomainDnsPayload(queryPayload: ByteArray): ByteArray {
        val response = queryPayload.copyOf()
        if (response.size >= 12) {
            // Flags: QR=1, Opcode=0, AA=0, TC=0, RD=1 -> 0x81; RA=1, Z=0, RCODE=3 (NXDOMAIN) -> 0x83
            response[2] = 0x81.toByte()
            response[3] = 0x83.toByte()
            // ANCOUNT = 0, NSCOUNT = 0, ARCOUNT = 0
            response[6] = 0
            response[7] = 0
            response[8] = 0
            response[9] = 0
            response[10] = 0
            response[11] = 0
        }
        return response
    }

    fun buildIpv4UdpResponsePacket(
        srcIp: ByteArray,
        dstIp: ByteArray,
        srcPort: Int,
        dstPort: Int,
        udpPayload: ByteArray
    ): ByteArray {
        val ipHeaderLen = 20
        val udpLen = 8 + udpPayload.size
        val totalLen = ipHeaderLen + udpLen
        val buffer = ByteArray(totalLen)

        // IPv4 header
        buffer[0] = 0x45.toByte() // Version 4, IHL 5 (20 bytes)
        buffer[1] = 0x00
        buffer[2] = ((totalLen ushr 8) and 0xFF).toByte()
        buffer[3] = (totalLen and 0xFF).toByte()
        buffer[4] = 0x00
        buffer[5] = 0x01
        buffer[6] = 0x40.toByte() // Don't fragment
        buffer[7] = 0x00
        buffer[8] = 64.toByte() // TTL
        buffer[9] = 17.toByte() // UDP
        // Checksum [10..11] filled below
        System.arraycopy(srcIp, 0, buffer, 12, 4)
        System.arraycopy(dstIp, 0, buffer, 16, 4)

        val ipChecksum = calculateIpv4HeaderChecksum(buffer, ipHeaderLen)
        buffer[10] = ((ipChecksum ushr 8) and 0xFF).toByte()
        buffer[11] = (ipChecksum and 0xFF).toByte()

        // UDP header
        buffer[20] = ((srcPort ushr 8) and 0xFF).toByte()
        buffer[21] = (srcPort and 0xFF).toByte()
        buffer[22] = ((dstPort ushr 8) and 0xFF).toByte()
        buffer[23] = (dstPort and 0xFF).toByte()
        buffer[24] = ((udpLen ushr 8) and 0xFF).toByte()
        buffer[25] = (udpLen and 0xFF).toByte()
        // UDP checksum [26..27] filled below
        System.arraycopy(udpPayload, 0, buffer, 28, udpPayload.size)

        val udpChecksum = calculateUdpChecksum(srcIp, dstIp, buffer, 20, udpLen)
        buffer[26] = ((udpChecksum ushr 8) and 0xFF).toByte()
        buffer[27] = (udpChecksum and 0xFF).toByte()

        return buffer
    }

    private fun calculateIpv4HeaderChecksum(header: ByteArray, length: Int): Int {
        var sum = 0L
        var i = 0
        while (i < length) {
            if (i != 10) {
                val word = ((header[i].toInt() and 0xFF) shl 8) or (header[i + 1].toInt() and 0xFF)
                sum += word
            }
            i += 2
        }
        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        return (sum.inv() and 0xFFFF).toInt()
    }

    private fun calculateUdpChecksum(
        srcIp: ByteArray,
        dstIp: ByteArray,
        packet: ByteArray,
        udpOffset: Int,
        udpLen: Int
    ): Int {
        var sum = 0L
        // Pseudo-header: srcIp, dstIp, zero + protocol(17), udpLen
        sum += ((srcIp[0].toInt() and 0xFF) shl 8) or (srcIp[1].toInt() and 0xFF)
        sum += ((srcIp[2].toInt() and 0xFF) shl 8) or (srcIp[3].toInt() and 0xFF)
        sum += ((dstIp[0].toInt() and 0xFF) shl 8) or (dstIp[1].toInt() and 0xFF)
        sum += ((dstIp[2].toInt() and 0xFF) shl 8) or (dstIp[3].toInt() and 0xFF)
        sum += 17L
        sum += udpLen.toLong()

        var i = 0
        while (i < udpLen) {
            if (i == 6) {
                i += 2
                continue
            }
            val b1 = packet[udpOffset + i].toInt() and 0xFF
            val b2 = if (i + 1 < udpLen) packet[udpOffset + i + 1].toInt() and 0xFF else 0
            sum += (b1 shl 8) or b2
            i += 2
        }

        while ((sum ushr 16) != 0L) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        val result = (sum.inv() and 0xFFFF).toInt()
        return if (result == 0) 0xFFFF else result
    }
}
