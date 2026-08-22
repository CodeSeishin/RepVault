package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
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

/** Custom popup, not DropdownMenu defaults - see plan §7. */
@Composable
fun ExerciseOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    actions: List<MenuAction>,
) {
    if (!expanded) return
    val colors = RepVaultTheme.colors
    Popup(
        alignment = Alignment.TopEnd,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 158.dp)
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
