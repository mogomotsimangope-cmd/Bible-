package com.example.protection

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.data.AppCategory
import com.example.data.InstalledAppInfo

object InstalledAppsHelper {

    private val browserPackages = setOf(
        "com.android.chrome", "org.mozilla.firefox", "com.microsoft.emmx",
        "com.opera.browser", "com.opera.mini.native", "com.brave.browser",
        "com.duckduckgo.mobile.android", "com.sec.android.app.sbrowser",
        "com.UCMobile.intl", "com.kiwibrowser.browser", "com.vivaldi.browser",
        "org.torproject.torbrowser"
    )

    private val socialPackages = setOf(
        "com.instagram.android", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill",
        "com.snapchat.android", "com.twitter.android", "com.reddit.frontpage",
        "com.facebook.katana", "com.facebook.orca", "com.discord",
        "org.telegram.messenger", "com.whatsapp", "com.pinterest",
        "com.tumblr", "com.tinder", "com.bumble.app"
    )

    private val videoPackages = setOf(
        "com.google.android.youtube", "tv.twitch.android.app", "com.netflix.mediaclient",
        "com.amazon.avod.thirdpartyclient", "com.disney.disneyplus", "com.vimeo.android.videoapp"
    )

    fun loadLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        val selfPkg = context.packageName

        return resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPkg) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    category = classifyApp(pkg, label)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    private fun classifyApp(pkg: String, label: String): AppCategory {
        val lowerPkg = pkg.lowercase()
        val lowerLabel = label.lowercase()
        return when {
            pkg in browserPackages || lowerPkg.contains("browser") || lowerLabel.contains("browser") -> AppCategory.BROWSER
            pkg in socialPackages -> AppCategory.SOCIAL
            pkg in videoPackages -> AppCategory.VIDEO
            else -> AppCategory.OTHER
        }
    }
}
