package com.undip.dalangku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DalangkuExtendedColors(
    val navyPrimary: Color = NavyPrimary,
    val navySurface: Color = NavySurface,
    val ivoryBg: Color = IvoryBg,
    val cardWhite: Color = CardWhite,
    val borderLine: Color = BorderLine,
    val ochreAccent: Color = OchreAccent,
    val tealAccent: Color = TealAccent,
    val goldHighlight: Color = GoldHighlight,
    val inkText: Color = InkText,
    val mutedText: Color = MutedText,
    val infoSurface: Color = InfoSurface,
    val infoText: Color = InfoText,
    val pillSurface: Color = PillSurface,
    val dangerRed: Color = DangerRed,
    val dangerRecordRed: Color = DangerRecordRed
)

val LocalDalangkuColors = staticCompositionLocalOf { DalangkuExtendedColors() }

private val DalangkuLightColorScheme = lightColorScheme(
    primary = OchreAccent,
    onPrimary = Color.White,
    primaryContainer = PillSurface,
    onPrimaryContainer = OchreAccent,
    secondary = TealAccent,
    onSecondary = Color.White,
    secondaryContainer = InfoSurface,
    onSecondaryContainer = InfoText,
    tertiary = GoldHighlight,
    onTertiary = NavyPrimary,
    background = IvoryBg,
    onBackground = InkText,
    surface = CardWhite,
    onSurface = InkText,
    surfaceVariant = PillSurface,
    onSurfaceVariant = MutedText,
    outline = BorderLine,
    error = DangerRed,
    onError = Color.White
)

object DalangkuTheme {
    val colors: DalangkuExtendedColors
        @Composable
        get() = LocalDalangkuColors.current
}

/**
 * High-contrast accessible Wayang theme supporting dynamic text scaling ([largeText] = 1.25x).
 * Dynamic system colors are intentionally disabled to preserve strict low-vision contrast ratios.
 */
@Composable
fun DALANGKUTheme(
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val textScale = if (largeText) 1.25f else 1.0f
    val typography = dalangkuTypography(textScale = textScale)

    CompositionLocalProvider(LocalDalangkuColors provides DalangkuExtendedColors()) {
        MaterialTheme(
            colorScheme = DalangkuLightColorScheme,
            typography = typography,
            content = content
        )
    }
}
