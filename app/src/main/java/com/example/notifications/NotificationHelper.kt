package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AgeGroup
import com.example.data.DailyInspirationItem
import com.example.data.FaithPreference
import com.example.data.RecoveryGoal
import com.example.data.ScriptureRepository

object NotificationHelper {

    const val CHANNEL_INSPIRATION = "daily_inspiration_v1"
    const val CHANNEL_SHIELD = "shield_status_v1"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val TAB_SCRIPTURE = "scripture"
    const val TAB_INSPIRE = "inspire"

    private const val INSPIRATION_NOTIFICATION_ID = 4101
    private const val EVENING_NOTIFICATION_ID = 4102

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val inspirationChannel = NotificationChannel(
                CHANNEL_INSPIRATION,
                context.getString(R.string.notification_channel_inspiration_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_inspiration_desc)
                enableVibration(true)
            }

            val shieldChannel = NotificationChannel(
                CHANNEL_SHIELD,
                context.getString(R.string.notification_channel_shield_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_shield_desc)
                setShowBadge(false)
            }

            manager.createNotificationChannel(inspirationChannel)
            manager.createNotificationChannel(shieldChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyInspiration(
        context: Context,
        preference: FaithPreference,
        goal: RecoveryGoal,
        ageGroup: AgeGroup,
        streakDays: Int,
        isEveningCheckIn: Boolean = false
    ): DailyInspirationItem? {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return null

        val dayIndex = (System.currentTimeMillis() / 86_400_000L).toInt() +
            if (isEveningCheckIn) 3 else 0
        val item = ScriptureRepository.selectInspirationForDay(dayIndex, preference, goal)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, if (isEveningCheckIn) TAB_INSPIRE else TAB_SCRIPTURE)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (isEveningCheckIn) 102 else 101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val streakLabel = if (streakDays > 0) "Day $streakDays • " else ""
        val prefix = if (isEveningCheckIn) "Evening Reset" else "Daily Strength"
        val title = "$prefix • ${item.reference}"

        val ageEncouragement = when (ageGroup) {
            AgeGroup.CHILD_6_12 -> "Remember: keep your heart and eyes bright today!"
            AgeGroup.TEEN_13_17 -> "Stay sharp today—protect your focus and peace."
            AgeGroup.YOUNG_ADULT_18_25, AgeGroup.ADULT_26_PLUS -> item.recoveryReflection
        }

        val bigBody = "${streakLabel}\"${item.quoteText}\"\n\n$ageEncouragement"

        val notification = NotificationCompat.Builder(context, CHANNEL_INSPIRATION)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText("\"${item.quoteText}\"")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(
            if (isEveningCheckIn) EVENING_NOTIFICATION_ID else INSPIRATION_NOTIFICATION_ID,
            notification
        )
        return item
    }
}
