package com.example

import android.app.Application
import com.example.data.SettingsDataStore
import com.example.data.SteadfastDatabase
import com.example.notifications.InspirationScheduler
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SteadfastApplication : Application() {

    val database: SteadfastDatabase by lazy { SteadfastDatabase.getInstance(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        SteadfastDatabase.seedDefaultsIfNeeded(database)
        appScope.launch {
            settingsDataStore.ensureStreakInitialized()
            val snapshot = settingsDataStore.getSnapshot()
            InspirationScheduler.syncSchedules(this@SteadfastApplication, snapshot)
        }
    }
}
