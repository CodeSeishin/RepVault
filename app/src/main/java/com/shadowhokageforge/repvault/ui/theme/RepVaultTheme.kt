package com.shadowhokageforge.repvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * App theme. Only dark theme is specified by the prototype - isSystemInDarkTheme() is never
 * consulted (design-system.md §16). MaterialTheme is wrapped only so that Material infrastructure
 * (ripples, semantics) stays in-palette; screens must read colors/typography/shapes/spacing
 * from RepVaultTheme, not from MaterialTheme.
 */
private val materialDarkScheme = darkColorScheme(
    primary = RepVaultDarkColors.accent,
    onPrimary = RepVaultDarkColors.appSurface,
    secondary = RepVaultDarkColors.accentLight,
    onSecondary = RepVaultDarkColors.appSurface,
    background = RepVaultDarkColors.appSurface,
    onBackground = RepVaultDarkColors.textPrimary,
    surface = RepVaultDarkColors.cardSurface,
    onSurface = RepVaultDarkColors.textPrimary,
    surfaceVariant = RepVaultDarkColors.controlSurface,
    onSurfaceVariant = RepVaultDarkColors.textBody,
    error = RepVaultDarkColors.statusFailure,
    onError = RepVaultDarkColors.appSurface,
    outline = RepVaultDarkColors.borderDefault,
)

object RepVaultTheme {
    val colors: RepVaultColors
        @Composable get() = LocalRepVaultColors.current
    val typography: RepVaultTypography
        @Composable get() = LocalRepVaultTypography.current
    val shapes: RepVaultShapes
        @Composable get() = LocalRepVaultShapes.current
    val spacing: RepVaultSpacing
        @Composable get() = LocalRepVaultSpacing.current
}

@Composable
fun RepVaultAppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalRepVaultColors provides RepVaultDarkColors,
        LocalRepVaultTypography provides RepVaultAppTypography,
        LocalRepVaultShapes provides RepVaultShapes(),
        LocalRepVaultSpacing provides RepVaultSpacing(),
    ) {
        MaterialTheme(
            colorScheme = materialDarkScheme,
            content = content,
        )
    }
}
