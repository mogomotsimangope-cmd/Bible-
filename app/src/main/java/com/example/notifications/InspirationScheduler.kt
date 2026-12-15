package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.UserSettingsState
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object InspirationScheduler {

    private const val MORNING_WORK_NAME = "steadfast_morning_inspiration"
    private const val EVENING_WORK_NAME = "steadfast_evening_inspiration"
    private const val MORNING_ALARM_REQ = 5001
    private const val EVENING_ALARM_REQ = 5002

    const val KEY_IS_EVENING = "is_evening"

    fun computeDelayMillisUntil(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!targetCal.after(nowCal)) {
            targetCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return (targetCal.timeInMillis - nowCal.timeInMillis).coerceAtLeast(1_000L)
    }

    fun formatNextTriggerSummary(hour: Int, minute: Int, enabled: Boolean): String {
        if (!enabled) return "Daily reminders paused"
        val delayMs = computeDelayMillisUntil(hour, minute)
        val totalMinutes = delayMs / 60_000L
        val hoursLeft = totalMinutes / 60L
        val minsLeft = totalMinutes % 60L
        val formattedTime = formatTime12h(hour, minute)
        val whenLabel = if (hoursLeft > 0) "in ${hoursLeft}h ${minsLeft}m" else "in ${minsLeft.coerceAtLeast(1)}m"
        return "Next reminder at $formattedTime ($whenLabel)"
    }

    fun formatTime12h(hour24: Int, minute: Int): String {
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
    }

    fun syncSchedules(context: Context, settings: UserSettingsState) {
        val workManager = WorkManager.getInstance(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (settings.notificationsEnabled) {
            val morningDelay = computeDelayMillisUntil(settings.notifHour, settings.notifMinute)
            val morningWork = OneTimeWorkRequestBuilder<DailyInspirationWorker>()
                .setInitialDelay(morningDelay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(KEY_IS_EVENING to false))
                .build()

            workManager.enqueueUniqueWork(
                MORNING_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                morningWork
            )

            scheduleCompanionAlarm(
                context = context,
                alarmManager = alarmManager,
                triggerAtMillis = System.currentTimeMillis() + morningDelay,
                requestCode = MORNING_ALARM_REQ,
                isEvening = false
            )
        } else {
            workManager.cancelUniqueWork(MORNING_WORK_NAME)
            cancelCompanionAlarm(context, alarmManager, MORNING_ALARM_REQ, false)
        }

        if (settings.notificationsEnabled && settings.eveningReminderEnabled) {
            val eveningDelay = computeDelayMillisUntil(settings.eveningHour, settings.eveningMinute)
            val eveningWork = OneTimeWorkRequestBuilder<DailyInspirationWorker>()
                .setInitialDelay(eveningDelay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(KEY_IS_EVENING to true))
                .build()

            workManager.enqueueUniqueWork(
                EVENING_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                eveningWork
            )

            scheduleCompanionAlarm(
                context = context,
                alarmManager = alarmManager,
                triggerAtMillis = System.currentTimeMillis() + eveningDelay,
                requestCode = EVENING_ALARM_REQ,
                isEvening = true
            )
        } else {
            workManager.cancelUniqueWork(EVENING_WORK_NAME)
            cancelCompanionAlarm(context, alarmManager, EVENING_ALARM_REQ, true)
        }
    }

    private fun scheduleCompanionAlarm(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        requestCode: Int,
        isEvening: Boolean
    ) {
        val intent = Intent(context, DailyInspirationReceiver::class.java).apply {
            putExtra(KEY_IS_EVENING, isEvening)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    private fun cancelCompanionAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        isEvening: Boolean
    ) {
        val intent = Intent(context, DailyInspirationReceiver::class.java).apply {
            putExtra(KEY_IS_EVENING, isEvening)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
