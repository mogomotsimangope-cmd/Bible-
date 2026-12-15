package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdultBlocklist
import com.example.data.CheckInStatus
import com.example.data.DnsFilterMode
import com.example.ui.SteadfastUiState
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.SosCoral
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShieldScreen(
    uiState: SteadfastUiState,
    testUrlDecision: AdultBlocklist.BlockDecision?,
    onToggleVpn: (Boolean) -> Unit,
    onSelectDnsMode: (DnsFilterMode) -> Unit,
    onToggleKeywordFilter: (Boolean) -> Unit,
    onAddCustomDomain: (String) -> Unit,
    onDeleteCustomDomain: (String) -> Unit,
    onTestUrl: (String) -> Unit,
    onClearLogs: () -> Unit,
    onOpenSos: () -> Unit,
    onQuickCheckIn: (CheckInStatus) -> Unit,
    onShowDnsArchitecture: () -> Unit,
    onRequestParentUnlock: (() -> Unit) -> Unit
) {
    var domainInput by remember { mutableStateOf("") }
    var testUrlInput by remember { mutableStateOf("") }
    val customDomains = remember(uiState.blockedDomains) {
        uiState.blockedDomains.filter { !it.isBuiltIn }
    }
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    val guardedAction: (() -> Unit) -> Unit = { action ->
        if (uiState.settings.isParentModeLocked && uiState.settings.hasParentPin) {
            onRequestParentUnlock(action)
        } else {
            action()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Sanctuary Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.height(190.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_sanctuary),
                            contentDescription = "Steadfast Sanctuary Dawn",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            Color.Black.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (uiState.vpnStatus.isRunning) {
                                        ShieldEmerald
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Shield,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (uiState.vpnStatus.isRunning) "Shield Active" else "Shield Standby",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    color = Color.White.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${uiState.settings.ageGroup.displayName} (${uiState.settings.ageGroup.ageRange})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "${uiState.streakDays} Days, ${uiState.streakHours} Hours Steadfast",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "\"${uiState.todayInspiration.quoteText}\" — ${uiState.todayInspiration.reference}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Urge SOS + Daily Check-In Row
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onOpenSos,
                                colors = ButtonDefaults.buttonColors(containerColor = SosCoral),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("urge_sos_button")
                            ) {
                                Icon(Icons.Filled.Warning, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Urge SOS Pause")
                            }

                            OutlinedButton(
                                onClick = { onQuickCheckIn(CheckInStatus.VICTORY) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("daily_pledge_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Stayed Strong")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Best streak: ${maxOf(uiState.streakDays, uiState.settings.longestStreakDays)} days • Blocked today: ${uiState.blockedTodayCount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { onQuickCheckIn(CheckInStatus.SLIP_RESET) },
                                modifier = Modifier.testTag("compassionate_reset_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Fresh Restart")
                            }
                        }
                    }
                }
            }

            // Local VPN DNS Adult Content Blocker Card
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Adult & Explicit Site Blocker",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (uiState.vpnStatus.isRunning) {
                                        "Local DNS sinkhole active • Upstream ${uiState.settings.dnsFilterMode.primaryDns}"
                                    } else {
                                        "Enable local VPN DNS filtering to block adult sites across all browsers & apps."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.vpnStatus.isRunning,
                                onCheckedChange = { wantEnable ->
                                    if (!wantEnable) {
                                        guardedAction { onToggleVpn(false) }
                                    } else {
                                        onToggleVpn(true)
                                    }
                                },
                                modifier = Modifier.testTag("vpn_shield_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Explicit Keyword & .xxx/.adult TLD Filter",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = uiState.settings.keywordFilterEnabled,
                                onCheckedChange = { enabled ->
                                    guardedAction { onToggleKeywordFilter(enabled) }
                                },
                                modifier = Modifier.testTag("keyword_filter_switch")
                            )
                        }

                        Text(
                            text = "Family-Safe Upstream DNS Provider",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DnsFilterMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.settings.dnsFilterMode == mode,
                                    onClick = { guardedAction { onSelectDnsMode(mode) } },
                                    label = { Text(mode.displayName) }
                                )
                            }
                        }

                        TextButton(
                            onClick = onShowDnsArchitecture,
                            modifier = Modifier.testTag("how_dns_works_button")
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("How Local VPN & DNS Privacy Works")
                        }
                    }
                }
            }

            // Interactive Site Safety Tester & Custom Blocklist
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Test Filter & Custom Blocked Domains",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = testUrlInput,
                                onValueChange = { testUrlInput = it },
                                label = { Text("Test website or URL") },
                                placeholder = { Text("e.g. pornhub.com or bbc.com") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_url_input")
                            )
                            Button(
                                onClick = { onTestUrl(testUrlInput) },
                                enabled = testUrlInput.isNotBlank(),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("test_url_button")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Test URL")
                            }
                        }

                        if (testUrlDecision != null) {
                            Surface(
                                color = if (testUrlDecision.blocked) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (testUrlDecision.blocked) Icons.Filled.Lock else Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (testUrlDecision.blocked) SosCoral else ShieldEmerald
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (testUrlDecision.blocked) "BLOCKED" else "ALLOWED",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = testUrlDecision.reason,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = domainInput,
                                onValueChange = { domainInput = it },
                                label = { Text("Add domain to blocklist") },
                                placeholder = { Text("e.g. trigger-site.com") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_domain_input")
                            )
                            Button(
                                onClick = {
                                    guardedAction {
                                        onAddCustomDomain(domainInput)
                                        domainInput = ""
                                    }
                                },
                                enabled = domainInput.isNotBlank(),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("add_custom_domain_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Add domain")
                            }
                        }

                        Text(
                            text = "${uiState.blockedDomains.count { it.isEnabled }} domains active in local sinkhole (${customDomains.size} custom)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        customDomains.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry.domain, style = MaterialTheme.typography.bodyMedium)
                                IconButton(
                                    onClick = { guardedAction { onDeleteCustomDomain(entry.domain) } }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Remove ${entry.domain}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Shield Activity Log
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Shield Activity",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (uiState.recentEvents.isNotEmpty()) {
                                TextButton(onClick = { guardedAction { onClearLogs() } }) {
                                    Text("Clear")
                                }
                            }
                        }

                        if (uiState.recentEvents.isEmpty()) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "No blocked events recorded yet. Your shield stands ready.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            uiState.recentEvents.take(8).forEach { event ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.target,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = event.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = timeFormatter.format(Date(event.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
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
