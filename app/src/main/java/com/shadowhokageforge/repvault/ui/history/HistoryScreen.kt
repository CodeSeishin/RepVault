package com.shadowhokageforge.repvault.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.ExerciseOverflowMenu
import com.shadowhokageforge.repvault.ui.components.InitialsAvatar
import com.shadowhokageforge.repvault.ui.components.MenuAction
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricRow
import com.shadowhokageforge.repvault.ui.components.OverflowTriggerButton
import com.shadowhokageforge.repvault.ui.components.PhotoPlaceholderStrip
import com.shadowhokageforge.repvault.ui.components.StickyHeader
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun HistoryRoute(onWorkoutClick: (String) -> Unit) {
    val viewModel = appViewModel { it.historyViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onWorkoutClick = onWorkoutClick,
        onDeleteWorkout = viewModel::deleteWorkout,
    )
}

@Composable
fun HistoryScreen(state: HistoryUiState, onWorkoutClick: (String) -> Unit, onDeleteWorkout: (String) -> Unit) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        StickyHeader(
            title = "History",
            subtitle = "${state.workoutCount} WORKOUTS · ${state.totalHours} H TOTAL",
            trailing = { InitialsAvatar(initials = state.initials, size = 38.dp) },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(state.cards, key = { it.id }) { card ->
                HistoryCard(
                    card = card,
                    onDetailClick = { onWorkoutClick(card.id) },
                    onDelete = { onDeleteWorkout(card.id) },
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(card: HistoryCardData, onDetailClick: () -> Unit, onDelete: () -> Unit) {
    val colors = RepVaultTheme.colors
    val density = LocalDensity.current
    var menuExpanded by remember { mutableStateOf(false) }
    var cardWidth by remember { mutableStateOf(0.dp) }
    com.shadowhokageforge.repvault.ui.components.DarkCard(
        shape = RepVaultTheme.shapes.largeCard,
        modifier = Modifier.fillMaxWidth().onSizeChanged { cardWidth = with(density) { it.width.toDp() } },
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 15.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = card.title, style = RepVaultTheme.typography.cardTitle, color = colors.textPrimary)
                    Text(
                        text = card.timestampLabel,
                        style = RepVaultTheme.typography.monoMeta,
                        color = colors.textMuted,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                Box {
                    OverflowTriggerButton(onClick = { menuExpanded = true })
                    ExerciseOverflowMenu(
                        expanded = menuExpanded,
                        onDismiss = { menuExpanded = false },
                        actions = listOf(
                            MenuAction("View details", onClick = onDetailClick),
                            MenuAction("Delete workout", destructive = true, onClick = onDelete),
                        ),
                        anchorWidth = cardWidth,
                    )
                }
            }
            if (card.description.isNotBlank()) {
                Text(
                    text = card.description,
                    style = RepVaultTheme.typography.bodyLoose,
                    color = colors.textBody,
                    modifier = Modifier.padding(top = 10.dp, start = 16.dp, end = 16.dp),
                )
            }
            MetricRow(
                cells = listOf(
                    MetricCellData("TIME", card.timeLabel),
                    MetricCellData("VOLUME", card.volumeLabel),
                    MetricCellData("PRs", card.prCount.toString(), colors.statusWarmup),
                ),
                modifier = Modifier.padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 4.dp),
            )
            if (card.photoCaptions.isNotEmpty()) {
                PhotoPlaceholderStrip(
                    captions = card.photoCaptions,
                    modifier = Modifier.padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 2.dp),
                )
            }
            com.shadowhokageforge.repvault.ui.components.InnerCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 14.dp, bottom = 12.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    card.previewExercises.forEach { preview ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RepVaultTheme.shapes.countChip)
                                    .background(colors.elevatedSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = "${preview.setCount}×", style = RepVaultTheme.typography.monoValue.copy(fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp)), color = colors.textNeutral)
                            }
                            Text(
                                text = preview.name,
                                style = RepVaultTheme.typography.pickerName,
                                color = colors.textValue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = card.moreLabel,
                        style = RepVaultTheme.typography.buttonSmall,
                        color = colors.accent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable(onClick = onDetailClick),
                    )
                }
            }
        }
    }
}
