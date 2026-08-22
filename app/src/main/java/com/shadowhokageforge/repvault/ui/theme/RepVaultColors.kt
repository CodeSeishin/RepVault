package com.shadowhokageforge.repvault.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Color tokens extracted from the bundled HTML prototype (.claude/design/design.html).
 * Values here are verbatim from the prototype's CSS, corrected against design-system.md
 * where that document disagreed with the actual bundle (see .claude/plans/01_hevy_app_clone_plan.md §13).
 */
@Immutable
data class RepVaultColors(
    // surfaces
    val background: Color,
    val appSurface: Color,
    val navigationSurface: Color,
    val inputSurface: Color,
    val cardSurface: Color,
    val controlSurface: Color,
    val elevatedSurface: Color,
    val segmentSelected: Color,
    // text
    val textPrimary: Color,
    val textBody: Color,
    val textSoft: Color,
    val textValue: Color,
    val textNeutral: Color,
    val textTertiary: Color,
    val textMuted: Color,
    val textDim: Color,
    val textVeryDim: Color,
    // accent
    val accent: Color,
    val accentLight: Color,
    val accentDark: Color,
    val accentDeep: Color,
    // status
    val statusWarmup: Color,
    val statusFailure: Color,
    val statusDrop: Color,
    val statusPositive: Color,
    // overlays / translucents
    val borderFaint: Color,
    val borderSubtle: Color,
    val borderCard: Color,
    val borderDefault: Color,
    val borderControl: Color,
    val borderStrong: Color,
    val ringUnselected: Color,
    val accentTint: Color,
    val accentTintStrong: Color,
    val accentBorderSoft: Color,
    val accentRing: Color,
    val accentGlow: Color,
    val chartBarIdle: Color,
    val headerScrim: Color,
    val menuShadow: Color,
    val destructiveBorder: Color,
    val photoStripeA: Color,
    val photoStripeB: Color,
    // set-status tints (background behind the tag letter)
    val statusWarmupTint: Color,
    val statusFailureTint: Color,
    val statusDropTint: Color,
)

val RepVaultDarkColors = RepVaultColors(
    background = Color(0xFF07080A),
    appSurface = Color(0xFF0B0D10),
    navigationSurface = Color(0xFF0E1115),
    inputSurface = Color(0xFF101317),
    cardSurface = Color(0xFF15181D),
    controlSurface = Color(0xFF1E2329),
    elevatedSurface = Color(0xFF22272F),
    segmentSelected = Color(0xFF2A3038),

    textPrimary = Color(0xFFEEF1F5),
    textBody = Color(0xFFAEB4BF),
    textSoft = Color(0xFFCFD4DC),
    textValue = Color(0xFFDFE3E9),
    textNeutral = Color(0xFF98A0AB),
    textTertiary = Color(0xFF8B929D),
    textMuted = Color(0xFF767D88),
    textDim = Color(0xFF6B7280),
    textVeryDim = Color(0xFF5C636D),

    accent = Color(0xFFFF6A3D),
    accentLight = Color(0xFFFF8A63),
    accentDark = Color(0xFFB93A13),
    accentDeep = Color(0xFFC23F18),

    statusWarmup = Color(0xFFFFC857),
    statusFailure = Color(0xFFFF5F56),
    statusDrop = Color(0xFF5AA9FF),
    statusPositive = Color(0xFF7AD1A5),

    borderFaint = Color.White.copy(alpha = 0.05f),
    borderSubtle = Color.White.copy(alpha = 0.06f),
    borderCard = Color.White.copy(alpha = 0.07f),
    borderDefault = Color.White.copy(alpha = 0.08f),
    borderControl = Color.White.copy(alpha = 0.09f),
    borderStrong = Color.White.copy(alpha = 0.12f),
    ringUnselected = Color.White.copy(alpha = 0.20f),

    accentTint = Color(0xFFFF6A3D).copy(alpha = 0.10f),
    accentTintStrong = Color(0xFFFF6A3D).copy(alpha = 0.14f),
    accentBorderSoft = Color(0xFFFF6A3D).copy(alpha = 0.35f),
    accentRing = Color(0xFFFF6A3D).copy(alpha = 0.50f),
    accentGlow = Color(0xFFFF6A3D).copy(alpha = 0.80f),
    chartBarIdle = Color(0xFFFF6A3D).copy(alpha = 0.32f),

    headerScrim = Color(0xFF0B0D10).copy(alpha = 0.93f),
    menuShadow = Color.Black.copy(alpha = 0.60f),
    destructiveBorder = Color(0xFFFF5F56).copy(alpha = 0.30f),

    photoStripeA = Color(0xFF1C2027),
    photoStripeB = Color(0xFF171A20),

    statusWarmupTint = Color(0xFFFFC857).copy(alpha = 0.14f),
    statusFailureTint = Color(0xFFFF5F56).copy(alpha = 0.14f),
    statusDropTint = Color(0xFF5AA9FF).copy(alpha = 0.14f),
)

val LocalRepVaultColors = staticCompositionLocalOf { RepVaultDarkColors }
