package com.shadowhokageforge.repvault.ui.root

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/**
 * Floating banner shown on the root tabs while a workout session is active (issue #4). Tapping
 * the banner resumes Active Workout; the delete control discards the session in place, without
 * navigating.
 */
@Composable
fun ActiveSessionBannerRoute(onResume: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = appViewModel { it.activeSessionBannerViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (!state.visible) return
    ActiveSessionBanner(
        title = state.title,
        timerLabel = state.timerLabel,
        onResume = onResume,
        onDiscard = viewModel::discard,
        modifier = modifier,
    )
}

@Composable
private fun ActiveSessionBanner(
    title: String,
    timerLabel: String,
    onResume: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    val shape = RepVaultTheme.shapes.previewPanel
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(elevation = 10.dp, shape = shape, ambientColor = colors.menuShadow, spotColor = colors.menuShadow)
            .clip(shape)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.accentBorderSoft), shape)
            .clickable(onClickLabel = "Resume active workout", onClick = onResume)
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(text = title.uppercase(), style = RepVaultTheme.typography.monoLabel, color = colors.textMuted)
            Text(
                text = timerLabel,
                style = RepVaultTheme.typography.monoMetricSm,
                color = colors.accent,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(colors.statusFailureTint)
                .semantics { contentDescription = "Discard active workout" }
                .clickable(onClick = onDiscard),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "✕", style = RepVaultTheme.typography.buttonSmall, color = colors.statusFailure)
        }
    }
}
