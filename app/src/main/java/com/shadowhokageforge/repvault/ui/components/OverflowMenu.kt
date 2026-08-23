package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun OverflowTriggerButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(30.dp)
            .clip(RepVaultTheme.shapes.smallControl)
            .background(RepVaultTheme.colors.controlSurface)
            .semantics { contentDescription = "More options" }
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "···", style = RepVaultTheme.typography.buttonMed, color = RepVaultTheme.colors.textBody)
    }
}

data class MenuAction(val label: String, val destructive: Boolean = false, val onClick: () -> Unit)

/** Custom popup, not DropdownMenu defaults - see plan §7. [anchorWidth], when supplied, caps the
 * menu's width to the anchoring card's own width so it can never spill past the card's edges
 * (issue #9) - the menu keeps its compact, corner-anchored look, just clamped. */
@Composable
fun ExerciseOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    actions: List<MenuAction>,
    anchorWidth: Dp? = null,
) {
    if (!expanded) return
    val colors = RepVaultTheme.colors
    val density = LocalDensity.current
    // Always a PopupPositionProvider (not the alignment overload) so the clamped-vs-unclamped
    // cases share one code path; with no anchorWidth this reproduces the old TopEnd-anchored
    // behavior exactly (right edge of menu = right edge of trigger, opening downward).
    val positionProvider = remember(anchorWidth, density) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val unclampedX = anchorBounds.right - popupContentSize.width
                val x = if (anchorWidth != null) {
                    val cardLeftX = anchorBounds.right - with(density) { anchorWidth.roundToPx() }
                    unclampedX.coerceAtLeast(cardLeftX)
                } else {
                    unclampedX
                }
                return IntOffset(x = x, y = anchorBounds.bottom)
            }
        }
    }
    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            // IntrinsicSize.Max sizes the column to its widest child's natural (unstretched)
            // width first, so the widthIn bounds below clamp that natural size rather than the
            // popup's own loose incoming constraints - otherwise each MenuAction's fillMaxWidth()
            // would just grow the whole menu out to the max bound instead of hugging its content.
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .let { if (anchorWidth != null) it.widthIn(min = 158.dp, max = (anchorWidth - 16.dp).coerceAtLeast(158.dp)) else it.widthIn(min = 158.dp) }
                .shadow(elevation = 16.dp, shape = RepVaultTheme.shapes.menu, ambientColor = colors.menuShadow, spotColor = colors.menuShadow)
                .clip(RepVaultTheme.shapes.menu)
                .background(colors.elevatedSurface)
                .border(BorderStroke(1.dp, colors.borderStrong), RepVaultTheme.shapes.menu)
                .padding(5.dp),
        ) {
            actions.forEach { action ->
                Text(
                    text = action.label,
                    style = RepVaultTheme.typography.bodyStrong.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
                    color = if (action.destructive) colors.statusFailure else colors.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RepVaultTheme.shapes.menuItem)
                        .clickable {
                            action.onClick()
                            onDismiss()
                        }
                        .padding(horizontal = 11.dp, vertical = 9.dp),
                )
            }
        }
    }
}
