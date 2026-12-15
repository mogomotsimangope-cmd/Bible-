package com.example

import com.example.data.AdultBlocklist
import com.example.data.FaithPreference
import com.example.data.RecoveryGoal
import com.example.data.ScriptureRepository
import com.example.notifications.InspirationScheduler
import com.example.protection.DnsPacketUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SteadfastCoreTest {

    @Test
    fun adultBlocklistBlocksDomainsSubdomainsTldsAndKeywords() {
        val enabled = setOf("pornhub.com", "onlyfans.com")

        assertTrue(AdultBlocklist.evaluateDomain("pornhub.com", enabled, true).blocked)
        assertTrue(AdultBlocklist.evaluateDomain("https://m.pornhub.com/watch", enabled, true).blocked)
        assertTrue(AdultBlocklist.evaluateDomain("example.xxx", enabled, true).blocked)
        assertTrue(AdultBlocklist.evaluateDomain("my-nsfw-portal.org", enabled, true).blocked)
        assertFalse(AdultBlocklist.evaluateDomain("https://www.biblegateway.com", enabled, true).blocked)
        assertFalse(AdultBlocklist.evaluateDomain("https://quran.com", enabled, true).blocked)
    }

    @Test
    fun dnsPacketUtilsParsesQnameAndBuildsNxDomain() {
        // Minimal DNS query for "example.com"
        val dnsQuery = byteArrayOf(
            0x12, 0x34, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
            7, 'e'.code.toByte(), 'x'.code.toByte(), 'a'.code.toByte(), 'm'.code.toByte(),
            'p'.code.toByte(), 'l'.code.toByte(), 'e'.code.toByte(),
            3, 'c'.code.toByte(), 'o'.code.toByte(), 'm'.code.toByte(),
            0, 0x00, 0x01, 0x00, 0x01
        )
        assertEquals("example.com", DnsPacketUtils.parseDnsQName(dnsQuery))

        val nx = DnsPacketUtils.buildNxDomainDnsPayload(dnsQuery)
        assertEquals(0x81.toByte(), nx[2])
        assertEquals(0x83.toByte(), nx[3])
    }

    @Test
    fun inspirationSchedulerComputesPositiveDailyDelay() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 27, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // 11:30 AM same day -> 90 minutes
        val sameDayDelay = InspirationScheduler.computeDelayMillisUntil(11, 30, now)
        assertEquals(90 * 60_000L, sameDayDelay)

        // 08:00 AM next day -> 22 hours
        val nextDayDelay = InspirationScheduler.computeDelayMillisUntil(8, 0, now)
        assertEquals(22 * 3_600_000L, nextDayDelay)
    }

    @Test
    fun scriptureSelectionRespectsFaithPreference() {
        val bibleItem = ScriptureRepository.selectInspirationForDay(
            dayIndex = 0,
            preference = FaithPreference.BIBLE,
            goal = RecoveryGoal.OVERCOMING_LUST
        )
        assertEquals(FaithPreference.BIBLE, bibleItem.preference)

        val quranItem = ScriptureRepository.selectInspirationForDay(
            dayIndex = 0,
            preference = FaithPreference.QURAN,
            goal = RecoveryGoal.GUARDING_EYES
        )
        assertEquals(FaithPreference.QURAN, quranItem.preference)
    }
}
