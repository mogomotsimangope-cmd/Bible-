package com.example.protection

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.example.data.BlockedEventEntity
import com.example.data.SteadfastDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SteadfastAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastBlockedPkg = ""
    private var lastBlockedAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        ProtectionRuntimeState.setAccessibilityActive(true)
        val db = SteadfastDatabase.getInstance(this)
        scope.launch {
            db.lockedAppDao().observeAll().collect { list ->
                ProtectionRuntimeState.lockedPackages =
                    list.filter { it.isLocked }.map { it.packageName }.toSet()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        if (ProtectionRuntimeState.shouldBlockPackage(pkg, packageName)) {
            val now = System.currentTimeMillis()
            if (pkg != lastBlockedPkg || now - lastBlockedAt > 2000L) {
                lastBlockedPkg = pkg
                lastBlockedAt = now
                scope.launch {
                    SteadfastDatabase.getInstance(this@SteadfastAccessibilityService)
                        .blockedEventDao()
                        .insert(
                            BlockedEventEntity(
                                target = pkg,
                                eventType = "APP_LOCKED",
                                reason = "Instant Accessibility App Lock"
                            )
                        )
                }
                AppLockShieldActivity.launch(this, pkg)
            }
        }
    }

    override fun onInterrupt() {
        ProtectionRuntimeState.setAccessibilityActive(false)
    }

    override fun onDestroy() {
        ProtectionRuntimeState.setAccessibilityActive(false)
        super.onDestroy()
    }
}
