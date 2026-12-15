package com.example.protection

import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BlockedEventEntity
import com.example.data.SettingsDataStore
import com.example.data.SteadfastDatabase
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppLockMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null
    private var lastBlockedPkg: String = ""
    private var lastBlockedAt: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        val db = SteadfastDatabase.getInstance(this)
        val settingsStore = SettingsDataStore(this)

        serviceScope.launch {
            db.lockedAppDao().observeAll().collect { apps ->
                ProtectionRuntimeState.lockedPackages =
                    apps.filter { it.isLocked }.map { it.packageName }.toSet()
            }
        }
        serviceScope.launch {
            settingsStore.settingsFlow.collect { settings ->
                ProtectionRuntimeState.isAppLockActive = settings.isAppLockEnabled
                ProtectionRuntimeState.curfewEnabled = settings.curfewEnabled
                ProtectionRuntimeState.curfewStartMinutes =
                    settings.curfewStartHour * 60 + settings.curfewStartMinute
                ProtectionRuntimeState.curfewEndMinutes =
                    settings.curfewEndHour * 60 + settings.curfewEndMinute
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopMonitor()
            return START_NOT_STICKY
        }
        startForegroundNotification()
        startMonitoringLoop()
        return START_STICKY
    }

    override fun onDestroy() {
        stopMonitor()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundNotification() {
        val openIntent = PendingIntent.getActivity(
            this,
            202,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_SHIELD)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Steadfast App Lock Active")
            .setContentText("Monitoring locked apps & bedtime curfew protection.")
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                MONITOR_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(MONITOR_NOTIFICATION_ID, notification)
        }
    }

    private fun startMonitoringLoop() {
        if (monitorJob?.isActive == true) return
        ProtectionRuntimeState.setUsageMonitorRunning(true)

        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val db = SteadfastDatabase.getInstance(this)

        monitorJob = serviceScope.launch {
            while (isActive) {
                if (PermissionUtils.hasUsageStatsPermission(this@AppLockMonitorService) &&
                    ProtectionRuntimeState.isAppLockActive
                ) {
                    val now = System.currentTimeMillis()
                    val events = usageStatsManager.queryEvents(now - 3_000L, now)
                    val event = UsageEvents.Event()
                    var latestForegroundPkg: String? = null

                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                            latestForegroundPkg = event.packageName
                        }
                    }

                    val targetPkg = latestForegroundPkg
                    if (targetPkg != null &&
                        ProtectionRuntimeState.shouldBlockPackage(targetPkg, packageName)
                    ) {
                        if (targetPkg != lastBlockedPkg || now - lastBlockedAt > 2500L) {
                            lastBlockedPkg = targetPkg
                            lastBlockedAt = now
                            launch {
                                db.blockedEventDao().insert(
                                    BlockedEventEntity(
                                        target = targetPkg,
                                        eventType = "APP_LOCKED",
                                        reason = if (ProtectionRuntimeState.curfewEnabled &&
                                            ProtectionRuntimeState.isCurrentTimeInCurfew()
                                        ) "Curfew Schedule Active" else "Locked by Steadfast Shield"
                                    )
                                )
                            }
                            AppLockShieldActivity.launch(this@AppLockMonitorService, targetPkg)
                        }
                    }
                }
                delay(750L)
            }
        }
    }

    private fun stopMonitor() {
        monitorJob?.cancel()
        monitorJob = null
        ProtectionRuntimeState.setUsageMonitorRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val ACTION_START = "com.example.protection.START_APP_LOCK"
        const val ACTION_STOP = "com.example.protection.STOP_APP_LOCK"
        private const val MONITOR_NOTIFICATION_ID = 4202

        fun start(context: Context) {
            val intent = Intent(context, AppLockMonitorService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, AppLockMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
