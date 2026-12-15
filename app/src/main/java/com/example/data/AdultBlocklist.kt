package com.example.data

import java.util.Locale

object AdultBlocklist {

    val defaultBlockedDomains: List<Pair<String, String>> = listOf(
        "pornhub.com" to "Adult Video",
        "xvideos.com" to "Adult Video",
        "xnxx.com" to "Adult Video",
        "xhamster.com" to "Adult Video",
        "redtube.com" to "Adult Video",
        "youporn.com" to "Adult Video",
        "tube8.com" to "Adult Video",
        "spankbang.com" to "Adult Video",
        "eporner.com" to "Adult Video",
        "tnaflix.com" to "Adult Video",
        "beeg.com" to "Adult Video",
        "brazzers.com" to "Adult Studio",
        "bangbros.com" to "Adult Studio",
        "realitykings.com" to "Adult Studio",
        "naughtyamerica.com" to "Adult Studio",
        "onlyfans.com" to "Adult Creator",
        "fansly.com" to "Adult Creator",
        "chaturbate.com" to "Live Cam",
        "stripchat.com" to "Live Cam",
        "livejasmin.com" to "Live Cam",
        "myfreecams.com" to "Live Cam",
        "bongacams.com" to "Live Cam",
        "cam4.com" to "Live Cam",
        "camsoda.com" to "Live Cam",
        "rule34.xxx" to "Explicit Art",
        "nhentai.net" to "Explicit Art",
        "hanime.tv" to "Explicit Art",
        "hentaihaven.xxx" to "Explicit Art",
        "e621.net" to "Explicit Art",
        "gelbooru.com" to "Explicit Art",
        "danbooru.donmai.us" to "Explicit Art",
        "fetlife.com" to "Adult Community",
        "adultfriendfinder.com" to "Adult Dating",
        "ashleymadison.com" to "Adult Dating",
        "motherless.com" to "Adult Media",
        "ixxx.com" to "Adult Search",
        "porn.com" to "Adult Portal",
        "sex.com" to "Adult Portal",
        "xxx.com" to "Adult Portal",
        "4chan.org" to "Unfiltered Board",
        "8kun.top" to "Unfiltered Board",
        "omegle.com" to "Unmoderated Chat",
        "chatroulette.com" to "Unmoderated Chat"
    )

    val explicitKeywords: List<String> = listOf(
        "porn", "xxx", "xnxx", "xvideos", "xhamster", "redtube", "youporn",
        "hentai", "nsfw", "camgirl", "chaturbate", "stripchat", "livejasmin",
        "brazzers", "bangbros", "spankbang", "onlyfans", "fansly", "erotic",
        "nudity", "nude", "escort", "fetish", "bdsm", "rule34", "milf",
        "blowjob", "handjob", "incest", "playboy", "penthouse", "hustler",
        "fap", "jerkmate", "porntube", "sexchat", "sexcam", "adultvideo",
        "adultsite", "hardcore", "stripclub", "boobs", "tits", "pussy"
    )

    data class BlockDecision(
        val blocked: Boolean,
        val reason: String
    )

    fun extractHost(rawInput: String): String {
        val trimmed = rawInput.trim().lowercase(Locale.US)
        val withoutScheme = trimmed
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore("#")
            .substringBefore(":")
            .removePrefix("www.")
        return withoutScheme.trimEnd('.')
    }

    fun evaluateDomain(
        rawDomainOrUrl: String,
        enabledDomains: Set<String>,
        keywordFilterEnabled: Boolean
    ): BlockDecision {
        val host = extractHost(rawDomainOrUrl)
        if (host.isBlank()) return BlockDecision(false, "Empty host")

        // Check exact match or subdomain match (e.g. m.pornhub.com)
        for (blocked in enabledDomains) {
            val cleanBlocked = blocked.lowercase(Locale.US).removePrefix("www.")
            if (host == cleanBlocked || host.endsWith(".$cleanBlocked")) {
                return BlockDecision(true, "Matched blocked domain: $cleanBlocked")
            }
        }

        // Check .xxx / .adult / .porn / .sex TLDs
        if (host.endsWith(".xxx") || host.endsWith(".porn") ||
            host.endsWith(".adult") || host.endsWith(".sex")
        ) {
            return BlockDecision(true, "Blocked adult top-level domain")
        }

        if (keywordFilterEnabled) {
            val fullNormalized = rawDomainOrUrl.lowercase(Locale.US)
            val matchedKeyword = explicitKeywords.firstOrNull { kw ->
                host.contains(kw) || fullNormalized.contains(kw)
            }
            if (matchedKeyword != null) {
                return BlockDecision(true, "Explicit keyword filter: \"$matchedKeyword\"")
            }
        }

        return BlockDecision(false, "Allowed via Family-Safe DNS")
    }
}
