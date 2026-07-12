package com.tankapp.app.ui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * The design spec (design_handoff_tankapp/README.md) calls for Manrope
 * (weights 400/500/600/700/800) loaded via Google Fonts in the HTML prototype.
 *
 * This build environment has no network access to fetch the actual Manrope
 * font binaries, so this falls back to the system default font for now.
 *
 * TODO: drop the Manrope .ttf files (400/500/600/700/800) into
 * app/src/main/res/font/ and build a FontFamily from them here, e.g.:
 *
 *   val ManropeFamily = FontFamily(
 *       Font(R.font.manrope_regular, FontWeight.Normal),
 *       Font(R.font.manrope_medium, FontWeight.Medium),
 *       Font(R.font.manrope_semibold, FontWeight.SemiBold),
 *       Font(R.font.manrope_bold, FontWeight.Bold),
 *       Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
 *   )
 *
 * Every screen in ui/screens references this single constant, so swapping it
 * is the only change needed to bring in the real typeface.
 */
val ManropeFamily: FontFamily = FontFamily.Default
