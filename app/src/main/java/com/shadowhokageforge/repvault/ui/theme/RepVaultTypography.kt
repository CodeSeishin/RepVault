package com.shadowhokageforge.repvault.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Named typography roles from the prototype (not Material roles) - see
 * .claude/plans/01_hevy_app_clone_plan.md §6. Mono is capped at SemiBold(600);
 * IBM Plex Mono has no bold face in the bundle.
 */
@Immutable
data class RepVaultTypography(
    val pageTitle: TextStyle,
    val detailTitle: TextStyle,
    val profileName: TextStyle,
    val cardTitle: TextStyle,
    val routineTitle: TextStyle,
    val nameInput: TextStyle,
    val exerciseTitle: TextStyle,
    val pickerName: TextStyle,
    val body: TextStyle,
    val bodyLoose: TextStyle,
    val bodyStrong: TextStyle,
    val buttonLarge: TextStyle,
    val buttonMed: TextStyle,
    val buttonSmall: TextStyle,
    val monoLabel: TextStyle,
    val monoSectionLabel: TextStyle,
    val monoTableHeader: TextStyle,
    val monoMeta: TextStyle,
    val monoValue: TextStyle,
    val monoMetricSm: TextStyle,
    val monoMetricMd: TextStyle,
    val monoMetricLg: TextStyle,
    val monoMetricXl: TextStyle,
    val monoTimer: TextStyle,
    val monoTab: TextStyle,
    val monoChartLabel: TextStyle,
)

val RepVaultAppTypography = RepVaultTypography(
    pageTitle = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.ExtraBold,
        fontSize = 27.sp, lineHeight = 32.sp, letterSpacing = (-0.02).em,
    ),
    detailTitle = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp, lineHeight = 30.sp, letterSpacing = (-0.02).em,
    ),
    profileName = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em,
    ),
    cardTitle = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 18.sp, lineHeight = 23.sp, letterSpacing = (-0.01).em,
    ),
    routineTitle = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 16.5.sp, lineHeight = 21.sp,
    ),
    nameInput = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 22.sp,
    ),
    exerciseTitle = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 19.sp,
    ),
    pickerName = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 18.sp,
    ),
    body = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp, lineHeight = 19.6.sp,
    ),
    bodyLoose = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp, lineHeight = 20.3.sp,
    ),
    bodyStrong = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp, lineHeight = 18.sp,
    ),
    buttonLarge = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp, lineHeight = 20.sp, letterSpacing = 0.01.em,
    ),
    buttonMed = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 14.sp, lineHeight = 18.sp,
    ),
    buttonSmall = TextStyle(
        fontFamily = BarlowFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp, lineHeight = 16.sp,
    ),
    monoLabel = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 9.5.sp, lineHeight = 12.sp, letterSpacing = 0.08.em,
    ),
    monoSectionLabel = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 0.12.em,
    ),
    monoTableHeader = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 9.sp, lineHeight = 12.sp, letterSpacing = 0.08.em,
    ),
    monoMeta = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp, lineHeight = 15.sp,
    ),
    monoValue = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp, lineHeight = 17.sp,
    ),
    monoMetricSm = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 19.sp,
    ),
    monoMetricMd = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 20.sp,
    ),
    monoMetricLg = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp, lineHeight = 23.sp,
    ),
    monoMetricXl = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp, lineHeight = 28.sp, letterSpacing = (-0.02).em,
    ),
    monoTimer = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 24.sp,
    ),
    monoTab = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp, lineHeight = 13.sp, letterSpacing = 0.06.em,
    ),
    monoChartLabel = TextStyle(
        fontFamily = IbmPlexMonoFontFamily, fontWeight = FontWeight.Medium,
        fontSize = 8.5.sp, lineHeight = 11.sp, letterSpacing = 0.02.em,
    ),
)

val LocalRepVaultTypography = staticCompositionLocalOf { RepVaultAppTypography }
