package com.shadowhokageforge.repvault.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.ChartMetric
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.domain.model.SyncState
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.InitialsAvatar
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.RangeTabs
import com.shadowhokageforge.repvault.ui.components.SegmentedControl
import com.shadowhokageforge.repvault.ui.components.StickyHeader
import com.shadowhokageforge.repvault.ui.components.TextAction
import com.shadowhokageforge.repvault.ui.components.TrainingBarChart
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun ProfileRoute(onEditProfile: () -> Unit, onOpenWeightHistory: () -> Unit) {
    val viewModel = appViewModel { it.profileViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileScreen(
        state = state,
        onMetricChange = viewModel::setMetric,
        onRangeChange = viewModel::setRange,
        onSync = viewModel::sync,
        onEditProfile = onEditProfile,
        onOpenWeightHistory = onOpenWeightHistory,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onMetricChange: (ChartMetric) -> Unit,
    onRangeChange: (ChartRange) -> Unit,
    onSync: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenWeightHistory: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        StickyHeader(
            title = "Profile",
            trailing = { TextAction(text = "Edit", onClick = onEditProfile, emphasized = true) },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(initials = state.initials, size = 62.dp)
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text(text = state.name, style = RepVaultTheme.typography.profileName, color = colors.textPrimary)
                        Text(
                            text = state.sinceLabel,
                            style = RepVaultTheme.typography.monoMeta,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf(
                        MetricCellData("Workouts", state.workoutCount.toString()),
                        MetricCellData("Hours", state.totalHours.toString()),
                        MetricCellData("PRs", state.personalRecords.toString(), colors.statusWarmup),
                    ).forEach { cell ->
                        DarkCard(modifier = Modifier.weight(1f), shape = RepVaultTheme.shapes.metricCard) {
                            com.shadowhokageforge.repvault.ui.components.MetricCell(
                                label = cell.label, value = cell.value, valueColor = cell.color,
                                valueStyle = RepVaultTheme.typography.monoMetricXl,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
            item {
                DarkCard(shape = RepVaultTheme.shapes.largeCard, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 12.dp)) {
                        Text(
                            text = state.chartData.caption,
                            style = RepVaultTheme.typography.monoLabel.copy(fontSize = 9.5.sp),
                            color = colors.textDim,
                        )
                        Text(
                            text = state.chartData.total,
                            style = RepVaultTheme.typography.monoMetricLg.copy(fontSize = 21.sp),
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Row(modifier = Modifier.padding(top = 12.dp)) {
                            SegmentedControl(
                                options = listOf(ChartMetric.VOLUME, ChartMetric.HOURS),
                                selected = state.metric,
                                onSelect = onMetricChange,
                                label = { if (it == ChartMetric.VOLUME) "Volume" else "Hours" },
                            )
                        }
                        TrainingBarChart(bars = state.chartData.bars, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
                        androidx.compose.foundation.layout.Spacer(Modifier.height(11.dp))
                        RangeTabs(
                            options = listOf(ChartRange.THREE_MONTHS, ChartRange.ONE_YEAR, ChartRange.ALL_TIME),
                            selected = state.range,
                            onSelect = onRangeChange,
                            label = {
                                when (it) {
                                    ChartRange.THREE_MONTHS -> "3 months"
                                    ChartRange.ONE_YEAR -> "1 year"
                                    ChartRange.ALL_TIME -> "All time"
                                }
                            },
                        )
                    }
                }
            }
            item {
                BodyweightCard(
                    weightLabel = state.currentWeightLabel,
                    deltaLabel = state.weightDeltaLabel,
                    onClick = onOpenWeightHistory,
                )
            }
            item {
                CloudSyncCard(state.syncState, onSync)
            }
        }
    }
}

@Composable
private fun BodyweightCard(weightLabel: String, deltaLabel: String?, onClick: () -> Unit) {
    val colors = RepVaultTheme.colors
    DarkCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = "Bodyweight", style = RepVaultTheme.typography.exerciseTitle.copy(fontSize = 14.5.sp), color = colors.textPrimary)
                if (deltaLabel != null) {
                    Text(text = "$deltaLabel since first log", style = RepVaultTheme.typography.monoMeta, color = colors.textMuted, modifier = Modifier.padding(top = 3.dp))
                }
            }
            Text(text = weightLabel, style = RepVaultTheme.typography.monoMetricSm, color = colors.textPrimary)
        }
    }
}

@Composable
private fun CloudSyncCard(syncState: SyncState, onSync: () -> Unit) {
    val colors = RepVaultTheme.colors
    val statusText = when (syncState) {
        is SyncState.Pending -> "${syncState.sessionsPending} SESSIONS PENDING UPLOAD"
        is SyncState.Syncing -> "UPLOADING ${syncState.sessionsCount} SESSIONS"
        SyncState.SyncedJustNow -> "LAST SYNCED JUST NOW"
    }
    val isSyncing = syncState is SyncState.Syncing
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = "Cloud sync", style = RepVaultTheme.typography.exerciseTitle.copy(fontSize = 14.5.sp), color = colors.textPrimary)
                Text(text = statusText, style = RepVaultTheme.typography.monoMeta, color = colors.textMuted, modifier = Modifier.padding(top = 3.dp))
            }
            Text(
                text = if (isSyncing) "Syncing…" else "Sync now",
                style = RepVaultTheme.typography.buttonMed.copy(fontSize = 13.sp),
                color = if (isSyncing) colors.textMuted else colors.accent,
                modifier = Modifier
                    .clip(RepVaultTheme.shapes.previewPanel)
                    .background(if (isSyncing) colors.controlSurface else colors.elevatedSurface)
                    .border(BorderStroke(1.dp, colors.borderDefault), RepVaultTheme.shapes.previewPanel)
                    .then(if (!isSyncing) Modifier.clickable(onClick = onSync) else Modifier)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}
