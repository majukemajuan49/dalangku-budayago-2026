package com.undip.dalangku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.undip.dalangku.R

val AtkinsonHyperlegible = FontFamily(
    Font(resId = R.font.atkinson_hyperlegible_regular, weight = FontWeight.Normal),
    Font(resId = R.font.atkinson_hyperlegible_bold, weight = FontWeight.Bold)
)

/**
 * Builds the DALANGKU Material 3 typography scaled by [textScale] (1.0f normal, 1.25f large text).
 * Minimum sizes follow docs/DESIGN.md: body/notes >= 14sp, pills/badges >= 12sp Bold.
 */
fun dalangkuTypography(textScale: Float = 1.0f): Typography = Typography(
    // Display / Hero Title: 28sp Bold
    displaySmall = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (28f * textScale).sp,
        lineHeight = (36f * textScale).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (24f * textScale).sp,
        lineHeight = (32f * textScale).sp
    ),
    // Screen Title (TopBar): 20sp Bold
    titleLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (20f * textScale).sp,
        lineHeight = (28f * textScale).sp
    ),
    // Card Title / CTA Button: 18sp Bold
    titleMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (18f * textScale).sp,
        lineHeight = (25f * textScale).sp
    ),
    titleSmall = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (16f * textScale).sp,
        lineHeight = (22f * textScale).sp
    ),
    // Body / Narasi Cerita: 18sp Regular (lineHeight 27sp)
    bodyLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = (18f * textScale).sp,
        lineHeight = (27f * textScale).sp
    ),
    // Subtitle / Note: 14sp Regular
    bodyMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = (14f * textScale).sp,
        lineHeight = (21f * textScale).sp
    ),
    bodySmall = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Normal,
        fontSize = (14f * textScale).sp,
        lineHeight = (20f * textScale).sp
    ),
    // CTA / Button Label
    labelLarge = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (16f * textScale).sp,
        lineHeight = (22f * textScale).sp
    ),
    // Badge / Pill: minimal 12sp Bold
    labelMedium = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (13f * textScale).sp,
        lineHeight = (18f * textScale).sp
    ),
    labelSmall = TextStyle(
        fontFamily = AtkinsonHyperlegible,
        fontWeight = FontWeight.Bold,
        fontSize = (12f * textScale).sp,
        lineHeight = (16f * textScale).sp
    )
)
