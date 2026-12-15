package com.example.data

enum class AgeGroup(
    val displayName: String,
    val ageRange: String,
    val description: String,
    val defaultStrictMode: String
) {
    CHILD_6_12(
        displayName = "Child",
        ageRange = "Ages 6–12",
        description = "Strict family DNS, locks browsers & social apps, gentle Bible/Quran stories on kindness and guarding eyes.",
        defaultStrictMode = "Maximum Protection"
    ),
    TEEN_13_17(
        displayName = "Teen",
        ageRange = "Ages 13–17",
        description = "Blocks all adult sites & risky keywords, social media lock options, practical strength reflections.",
        defaultStrictMode = "High Teen Shield"
    ),
    YOUNG_ADULT_18_25(
        displayName = "Young Adult",
        ageRange = "Ages 18–25",
        description = "Personal lust recovery tools, Urge SOS breathing & scripture, custom app cooldowns, daily streaks.",
        defaultStrictMode = "Recovery Shield"
    ),
    ADULT_26_PLUS(
        displayName = "Adult",
        ageRange = "Ages 26+",
        description = "Deep accountability & renewal, adult site VPN sinkhole, reflection journaling, and daily inspiration.",
        defaultStrictMode = "Accountability Shield"
    )
}

enum class FaithPreference(
    val displayName: String,
    val subtitle: String
) {
    BIBLE("Holy Bible", "Old & New Testament verses"),
    QURAN("Holy Quran", "Quranic ayat & reflections"),
    BOTH("Bible & Quran", "Alternating daily inspiration from both"),
    UNIVERSAL("Universal", "Mindful values & inner strength")
}

enum class ScriptureSource(val displayName: String) {
    BIBLE("Holy Bible"),
    QURAN("Holy Quran")
}

enum class ScriptureTopic(val displayName: String) {
    OVERCOMING_TEMPTATION("Overcoming Temptation"),
    GUARDING_HEART_EYES("Guarding Eyes & Heart"),
    MERCY_AND_RENEWAL("Mercy & Renewal"),
    PEACE_AND_STRENGTH("Peace & Strength")
}

data class ScripturePassage(
    val id: String,
    val source: ScriptureSource,
    val reference: String,
    val title: String,
    val topic: ScriptureTopic,
    val verseText: String,
    val childReflection: String,
    val teenReflection: String,
    val adultReflection: String,
    val actionStep: String
) {
    fun reflectionFor(ageGroup: AgeGroup): String = when (ageGroup) {
        AgeGroup.CHILD_6_12 -> childReflection
        AgeGroup.TEEN_13_17 -> teenReflection
        AgeGroup.YOUNG_ADULT_18_25, AgeGroup.ADULT_26_PLUS -> adultReflection
    }
}

enum class RecoveryGoal(
    val displayName: String,
    val shortPrompt: String
) {
    OVERCOMING_LUST("Overcoming Lust & Urges", "Build pure habits and step away from temptation"),
    GUARDING_EYES("Guarding Eyes & Screen Habits", "Protect focus on phones, browsers, and social media"),
    MERCY_RENEWAL("Compassion & Fresh Starts", "Rise stronger after any setback without shame"),
    PEACE_SELF_CONTROL("Inner Peace & Self-Control", "Calm anxious impulses with prayer and mindfulness"),
    FAMILY_GUIDANCE("Family & Youth Stewardship", "Nurture healthy digital boundaries at home")
}

data class DailyInspirationItem(
    val id: String,
    val preference: FaithPreference,
    val reference: String,
    val quoteText: String,
    val recoveryReflection: String,
    val goal: RecoveryGoal
)

enum class DnsFilterMode(
    val displayName: String,
    val primaryDns: String,
    val description: String
) {
    CLEAN_BROWSING_ADULT(
        displayName = "CleanBrowsing Adult Filter",
        primaryDns = "185.228.168.10",
        description = "Blocks adult websites, enforces SafeSearch on Google/Bing/YouTube, and blocks mixed-content proxies."
    ),
    CLOUDFLARE_FAMILY(
        displayName = "Cloudflare Family (1.1.1.3)",
        primaryDns = "1.1.1.3",
        description = "Fast global DNS filter blocking malware and adult content automatically."
    ),
    OPENDNS_FAMILY(
        displayName = "OpenDNS FamilyShield",
        primaryDns = "208.67.222.123",
        description = "Enterprise-grade family protection blocking adult domains and explicit portals."
    )
}

enum class CheckInStatus(val displayName: String) {
    VICTORY("Stayed Strong"),
    URGE_OVERCOME("Overcame Urge"),
    SLIP_RESET("Fresh Restart")
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val category: AppCategory
)

enum class AppCategory(val displayName: String) {
    BROWSER("Browsers"),
    SOCIAL("Social Media"),
    VIDEO("Video & Streaming"),
    OTHER("Other Apps")
}
