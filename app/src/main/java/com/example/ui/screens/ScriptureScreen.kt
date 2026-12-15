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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ScriptureRepository
import com.example.data.ScriptureSource
import com.example.data.ScriptureTopic
import com.example.ui.SteadfastUiState

private enum class ReaderTabFilter(val label: String) {
    ALL("All"),
    BIBLE("Holy Bible"),
    QURAN("Holy Quran"),
    SAVED("Saved")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScriptureScreen(
    uiState: SteadfastUiState,
    onToggleBookmark: (String) -> Unit
) {
    var sourceFilter by remember { mutableStateOf(ReaderTabFilter.ALL) }
    var topicFilter by remember { mutableStateOf<ScriptureTopic?>(null) }
    var fontSizeSp by remember { mutableFloatStateOf(17f) }

    val passages = remember(sourceFilter, topicFilter, uiState.bookmarkedIds) {
        ScriptureRepository.passages.filter { passage ->
            val matchesSource = when (sourceFilter) {
                ReaderTabFilter.ALL -> true
                ReaderTabFilter.BIBLE -> passage.source == ScriptureSource.BIBLE
                ReaderTabFilter.QURAN -> passage.source == ScriptureSource.QURAN
                ReaderTabFilter.SAVED -> passage.id in uiState.bookmarkedIds
            }
            val matchesTopic = topicFilter == null || passage.topic == topicFilter
            matchesSource && matchesTopic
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
            item {
                Card(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.height(150.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_scripture_banner),
                            contentDescription = "Holy Bible and Holy Quran reading sanctuary",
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
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = "Bible & Quran Wisdom",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Reflections tailored for ${uiState.settings.ageGroup.displayName} (${uiState.settings.ageGroup.ageRange})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReaderTabFilter.entries.forEach { tab ->
                            FilterChip(
                                selected = sourceFilter == tab,
                                onClick = { sourceFilter = tab },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("scripture_tab_${tab.name.lowercase()}")
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = topicFilter == null,
                            onClick = { topicFilter = null },
                            label = { Text("All Topics") }
                        )
                        ScriptureTopic.entries.forEach { topic ->
                            FilterChip(
                                selected = topicFilter == topic,
                                onClick = { topicFilter = topic },
                                label = { Text(topic.displayName) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Text size (${fontSizeSp.toInt()}sp)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Slider(
                            value = fontSizeSp,
                            onValueChange = { fontSizeSp = it },
                            valueRange = 14f..24f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (passages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (sourceFilter == ReaderTabFilter.SAVED) {
                                    "Tap the bookmark icon on any Bible or Quran passage to save it here."
                                } else {
                                    "No passages match this filter."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(passages, key = { it.id }) { passage ->
                    val isBookmarked = passage.id in uiState.bookmarkedIds
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (passage.source == ScriptureSource.BIBLE) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "${passage.source.displayName} • ${passage.reference}",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(passage.id) },
                                    modifier = Modifier.testTag("bookmark_${passage.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save passage",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = passage.title,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Text(
                                text = "\"${passage.verseText}\"",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp + 8f).sp
                                ),
                                fontStyle = FontStyle.Italic
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${uiState.settings.ageGroup.displayName} Reflection",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = passage.reflectionFor(uiState.settings.ageGroup),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Action Step: ${passage.actionStep}",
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
