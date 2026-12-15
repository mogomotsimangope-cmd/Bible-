package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AgeGroup
import com.example.ui.SteadfastUiState
import com.example.ui.theme.ShieldEmerald

@Composable
fun FamilySettingsScreen(
    uiState: SteadfastUiState,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onOpenSetPinDialog: () -> Unit,
    onToggleParentLock: (Boolean) -> Unit,
    onRequestDeviceAdmin: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onStartVpnShield: () -> Unit,
    onRequestParentUnlock: (() -> Unit) -> Unit
) {
    val s = uiState.settings
    val guardedAction: (() -> Unit) -> Unit = { action ->
        if (s.isParentModeLocked && s.hasParentPin) {
            onRequestParentUnlock(action)
        } else {
            action()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Guardian / Parent PIN Lock Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (s.isParentModeLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Parent & Guardian PIN Lock",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = when {
                                            !s.hasParentPin -> "Set a PIN to protect settings on a child's phone."
                                            s.isParentModeLocked -> "Settings locked. PIN required to change protection."
                                            else -> "Parent Mode unlocked for setup."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (s.hasParentPin) {
                                Switch(
                                    checked = s.isParentModeLocked,
                                    onCheckedChange = { shouldLock ->
                                        if (!shouldLock) {
                                            onRequestParentUnlock { onToggleParentLock(false) }
                                        } else {
                                            onToggleParentLock(true)
                                        }
                                    },
                                    modifier = Modifier.testTag("parent_lock_switch")
                                )
                            }
                        }

                        Button(
                            onClick = { guardedAction { onOpenSetPinDialog() } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("set_guardian_pin_button")
                        ) {
                            Text(if (s.hasParentPin) "Change Guardian PIN" else "Create Guardian PIN")
                        }
                    }
                }
            }

            // Age-Group Profile Selector
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.ChildCare,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Age Group & Protection Preset",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "Choose who is using this device so Steadfast adapts DNS strictness, app lock defaults, and Bible/Quran reading notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AgeGroup.entries.forEach { group ->
                            val selected = s.ageGroup == group
                            Surface(
                                onClick = { guardedAction { onSelectAgeGroup(group) } },
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("age_group_${group.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { guardedAction { onSelectAgeGroup(group) } }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${group.displayName} (${group.ageRange}) • ${group.defaultStrictMode}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = group.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Child's Phone Guided Setup Checklist
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Child Device Setup Checklist",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        ChecklistRow(
                            title = "1. Guardian PIN Created",
                            done = s.hasParentPin,
                            actionLabel = "Set PIN",
                            onAction = { guardedAction { onOpenSetPinDialog() } }
                        )
                        ChecklistRow(
                            title = "2. Adult Site VPN DNS Shield Active",
                            done = uiState.vpnStatus.isRunning,
                            actionLabel = "Activate",
                            onAction = onStartVpnShield
                        )
                        ChecklistRow(
                            title = "3. App Lock Usage Access",
                            done = uiState.systemReadiness.hasUsageAccess,
                            actionLabel = "Grant",
                            onAction = onOpenUsageAccess
                        )
                        ChecklistRow(
                            title = "4. Instant Accessibility Lock",
                            done = uiState.systemReadiness.hasAccessibility,
                            actionLabel = "Enable",
                            onAction = onOpenAccessibility
                        )
                        ChecklistRow(
                            title = "5. Tamper Protection (Device Admin)",
                            done = uiState.systemReadiness.isDeviceAdminActive,
                            actionLabel = "Enable",
                            onAction = onRequestDeviceAdmin
                        )
                        ChecklistRow(
                            title = "6. Daily Spiritual Reminders",
                            done = s.notificationsEnabled && uiState.systemReadiness.hasNotificationPermission,
                            actionLabel = "Active",
                            onAction = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    title: String,
    done: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (done) ShieldEmerald else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
        if (!done) {
            OutlinedButton(
                onClick = onAction,
                modifier = Modifier.height(40.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}
