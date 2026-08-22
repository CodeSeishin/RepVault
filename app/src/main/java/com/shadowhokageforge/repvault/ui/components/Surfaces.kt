package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    shape: Shape = RepVaultTheme.shapes.card,
    content: @Composable () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.cardSurface)
            .border(BorderStroke(1.dp, colors.borderCard), shape),
    ) { content() }
}

@Composable
fun InnerCard(
    modifier: Modifier = Modifier,
    shape: Shape = RepVaultTheme.shapes.previewPanel,
    content: @Composable () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.inputSurface)
            .border(BorderStroke(1.dp, colors.borderFaint), shape),
    ) { content() }
}

@Composable
private fun HeaderDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(RepVaultTheme.colors.borderSubtle),
    )
}

/** Root-screen sticky header: title + subtitle + trailing avatar/action, translucent scrim. */
@Composable
fun StickyHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = modifier.fillMaxWidth().background(colors.headerScrim)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RepVaultTheme.spacing.headerHorizontalRoot)
                .padding(top = 6.dp, bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = title, style = RepVaultTheme.typography.pageTitle, color = colors.textPrimary)
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = RepVaultTheme.typography.monoMeta,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
                trailing?.invoke()
            }
            bottomContent?.let {
                Box(modifier = Modifier.padding(top = 8.dp)) { it() }
            }
        }
        HeaderDivider()
    }
}

/** Secondary-screen top bar: left action / centered label / right action. Not TopAppBar. */
@Composable
fun SecondaryTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onLeftClick: (() -> Unit)? = null,
    leftText: String = "Cancel",
    leftEmphasized: Boolean = false,
    onRightClick: (() -> Unit)? = null,
    rightText: String? = null,
    rightEnabled: Boolean = true,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = modifier.fillMaxWidth().background(colors.headerScrim)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RepVaultTheme.spacing.headerHorizontalSecondary)
                .padding(top = 6.dp, bottom = if (bottomContent != null) 10.dp else 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (onLeftClick != null) {
                        TextAction(text = leftText, onClick = onLeftClick, emphasized = leftEmphasized)
                    }
                }
                Text(
                    text = title,
                    style = RepVaultTheme.typography.bodyStrong,
                    color = colors.textBody,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(2f),
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (onRightClick != null && rightText != null) {
                        TextAction(text = rightText, onClick = onRightClick, enabled = rightEnabled, emphasized = true)
                    }
                }
            }
            bottomContent?.invoke()
        }
        HeaderDivider()
    }
}
