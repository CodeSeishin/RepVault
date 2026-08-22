package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.domain.model.REST_TIMER_OPTIONS
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/**
 * Cycles Normal(running count)/W/F/D (contract §9). [normalNumber] is the running count of
 * untagged sets only - a W/F/D-tagged set does not consume a number (plan §13.corrections).
 */
@Composable
fun SetStatusBadge(
    status: SetStatus,
    normalNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    data class Style(val bg: Color, val fg: Color, val label: String, val description: String)
    val style = when (status) {
        SetStatus.NORMAL -> Style(colors.controlSurface, colors.textNeutral, normalNumber.toString(), "Set $normalNumber, normal")
        SetStatus.WARMUP -> Style(colors.statusWarmupTint, colors.statusWarmup, "W", "Set $normalNumber, warm-up")
        SetStatus.FAILURE -> Style(colors.statusFailureTint, colors.statusFailure, "F", "Set $normalNumber, failure")
        SetStatus.DROP -> Style(colors.statusDropTint, colors.statusDrop, "D", "Set $normalNumber, drop set")
    }
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RepVaultTheme.shapes.smallControl)
            .background(style.bg)
            .semantics { stateDescription = style.description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = style.label, style = RepVaultTheme.typography.monoValue, color = style.fg)
    }
}

@Composable
fun SetCompleteToggle(
    completed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = RepVaultTheme.colors
    val bg = if (completed) colors.accent else colors.controlSurface
    val fg = when {
        completed -> colors.appSurface
        !enabled -> colors.textVeryDim.copy(alpha = 0.4f)
        else -> colors.textVeryDim
    }
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RepVaultTheme.shapes.smallControl)
            .background(bg)
            .semantics {
                contentDescription = "Mark set complete"
                stateDescription = if (completed) "Completed" else "Not completed"
            }
            .clickable(enabled = enabled || completed, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "✓", style = RepVaultTheme.typography.buttonSmall, color = fg)
    }
}

/** Fixed 34dp height to match [SetStatusBadge]/[SetCompleteToggle] - NOT fillMaxSize(), which
 * collapses to zero height inside a Row measured with unbounded height (this was why the
 * remove-set tap target was effectively unclickable). */
@Composable
fun RemoveSetButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics { contentDescription = "Remove set" }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "✕",
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = RepVaultTheme.typography.body.fontFamily,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                fontSize = 15.sp,
            ),
            color = RepVaultTheme.colors.textVeryDim,
        )
    }
}

@Composable
fun RestTimerControl(restSeconds: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = "Rest timer: ${Formatters.restLabel(restSeconds)}",
        style = RepVaultTheme.typography.buttonSmall,
        color = RepVaultTheme.colors.accent,
        modifier = modifier
            .semantics { contentDescription = "Rest timer, currently ${Formatters.restLabel(restSeconds)}" }
            .clickable {
                onClick()
            },
    )
}

fun nextRestSeconds(current: Int): Int {
    val i = REST_TIMER_OPTIONS.indexOf(current)
    return REST_TIMER_OPTIONS[(i + 1).mod(REST_TIMER_OPTIONS.size)]
}
