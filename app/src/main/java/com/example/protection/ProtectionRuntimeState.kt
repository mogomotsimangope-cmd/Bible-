package com.example.protection

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

object ProtectionRuntimeState {
    private val tempUnlockedUntil = ConcurrentHashMap<String, Long>()

    @Volatile
    var lockedPackages: Set<String> = emptySet()

    @Volatile
    var isAppLockActive: Boolean = false

    @Volatile
    var curfewEnabled: Boolean = false

    @Volatile
    var curfewStartMinutes: Int = 22 * 60

    @Volatile
    var curfewEndMinutes: Int = 6 * 60 + 30

    private val _accessibilityEnabled = MutableStateFlow(false)
    val accessibilityEnabled: StateFlow<Boolean> = _accessibilityEnabled.asStateFlow()

    private val _usageMonitorRunning = MutableStateFlow(false)
    val usageMonitorRunning: StateFlow<Boolean> = _usageMonitorRunning.asStateFlow()

    fun setAccessibilityActive(active: Boolean) {
        _accessibilityEnabled.value = active
    }

    fun setUsageMonitorRunning(running: Boolean) {
        _usageMonitorRunning.value = running
    }

    fun grantTemporaryUnlock(packageName: String, durationMillis: Long = 10 * 60_000L) {
        tempUnlockedUntil[packageName] = System.currentTimeMillis() + durationMillis
    }

    fun shouldBlockPackage(packageName: String, ownPackageName: String): Boolean {
        if (packageName.isBlank() || packageName == ownPackageName) return false
        if (packageName == "com.android.systemui" || packageName.contains("launcher")) return false

        val unlockedExpiry = tempUnlockedUntil[packageName]
        if (unlockedExpiry != null && System.currentTimeMillis() < unlockedExpiry) {
            return false
        }

        if (!isAppLockActive) return false

        val explicitlyLocked = packageName in lockedPackages
        val inCurfew = curfewEnabled && isCurrentTimeInCurfew()
        return explicitlyLocked || inCurfew
    }

    fun isCurrentTimeInCurfew(): Boolean {
        val cal = Calendar.getInstance()
        val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return if (curfewStartMinutes <= curfewEndMinutes) {
            nowMins in curfewStartMinutes until curfewEndMinutes
        } else {
            nowMins >= curfewStartMinutes || nowMins < curfewEndMinutes
        }
    }
}
