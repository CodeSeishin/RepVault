package com.shadowhokageforge.repvault.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class RepVaultShapes(
    val largeCard: Shape = RoundedCornerShape(18.dp),
    val card: Shape = RoundedCornerShape(16.dp),
    val metricCard: Shape = RoundedCornerShape(13.dp),
    val button: Shape = RoundedCornerShape(13.dp),
    val buttonSmall: Shape = RoundedCornerShape(11.dp),
    val input: Shape = RoundedCornerShape(12.dp),
    val smallControl: Shape = RoundedCornerShape(8.dp),
    val chipPill: Shape = CircleShape,
    val previewPanel: Shape = RoundedCornerShape(13.dp),
    val photoTile: Shape = RoundedCornerShape(12.dp),
    val countChip: Shape = RoundedCornerShape(6.dp),
    val menu: Shape = RoundedCornerShape(12.dp),
    val menuItem: Shape = RoundedCornerShape(8.dp),
)

val LocalRepVaultShapes = staticCompositionLocalOf { RepVaultShapes() }

@Immutable
data class RepVaultSpacing(
    val space2: Dp = 2.dp,
    val space4: Dp = 4.dp,
    val space6: Dp = 6.dp,
    val space8: Dp = 8.dp,
    val space10: Dp = 10.dp,
    val space12: Dp = 12.dp,
    val space14: Dp = 14.dp,
    val space16: Dp = 16.dp,
    val space18: Dp = 18.dp,
    val space20: Dp = 20.dp,
    val space22: Dp = 22.dp,
    val space24: Dp = 24.dp,
    val space26: Dp = 26.dp,
    val space28: Dp = 28.dp,
    val space32: Dp = 32.dp,
    val screenHorizontal: Dp = 16.dp,
    val headerHorizontalRoot: Dp = 20.dp,
    val headerHorizontalSecondary: Dp = 16.dp,
    val cardGap: Dp = 12.dp,
    val sectionGap: Dp = 22.dp,
)

val LocalRepVaultSpacing = staticCompositionLocalOf { RepVaultSpacing() }
