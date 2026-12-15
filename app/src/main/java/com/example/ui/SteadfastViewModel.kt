package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SteadfastApplication
import com.example.data.AdultBlocklist
import com.example.data.AgeGroup
import com.example.data.AppCategory
import com.example.data.BlockedDomainEntity
import com.example.data.BlockedEventEntity
import com.example.data.CheckInStatus
import com.example.data.DailyInspirationItem
import com.example.data.DnsFilterMode
import com.example.data.FaithPreference
import com.example.data.InstalledAppInfo
import com.example.data.LockedAppEntity
import com.example.data.RecoveryCheckInEntity
import com.example.data.RecoveryGoal
import com.example.data.ScriptureBookmarkEntity
import com.example.data.ScripturePassage
import com.example.data.ScriptureRepository
import com.example.data.ScriptureSource
import com.example.data.ScriptureTopic
import com.example.data.UserSettingsState
import com.example.notifications.InspirationScheduler
import com.example.notifications.NotificationHelper
import com.example.protection.AppLockMonitorService
import com.example.protection.ContentShieldVpnService
import com.example.protection.InstalledAppsHelper
import com.example.protection.PermissionUtils
import com.example.protection.ProtectionRuntimeState
import com.example.protection.VpnShieldStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class SystemReadinessState(
    val hasNotificationPermission: Boolean = true,
    val hasUsageAccess: Boolean = false,
    val hasAccessibility: Boolean = false,
    val isDeviceAdminActive: Boolean = false,
    val vpnNeedsPermission: Boolean = true
)

data class SteadfastUiState(
    val settings: UserSettingsState = UserSettingsState(),
    val vpnStatus: VpnShieldStatus = VpnShieldStatus(),
    val blockedDomains: List<BlockedDomainEntity> = emptyList(),
    val recentEvents: List<BlockedEventEntity> = emptyList(),
    val blockedTodayCount: Int = 0,
    val lockedApps: List<LockedAppEntity> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val checkIns: List<RecoveryCheckInEntity> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val systemReadiness: SystemReadinessState = SystemReadinessState(),
    val streakDays: Int = 0,
    val streakHours: Int = 0,
    val todayInspiration: DailyInspirationItem = ScriptureRepository.dailyInspirations.first()
)

class SteadfastViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SteadfastApplication
    private val db = app.database
    private val settingsStore = app.settingsDataStore

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _systemReadiness = MutableStateFlow(SystemReadinessState())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _testUrlDecision = MutableStateFlow<AdultBlocklist.BlockDecision?>(null)
    val testUrlDecision: StateFlow<AdultBlocklist.BlockDecision?> = _testUrlDecision.asStateFlow()

    private val startOfDayMillis: Long
        get() {
            val dayMs = TimeUnit.DAYS.toMillis(1)
            return (System.currentTimeMillis() / dayMs) * dayMs
        }

    private val baseDataFlow = combine(
        settingsStore.settingsFlow,
        ContentShieldVpnService.status,
        db.blockedDomainDao().observeAll(),
        db.blockedEventDao().observeRecentEvents(),
        db.blockedEventDao().observeCountSince(startOfDayMillis)
    ) { settings, vpn, domains, events, todayCount ->
        DataSliceA(settings, vpn, domains, events, todayCount)
    }

    private val secondaryDataFlow = combine(
        db.lockedAppDao().observeAll(),
        _installedApps,
        db.recoveryCheckInDao().observeRecent(),
        db.scriptureBookmarkDao().observeBookmarkedIds(),
        _systemReadiness
    ) { locked, installed, checkIns, bookmarks, readiness ->
        DataSliceB(locked, installed, checkIns, bookmarks.toSet(), readiness)
    }

    val uiState: StateFlow<SteadfastUiState> = combine(baseDataFlow, secondaryDataFlow) { a, b ->
        val elapsedMillis = (System.currentTimeMillis() - a.settings.streakStartMillis).coerceAtLeast(0L)
        val days = TimeUnit.MILLISECONDS.toDays(elapsedMillis).toInt()
        val hours = (TimeUnit.MILLISECONDS.toHours(elapsedMillis) % 24).toInt()
        val dayIndex = (System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)).toInt()
        val todayQuote = ScriptureRepository.selectInspirationForDay(
            dayIndex = dayIndex,
            preference = a.settings.faithPreference,
            goal = a.settings.recoveryGoal
        )

        ProtectionRuntimeState.lockedPackages =
            b.lockedApps.filter { it.isLocked }.map { it.packageName }.toSet()
        ProtectionRuntimeState.isAppLockActive = a.settings.isAppLockEnabled
        ProtectionRuntimeState.curfewEnabled = a.settings.curfewEnabled
        ProtectionRuntimeState.curfewStartMinutes =
            a.settings.curfewStartHour * 60 + a.settings.curfewStartMinute
        ProtectionRuntimeState.curfewEndMinutes =
            a.settings.curfewEndHour * 60 + a.settings.curfewEndMinute

        SteadfastUiState(
            settings = a.settings,
            vpnStatus = a.vpnStatus,
            blockedDomains = a.domains,
            recentEvents = a.events,
            blockedTodayCount = a.todayCount,
            lockedApps = b.lockedApps,
            installedApps = b.installedApps,
            checkIns = b.checkIns,
            bookmarkedIds = b.bookmarks,
            systemReadiness = b.readiness,
            streakDays = days,
            streakHours = hours,
            todayInspiration = todayQuote
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SteadfastUiState()
    )

    init {
        refreshSystemReadiness()
        refreshInstalledApps()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun refreshSystemReadiness() {
        _systemReadiness.value = SystemReadinessState(
            hasNotificationPermission = NotificationHelper.hasNotificationPermission(app),
            hasUsageAccess = PermissionUtils.hasUsageStatsPermission(app),
            hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(app),
            isDeviceAdminActive = PermissionUtils.isDeviceAdminActive(app),
            vpnNeedsPermission = PermissionUtils.prepareVpnIntent(app) != null
        )
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                InstalledAppsHelper.loadLaunchableApps(app)
            }
            _installedApps.value = apps
        }
    }

    fun onVpnPermissionGranted() {
        viewModelScope.launch {
            settingsStore.setVpnDesired(true)
            ContentShieldVpnService.start(app)
            refreshSystemReadiness()
            showMessage("Content Shield VPN is now protecting your device")
        }
    }

    fun stopVpnShield() {
        viewModelScope.launch {
            settingsStore.setVpnDesired(false)
            ContentShieldVpnService.stop(app)
            refreshSystemReadiness()
            showMessage("Content Shield VPN paused")
        }
    }

    fun setDnsFilterMode(mode: DnsFilterMode) {
        viewModelScope.launch {
            settingsStore.setDnsFilterMode(mode)
            showMessage("DNS filter updated to ${mode.displayName}")
        }
    }

    fun setKeywordFilterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setKeywordFilterEnabled(enabled)
        }
    }

    fun addCustomBlockedDomain(rawInput: String) {
        val host = AdultBlocklist.extractHost(rawInput)
        if (host.isBlank() || !host.contains(".")) {
            showMessage("Enter a valid domain such as example.com")
            return
        }
        viewModelScope.launch {
            db.blockedDomainDao().upsert(
                BlockedDomainEntity(
                    domain = host,
                    category = "Custom Block",
                    isBuiltIn = false,
                    isEnabled = true
                )
            )
            showMessage("Blocked $host")
        }
    }

    fun toggleDomainEnabled(domain: String, enabled: Boolean) {
        viewModelScope.launch {
            db.blockedDomainDao().setEnabled(domain, enabled)
        }
    }

    fun deleteCustomDomain(domain: String) {
        viewModelScope.launch {
            db.blockedDomainDao().deleteCustom(domain)
        }
    }

    fun testUrlAgainstFilter(rawUrl: String) {
        val state = uiState.value
        val enabledSet = state.blockedDomains.filter { it.isEnabled }.map { it.domain }.toSet()
        _testUrlDecision.value = AdultBlocklist.evaluateDomain(
            rawDomainOrUrl = rawUrl,
            enabledDomains = enabledSet,
            keywordFilterEnabled = state.settings.keywordFilterEnabled
        )
    }

    fun clearTestUrlResult() {
        _testUrlDecision.value = null
    }

    fun clearBlockedLogs() {
        viewModelScope.launch {
            db.blockedEventDao().clearAll()
        }
    }

    fun toggleAppLockService(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setAppLockEnabled(enabled)
            if (enabled) {
                AppLockMonitorService.start(app)
                showMessage("App Lock monitor enabled")
            } else {
                AppLockMonitorService.stop(app)
                showMessage("App Lock monitor paused")
            }
        }
    }

    fun toggleAppLocked(appInfo: InstalledAppInfo, lock: Boolean) {
        viewModelScope.launch {
            db.lockedAppDao().upsert(
                LockedAppEntity(
                    packageName = appInfo.packageName,
                    appName = appInfo.appName,
                    category = appInfo.category.name,
                    isLocked = lock
                )
            )
        }
    }

    fun lockCategory(category: AppCategory, lock: Boolean) {
        viewModelScope.launch {
            val matching = _installedApps.value.filter { it.category == category }
            if (matching.isEmpty()) {
                showMessage("No ${category.displayName.lowercase()} detected on this device")
                return@launch
            }
            val entities = matching.map {
                LockedAppEntity(
                    packageName = it.packageName,
                    appName = it.appName,
                    category = it.category.name,
                    isLocked = lock
                )
            }
            db.lockedAppDao().upsertAll(entities)
            showMessage("${if (lock) "Locked" else "Unlocked"} ${entities.size} ${category.displayName.lowercase()}")
        }
    }

    fun updateCurfew(enabled: Boolean, startH: Int, startM: Int, endH: Int, endM: Int) {
        viewModelScope.launch {
            settingsStore.setCurfew(enabled, startH, startM, endH, endM)
            showMessage(if (enabled) "Bedtime curfew saved" else "Curfew disabled")
        }
    }

    fun recordCheckIn(status: CheckInStatus, triggerNote: String, journalNote: String) {
        viewModelScope.launch {
            val todayEpochDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
            val currentDays = uiState.value.streakDays
            if (status == CheckInStatus.SLIP_RESET) {
                settingsStore.resetStreakWithBestRecord(currentDays)
            }
            db.recoveryCheckInDao().insert(
                RecoveryCheckInEntity(
                    dateEpochDay = todayEpochDay,
                    status = status.name,
                    triggerNote = triggerNote.trim(),
                    journalNote = journalNote.trim()
                )
            )
            val feedback = when (status) {
                CheckInStatus.VICTORY -> "Victory recorded. Keep walking steadily!"
                CheckInStatus.URGE_OVERCOME -> "Urge overcome! Every pause builds real freedom."
                CheckInStatus.SLIP_RESET -> "Fresh start logged. Grace meets you right here."
            }
            showMessage(feedback)
        }
    }

    fun toggleBookmark(passageId: String) {
        viewModelScope.launch {
            if (passageId in uiState.value.bookmarkedIds) {
                db.scriptureBookmarkDao().delete(passageId)
            } else {
                db.scriptureBookmarkDao().insert(ScriptureBookmarkEntity(passageId))
            }
        }
    }

    fun setFaithPreference(preference: FaithPreference) {
        viewModelScope.launch {
            settingsStore.setFaithPreference(preference)
            val updated = settingsStore.getSnapshot()
            InspirationScheduler.syncSchedules(app, updated)
        }
    }

    fun updateNotificationSettings(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        eveningEnabled: Boolean,
        eveningHour: Int,
        eveningMinute: Int,
        goal: RecoveryGoal
    ) {
        viewModelScope.launch {
            settingsStore.updateNotificationSchedule(
                enabled = enabled,
                hour = hour,
                minute = minute,
                eveningEnabled = eveningEnabled,
                eveningHour = eveningHour,
                eveningMinute = eveningMinute,
                goal = goal
            )
            val updated = settingsStore.getSnapshot()
            InspirationScheduler.syncSchedules(app, updated)
            showMessage(
                if (enabled) {
                    "Daily inspiration scheduled for ${InspirationScheduler.formatTime12h(hour, minute)}"
                } else {
                    "Daily inspiration reminders paused"
                }
            )
        }
    }

    fun sendTestInspirationNotification(isEvening: Boolean = false) {
        val state = uiState.value
        if (!NotificationHelper.hasNotificationPermission(app)) {
            showMessage("Please grant notification permission first")
            return
        }
        val sent = NotificationHelper.showDailyInspiration(
            context = app,
            preference = state.settings.faithPreference,
            goal = state.settings.recoveryGoal,
            ageGroup = state.settings.ageGroup,
            streakDays = state.streakDays,
            isEveningCheckIn = isEvening
        )
        if (sent != null) {
            showMessage("Sent notification: ${sent.reference}")
        }
    }

    fun setParentPin(pin: String) {
        viewModelScope.launch {
            settingsStore.setParentPin(pin, lockImmediately = true)
            showMessage("Guardian PIN saved & Parent Mode locked")
        }
    }

    fun setParentModeLocked(locked: Boolean) {
        viewModelScope.launch {
            settingsStore.setParentModeLocked(locked)
        }
    }

    suspend fun verifyParentPin(pin: String): Boolean {
        return settingsStore.verifyParentPin(pin)
    }

    fun applyAgeGroupPreset(ageGroup: AgeGroup) {
        viewModelScope.launch {
            settingsStore.setAgeGroup(ageGroup)
            when (ageGroup) {
                AgeGroup.CHILD_6_12 -> {
                    settingsStore.setDnsFilterMode(DnsFilterMode.CLEAN_BROWSING_ADULT)
                    settingsStore.setKeywordFilterEnabled(true)
                    settingsStore.setCurfew(true, 20, 30, 7, 0)
                    lockCategoryInternal(AppCategory.BROWSER, true)
                    lockCategoryInternal(AppCategory.SOCIAL, true)
                }
                AgeGroup.TEEN_13_17 -> {
                    settingsStore.setDnsFilterMode(DnsFilterMode.CLEAN_BROWSING_ADULT)
                    settingsStore.setKeywordFilterEnabled(true)
                    settingsStore.setCurfew(true, 22, 0, 6, 30)
                    lockCategoryInternal(AppCategory.SOCIAL, true)
                }
                AgeGroup.YOUNG_ADULT_18_25, AgeGroup.ADULT_26_PLUS -> {
                    settingsStore.setKeywordFilterEnabled(true)
                }
            }
            showMessage("Applied ${ageGroup.displayName} (${ageGroup.ageRange}) protection preset")
        }
    }

    private suspend fun lockCategoryInternal(category: AppCategory, lock: Boolean) {
        val matching = _installedApps.value.filter { it.category == category }
        if (matching.isNotEmpty()) {
            db.lockedAppDao().upsertAll(
                matching.map {
                    LockedAppEntity(
                        packageName = it.packageName,
                        appName = it.appName,
                        category = it.category.name,
                        isLocked = lock
                    )
                }
            )
        }
    }

    fun getUpcomingInspirations(daysCount: Int = 5): List<Pair<String, DailyInspirationItem>> {
        val state = uiState.value
        val todayIndex = (System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)).toInt()
        return (1..daysCount).map { offset ->
            val label = if (offset == 1) "Tomorrow" else "In $offset days"
            label to ScriptureRepository.selectInspirationForDay(
                dayIndex = todayIndex + offset,
                preference = state.settings.faithPreference,
                goal = state.settings.recoveryGoal
            )
        }
    }

    fun createDeviceAdminIntent(): Intent = PermissionUtils.createDeviceAdminIntent(app)

    private data class DataSliceA(
        val settings: UserSettingsState,
        val vpnStatus: VpnShieldStatus,
        val domains: List<BlockedDomainEntity>,
        val events: List<BlockedEventEntity>,
        val todayCount: Int
    )

    private data class DataSliceB(
        val lockedApps: List<LockedAppEntity>,
        val installedApps: List<InstalledAppInfo>,
        val checkIns: List<RecoveryCheckInEntity>,
        val bookmarks: Set<String>,
        val readiness: SystemReadinessState
    )
}
