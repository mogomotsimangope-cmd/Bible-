package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.SettingsDataStore
import java.util.concurrent.TimeUnit

class DailyInspirationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val dataStore = SettingsDataStore(applicationContext)
        val settings = dataStore.getSnapshot()
        if (!settings.notificationsEnabled) return Result.success()

        val isEvening = inputData.getBoolean(InspirationScheduler.KEY_IS_EVENING, false)
        if (isEvening && !settings.eveningReminderEnabled) return Result.success()

        val todayKey = (System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)) * 10L + if (isEvening) 2L else 1L
        if (settings.lastDeliveredInspirationDay != todayKey) {
            val streakDays = ((System.currentTimeMillis() - settings.streakStartMillis) / TimeUnit.DAYS.toMillis(1))
                .toInt()
                .coerceAtLeast(0)

            NotificationHelper.showDailyInspiration(
                context = applicationContext,
                preference = settings.faithPreference,
                goal = settings.recoveryGoal,
                ageGroup = settings.ageGroup,
                streakDays = streakDays,
                isEveningCheckIn = isEvening
            )
            dataStore.markInspirationDeliveredForDay(todayKey)
        }

        // Chain tomorrow's reminder
        InspirationScheduler.syncSchedules(applicationContext, settings)
        return Result.success()
    }
}
