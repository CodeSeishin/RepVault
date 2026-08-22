package com.shadowhokageforge.hevyclone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * App theme. Only dark theme is specified by the prototype - isSystemInDarkTheme() is never
 * consulted (design-system.md §16). MaterialTheme is wrapped only so that Material infrastructure
 * (ripples, semantics) stays in-palette; screens must read colors/typography/shapes/spacing
 * from HevyTheme, not from MaterialTheme.
 */
private val materialDarkScheme = darkColorScheme(
    primary = HevyDarkColors.accent,
    onPrimary = HevyDarkColors.appSurface,
    secondary = HevyDarkColors.accentLight,
    onSecondary = HevyDarkColors.appSurface,
    background = HevyDarkColors.appSurface,
    onBackground = HevyDarkColors.textPrimary,
    surface = HevyDarkColors.cardSurface,
    onSurface = HevyDarkColors.textPrimary,
    surfaceVariant = HevyDarkColors.controlSurface,
    onSurfaceVariant = HevyDarkColors.textBody,
    error = HevyDarkColors.statusFailure,
    onError = HevyDarkColors.appSurface,
    outline = HevyDarkColors.borderDefault,
)

object HevyTheme {
    val colors: HevyColors
        @Composable get() = LocalHevyColors.current
    val typography: HevyTypography
        @Composable get() = LocalHevyTypography.current
    val shapes: HevyShapes
        @Composable get() = LocalHevyShapes.current
    val spacing: HevySpacing
        @Composable get() = LocalHevySpacing.current
}

@Composable
fun HevyAppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalHevyColors provides HevyDarkColors,
        LocalHevyTypography provides HevyAppTypography,
        LocalHevyShapes provides HevyShapes(),
        LocalHevySpacing provides HevySpacing(),
    ) {
        MaterialTheme(
            colorScheme = materialDarkScheme,
            content = content,
        )
    }
}
