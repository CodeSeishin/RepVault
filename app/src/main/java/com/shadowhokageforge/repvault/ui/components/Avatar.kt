package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun InitialsAvatar(
    initials: String,
    size: Dp,
    modifier: Modifier = Modifier,
    gradientEnd: Color = RepVaultTheme.colors.accentDeep,
    fontSize: TextUnit = (size.value * 0.36f).sp,
) {
    val colors = RepVaultTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.linearGradient(
                    colors = listOf(colors.accent, gradientEnd),
                    start = Offset(0f, 0f),
                    end = Offset(1f, 1f),
                ),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = RepVaultTheme.typography.cardTitle.copy(fontSize = fontSize),
            color = colors.appSurface,
        )
    }
}
