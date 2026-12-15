package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class DailyInspirationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val isEvening = intent.getBooleanExtra(InspirationScheduler.KEY_IS_EVENING, false)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dataStore = SettingsDataStore(context.applicationContext)
                val settings = dataStore.getSnapshot()
                if (!settings.notificationsEnabled) return@launch
                if (isEvening && !settings.eveningReminderEnabled) return@launch

                val todayKey = (System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)) * 10L + if (isEvening) 2L else 1L
                if (settings.lastDeliveredInspirationDay != todayKey) {
                    val streakDays = ((System.currentTimeMillis() - settings.streakStartMillis) / TimeUnit.DAYS.toMillis(1))
                        .toInt()
                        .coerceAtLeast(0)

                    NotificationHelper.showDailyInspiration(
                        context = context.applicationContext,
                        preference = settings.faithPreference,
                        goal = settings.recoveryGoal,
                        ageGroup = settings.ageGroup,
                        streakDays = streakDays,
                        isEveningCheckIn = isEvening
                    )
                    dataStore.markInspirationDeliveredForDay(todayKey)
                }
                InspirationScheduler.syncSchedules(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
