package com.example.ui.screens

import android.app.TimePickerDialog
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CheckInStatus
import com.example.data.DailyInspirationItem
import com.example.data.FaithPreference
import com.example.data.RecoveryGoal
import com.example.notifications.InspirationScheduler
import com.example.ui.SteadfastUiState
import com.example.ui.theme.ShieldEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InspirationScreen(
    uiState: SteadfastUiState,
    upcomingQueue: List<Pair<String, DailyInspirationItem>>,
    onRequestNotificationPermission: () -> Unit,
    onSelectFaithPreference: (FaithPreference) -> Unit,
    onUpdateSchedule: (Boolean, Int, Int, Boolean, Int, Int, RecoveryGoal) -> Unit,
    onSendTestNotification: (Boolean) -> Unit,
    onSubmitCheckIn: (CheckInStatus, String, String) -> Unit
) {
    val context = LocalContext.current
    val s = uiState.settings
    var triggerText by remember { mutableStateOf("") }
    var reflectionText by remember { mutableStateOf("") }
    val dateFormatter = remember { SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()) }

    val openMorningPicker = {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onUpdateSchedule(
                    s.notificationsEnabled,
                    hour,
                    minute,
                    s.eveningReminderEnabled,
                    s.eveningHour,
                    s.eveningMinute,
                    s.recoveryGoal
                )
            },
            s.notifHour,
            s.notifMinute,
            false
        ).show()
    }

    val openEveningPicker = {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onUpdateSchedule(
                    s.notificationsEnabled,
                    s.notifHour,
                    s.notifMinute,
                    s.eveningReminderEnabled,
                    hour,
                    minute,
                    s.recoveryGoal
                )
            },
            s.eveningHour,
            s.eveningMinute,
            false
        ).show()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notification Permission Banner (Android 13+)
            if (!uiState.systemReadiness.hasNotificationPermission) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Enable Daily Inspiration Notifications",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Allow notifications so Steadfast can deliver your daily Bible or Quran encouragement at your chosen recovery times.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("grant_notifications_button")
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Allow Notifications")
                            }
                        }
                    }
                }
            }

            // Faith Preference & Schedule Configuration Card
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Daily Spiritual Inspiration",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = InspirationScheduler.formatNextTriggerSummary(
                                        s.notifHour,
                                        s.notifMinute,
                                        s.notificationsEnabled
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(
                                checked = s.notificationsEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSchedule(
                                        enabled,
                                        s.notifHour,
                                        s.notifMinute,
                                        s.eveningReminderEnabled,
                                        s.eveningHour,
                                        s.eveningMinute,
                                        s.recoveryGoal
                                    )
                                },
                                modifier = Modifier.testTag("daily_notif_switch")
                            )
                        }

                        Text(
                            text = "Scripture Preference for Notifications",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FaithPreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = s.faithPreference == pref,
                                    onClick = { onSelectFaithPreference(pref) },
                                    label = { Text(pref.displayName) },
                                    modifier = Modifier.testTag("faith_pref_${pref.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = "Recovery Goal Focus",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecoveryGoal.entries.forEach { goal ->
                                FilterChip(
                                    selected = s.recoveryGoal == goal,
                                    onClick = {
                                        onUpdateSchedule(
                                            s.notificationsEnabled,
                                            s.notifHour,
                                            s.notifMinute,
                                            s.eveningReminderEnabled,
                                            s.eveningHour,
                                            s.eveningMinute,
                                            goal
                                        )
                                    },
                                    label = { Text(goal.displayName) }
                                )
                            }
                        }

                        // Morning & Evening Reminder Times
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = openMorningPicker,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("morning_time_button")
                            ) {
                                Icon(Icons.Filled.AccessTime, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Morning: ${InspirationScheduler.formatTime12h(s.notifHour, s.notifMinute)}")
                            }

                            OutlinedButton(
                                onClick = openEveningPicker,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("evening_time_button")
                            ) {
                                Icon(Icons.Filled.AccessTime, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Evening: ${InspirationScheduler.formatTime12h(s.eveningHour, s.eveningMinute)}")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Include Evening Reset Check-In Reminder",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = s.eveningReminderEnabled,
                                onCheckedChange = { eveningOn ->
                                    onUpdateSchedule(
                                        s.notificationsEnabled,
                                        s.notifHour,
                                        s.notifMinute,
                                        eveningOn,
                                        s.eveningHour,
                                        s.eveningMinute,
                                        s.recoveryGoal
                                    )
                                },
                                modifier = Modifier.testTag("evening_notif_switch")
                            )
                        }

                        Button(
                            onClick = { onSendTestNotification(false) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("send_test_notification_button")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview & Send Test Inspiration Now")
                        }
                    }
                }
            }

            // Upcoming Scheduled Inspiration Queue
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Upcoming Scheduled Reminders",
                            style = MaterialTheme.typography.titleMedium
                        )
                        upcomingQueue.forEach { (dayLabel, item) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "$dayLabel • ${item.reference} (${item.preference.displayName})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "\"${item.quoteText}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.recoveryReflection,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recovery Milestones & Reflection Journal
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
                                Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recovery Milestones", style = MaterialTheme.typography.titleMedium)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 3, 7, 14, 30, 90).forEach { milestone ->
                                val achieved = uiState.streakDays >= milestone ||
                                    uiState.settings.longestStreakDays >= milestone
                                Surface(
                                    color = if (achieved) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (achieved) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = ShieldEmerald,
                                                modifier = Modifier.padding(end = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "${milestone}d",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = triggerText,
                            onValueChange = { triggerText = it },
                            label = { Text("Trigger noticed today (optional)") },
                            placeholder = { Text("e.g. Late night boredom, stress") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_trigger_input")
                        )

                        OutlinedTextField(
                            value = reflectionText,
                            onValueChange = { reflectionText = it },
                            label = { Text("Personal reflection or prayer") },
                            placeholder = { Text("Write a quick note for your recovery journey...") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_journal_input")
                        )

                        Button(
                            onClick = {
                                onSubmitCheckIn(CheckInStatus.VICTORY, triggerText, reflectionText)
                                triggerText = ""
                                reflectionText = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_checkin_button")
                        ) {
                            Text("Save Daily Check-In")
                        }

                        if (uiState.checkIns.isNotEmpty()) {
                            Text("Recent Check-Ins", style = MaterialTheme.typography.labelLarge)
                            uiState.checkIns.take(5).forEach { entry ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = CheckInStatus.entries.firstOrNull { it.name == entry.status }?.displayName
                                                    ?: entry.status,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = dateFormatter.format(Date(entry.timestamp)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (entry.triggerNote.isNotBlank()) {
                                            Text(
                                                text = "Trigger: ${entry.triggerNote}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        if (entry.journalNote.isNotBlank()) {
                                            Text(
                                                text = entry.journalNote,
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
            }
        }
    }
}
