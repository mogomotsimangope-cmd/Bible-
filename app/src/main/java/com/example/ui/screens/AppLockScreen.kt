package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppCategory
import com.example.data.InstalledAppInfo
import com.example.notifications.InspirationScheduler
import com.example.ui.SteadfastUiState
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ShieldEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppLockScreen(
    uiState: SteadfastUiState,
    onToggleAppLockService: (Boolean) -> Unit,
    onToggleAppLocked: (InstalledAppInfo, Boolean) -> Unit,
    onLockCategory: (AppCategory, Boolean) -> Unit,
    onUpdateCurfew: (Boolean, Int, Int, Int, Int) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onRequestParentUnlock: (() -> Unit) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }

    val lockedMap = remember(uiState.lockedApps) {
        uiState.lockedApps.associateBy { it.packageName }
    }

    val filteredApps = remember(uiState.installedApps, searchQuery, selectedCategory) {
        uiState.installedApps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.appName.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || app.category == selectedCategory
            matchesQuery && matchesCat
        }
    }

    val guardedAction: (() -> Unit) -> Unit = { action ->
        if (uiState.settings.isParentModeLocked && uiState.settings.hasParentPin) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App Lock Master Control
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "App Lock & Screen Guard",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${uiState.lockedApps.count { it.isLocked }} apps protected behind Guardian PIN & scripture pause.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.settings.isAppLockEnabled,
                                onCheckedChange = { enable ->
                                    if (!enable) {
                                        guardedAction { onToggleAppLockService(false) }
                                    } else {
                                        onToggleAppLockService(true)
                                    }
                                },
                                modifier = Modifier.testTag("app_lock_master_switch")
                            )
                        }

                        val ready = uiState.systemReadiness.hasUsageAccess || uiState.systemReadiness.hasAccessibility
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (ready) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (ready) ShieldEmerald else CautionAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (ready) {
                                    "Detection active (${if (uiState.systemReadiness.hasAccessibility) "Instant Accessibility" else "Usage Access"})"
                                } else {
                                    "Grant Usage Access or Accessibility so Steadfast can lock opened apps."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (!ready) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onOpenUsageAccess,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("grant_usage_access_button")
                                ) {
                                    Text("Usage Access")
                                }
                                OutlinedButton(
                                    onClick = onOpenAccessibility,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("grant_accessibility_button")
                                ) {
                                    Text("Accessibility")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Category Lock Actions & Curfew
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Quick Category Locks", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { guardedAction { onLockCategory(AppCategory.BROWSER, true) } },
                                modifier = Modifier.testTag("lock_browsers_button")
                            ) {
                                Text("Lock All Browsers")
                            }
                            OutlinedButton(
                                onClick = { guardedAction { onLockCategory(AppCategory.SOCIAL, true) } },
                                modifier = Modifier.testTag("lock_social_button")
                            ) {
                                Text("Lock Social Media")
                            }
                            OutlinedButton(
                                onClick = { guardedAction { onLockCategory(AppCategory.VIDEO, true) } },
                                modifier = Modifier.testTag("lock_video_button")
                            ) {
                                Text("Lock Video Apps")
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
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
                                    Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Bedtime & Late-Night Curfew", style = MaterialTheme.typography.titleSmall)
                                    val s = uiState.settings
                                    Text(
                                        text = "${InspirationScheduler.formatTime12h(s.curfewStartHour, s.curfewStartMinute)} – ${InspirationScheduler.formatTime12h(s.curfewEndHour, s.curfewEndMinute)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.settings.curfewEnabled,
                                onCheckedChange = { enable ->
                                    val s = uiState.settings
                                    guardedAction {
                                        onUpdateCurfew(
                                            enable,
                                            s.curfewStartHour,
                                            s.curfewStartMinute,
                                            s.curfewEndHour,
                                            s.curfewEndMinute
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("curfew_switch")
                            )
                        }
                    }
                }
            }

            // Search & Filter Installed Apps
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search installed apps") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_apps_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All (${uiState.installedApps.size})") }
                        )
                        AppCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.displayName) }
                            )
                        }
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Apps, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "No matching apps found on this device.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(filteredApps, key = { it.packageName }) { appInfo ->
                    val isLocked = lockedMap[appInfo.packageName]?.isLocked == true
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(appInfo.appName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${appInfo.category.displayName} • ${appInfo.packageName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isLocked,
                                onCheckedChange = { shouldLock ->
                                    if (!shouldLock) {
                                        guardedAction { onToggleAppLocked(appInfo, false) }
                                    } else {
                                        onToggleAppLocked(appInfo, true)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
