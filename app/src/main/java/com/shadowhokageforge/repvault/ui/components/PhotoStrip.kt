package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/**
 * [ASSUMPTION] History photo strips are patterned CSS-stripe placeholders in the prototype -
 * there is no real image data (plan §16).
 */
@Composable
fun PhotoPlaceholderStrip(captions: List<String>, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(captions) { caption ->
            Box(
                modifier = Modifier
                    .size(width = 148.dp, height = 112.dp)
                    .clip(RepVaultTheme.shapes.photoTile)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(colors.photoStripeA, colors.photoStripeB, colors.photoStripeA),
                            tileMode = TileMode.Repeated,
                        ),
                    )
                    .border(BorderStroke(1.dp, colors.borderDefault), RepVaultTheme.shapes.photoTile)
                    .padding(8.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Text(text = caption, style = RepVaultTheme.typography.monoChartLabel, color = colors.textDim)
            }
        }
    }
}
