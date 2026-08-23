package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/** Accent-filled CTA. [withGlow] matches the prototype's soft accent shadow on primary CTAs. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    withGlow: Boolean = false,
    fillWidth: Boolean = true,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
    shape: Shape = RepVaultTheme.shapes.button,
) {
    val colors = RepVaultTheme.colors
    val alpha = if (enabled) 1f else 0.4f
    Text(
        text = text,
        style = RepVaultTheme.typography.buttonLarge,
        color = colors.appSurface,
        textAlign = TextAlign.Center,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .then(
                if (withGlow && enabled) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = colors.accentGlow,
                        spotColor = colors.accentGlow,
                    )
                } else Modifier
            )
            .clip(shape)
            .background(colors.accent.copy(alpha = alpha))
            .then(if (!enabled) Modifier.semantics { disabled() } else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding),
    )
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(9.dp),
) {
    val colors = RepVaultTheme.colors
    Text(
        text = text,
        style = RepVaultTheme.typography.buttonSmall,
        color = colors.textPrimary,
        modifier = modifier
            .clip(shape)
            .background(colors.controlSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

/** "Start Routine" style - accent-outline, elevated surface fill. */
@Composable
fun AccentOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = RepVaultTheme.colors
    val shape = RepVaultTheme.shapes.buttonSmall
    val alpha = if (enabled) 1f else 0.4f
    Text(
        text = text,
        style = RepVaultTheme.typography.buttonMed,
        color = colors.accent.copy(alpha = colors.accent.alpha * alpha),
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.elevatedSurface)
            .border(BorderStroke(1.dp, colors.accentBorderSoft.copy(alpha = colors.accentBorderSoft.alpha * alpha)), shape)
            .then(if (!enabled) Modifier.semantics { disabled() } else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 11.dp),
    )
}

/** "Discard Routine" / "Discard Workout" style. */
@Composable
fun DestructiveOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    val shape = RepVaultTheme.shapes.button
    Text(
        text = text,
        style = RepVaultTheme.typography.bodyStrong,
        color = colors.statusFailure,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(BorderStroke(1.dp, colors.destructiveBorder), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
    )
}

/** "+ Add Set" style - full-width, controlSurface fill, centered text. */
@Composable
fun AddSetButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    val shape = RoundedCornerShape(9.dp)
    Text(
        text = text,
        style = RepVaultTheme.typography.buttonSmall.copy(fontSize = 12.5.sp),
        color = colors.textSoft,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.controlSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
    )
}

/** Plain text action for top bars (Cancel / Back / Save / Create). */
@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emphasized: Boolean = false,
) {
    val color = when {
        !enabled -> RepVaultTheme.colors.textVeryDim
        emphasized -> RepVaultTheme.colors.accent
        else -> RepVaultTheme.colors.textTertiary
    }
    Text(
        text = text,
        style = if (emphasized) RepVaultTheme.typography.buttonMed else RepVaultTheme.typography.bodyStrong,
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .then(if (!enabled) Modifier.semantics { disabled() } else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 6.dp),
    )
}
