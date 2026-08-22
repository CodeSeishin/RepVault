package com.shadowhokageforge.hevyclone.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.shadowhokageforge.hevyclone.R

/**
 * Barlow and IBM Plex Mono, extracted verbatim from the prototype bundle's embedded
 * woff2 fonts (see .claude/plans/01_hevy_app_clone_plan.md §3). Both are SIL OFL 1.1.
 *
 * IBM Plex Mono only ships weights 400/500/600 in the bundle - there is no bold mono face.
 */
val BarlowFontFamily = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_bold, FontWeight.Bold),
    Font(R.font.barlow_extrabold, FontWeight.ExtraBold),
)

val IbmPlexMonoFontFamily = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_mono_semibold, FontWeight.SemiBold),
)
