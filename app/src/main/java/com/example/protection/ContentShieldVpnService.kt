package com.example.protection

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AdultBlocklist
import com.example.data.BlockedEventEntity
import com.example.data.DnsFilterMode
import com.example.data.SettingsDataStore
import com.example.data.SteadfastDatabase
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

data class VpnShieldStatus(
    val isRunning: Boolean = false,
    val sessionBlockedCount: Int = 0,
    val lastBlockedDomain: String? = null,
    val activeUpstreamDns: String = DnsFilterMode.CLEAN_BROWSING_ADULT.primaryDns
)

class ContentShieldVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tunnelJob: Job? = null

    @Volatile
    private var enabledDomains: Set<String> = emptySet()

    @Volatile
    private var keywordFilterEnabled: Boolean = true

    @Volatile
    private var upstreamDnsIp: String = DnsFilterMode.CLEAN_BROWSING_ADULT.primaryDns

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        val db = SteadfastDatabase.getInstance(this)
        val settingsStore = SettingsDataStore(this)

        serviceScope.launch {
            db.blockedDomainDao().observeAll().collect { list ->
                enabledDomains = list.filter { it.isEnabled }.map { it.domain.lowercase() }.toSet()
            }
        }
        serviceScope.launch {
            settingsStore.settingsFlow.collect { settings ->
                keywordFilterEnabled = settings.keywordFilterEnabled
                upstreamDnsIp = settings.dnsFilterMode.primaryDns
                _status.value = _status.value.copy(activeUpstreamDns = upstreamDnsIp)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }
        startForegroundNotification()
        startVpnTunnel()
        return START_STICKY
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundNotification() {
        val openIntent = PendingIntent.getActivity(
            this,
            201,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_SHIELD)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Steadfast Content Shield Active")
            .setContentText("DNS filtering is blocking adult & explicit domains privately on-device.")
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                SHIELD_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(SHIELD_NOTIFICATION_ID, notification)
        }
    }

    private fun startVpnTunnel() {
        if (tunnelJob?.isActive == true && vpnInterface != null) return

        val builder = Builder()
            .setSession("Steadfast Content Shield")
            .addAddress(VIRTUAL_CLIENT_IP, 32)
            .addDnsServer(VIRTUAL_DNS_IP)
            .addRoute(VIRTUAL_DNS_IP, 32)
            .setMtu(1500)
            .setBlocking(true)

        runCatching { builder.addDisallowedApplication(packageName) }

        vpnInterface = builder.establish() ?: run {
            stopSelf()
            return
        }

        _status.value = _status.value.copy(isRunning = true)

        val db = SteadfastDatabase.getInstance(this)
        val fd = vpnInterface!!.fileDescriptor

        tunnelJob = serviceScope.launch {
            val input = FileInputStream(fd)
            val output = FileOutputStream(fd)
            val buffer = ByteArray(4096)

            while (isActive) {
                val bytesRead = try {
                    input.read(buffer)
                } catch (_: Exception) {
                    break
                }
                if (bytesRead <= 0) continue

                val query = DnsPacketUtils.parseIpv4UdpDnsQuery(buffer, bytesRead) ?: continue
                val decision = AdultBlocklist.evaluateDomain(
                    rawDomainOrUrl = query.domainName,
                    enabledDomains = enabledDomains,
                    keywordFilterEnabled = keywordFilterEnabled
                )

                val responseDnsPayload: ByteArray = if (decision.blocked) {
                    _status.value = _status.value.copy(
                        sessionBlockedCount = _status.value.sessionBlockedCount + 1,
                        lastBlockedDomain = query.domainName
                    )
                    launch {
                        db.blockedEventDao().insert(
                            BlockedEventEntity(
                                target = query.domainName,
                                eventType = "DNS_BLOCKED",
                                reason = decision.reason
                            )
                        )
                    }
                    DnsPacketUtils.buildNxDomainDnsPayload(query.dnsPayload)
                } else {
                    forwardDnsToUpstream(query.dnsPayload, upstreamDnsIp)
                        ?: DnsPacketUtils.buildNxDomainDnsPayload(query.dnsPayload)
                }

                val responsePacket = DnsPacketUtils.buildIpv4UdpResponsePacket(
                    srcIp = query.dstIp,
                    dstIp = query.srcIp,
                    srcPort = query.dstPort,
                    dstPort = query.srcPort,
                    udpPayload = responseDnsPayload
                )
                try {
                    output.write(responsePacket)
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    private fun forwardDnsToUpstream(dnsQuery: ByteArray, dnsServerIp: String): ByteArray? {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket()
            protect(socket)
            socket.soTimeout = 3000
            val address = InetAddress.getByName(dnsServerIp)
            val outgoing = DatagramPacket(dnsQuery, dnsQuery.size, address, 53)
            socket.send(outgoing)

            val respBuf = ByteArray(2048)
            val incoming = DatagramPacket(respBuf, respBuf.size)
            socket.receive(incoming)
            respBuf.copyOf(incoming.length)
        } catch (_: Exception) {
            null
        } finally {
            socket?.close()
        }
    }

    private fun stopVpn() {
        tunnelJob?.cancel()
        tunnelJob = null
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }
        vpnInterface = null
        _status.value = _status.value.copy(isRunning = false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val ACTION_START = "com.example.protection.START_VPN"
        const val ACTION_STOP = "com.example.protection.STOP_VPN"
        private const val SHIELD_NOTIFICATION_ID = 4201
        private const val VIRTUAL_CLIENT_IP = "10.88.0.2"
        private const val VIRTUAL_DNS_IP = "10.88.0.1"

        private val _status = MutableStateFlow(VpnShieldStatus())
        val status: StateFlow<VpnShieldStatus> = _status.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, ContentShieldVpnService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ContentShieldVpnService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
