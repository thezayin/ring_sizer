package com.dynasty.ringsizer.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode

@Immutable
data class RingSizerExtendedColors(
    val card: Color,
    val gold: Color,
    val goldDeep: Color,
    val goldSoft: Color,
    val goldGlow: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val indigo: Color,
    val indigoSoft: Color,
    val coral: Color,
    val coralSoft: Color,
    val amber: Color,
    val amberSoft: Color
)

private val LightExtendedColors = RingSizerExtendedColors(
    card = LightCard,
    gold = AccentLight,
    goldDeep = GoldDeepLight,
    goldSoft = GoldSoftLight,
    goldGlow = GoldGlowLight,
    emerald = EmeraldLight,
    emeraldSoft = EmeraldSoftLight,
    indigo = IndigoLight,
    indigoSoft = IndigoSoftLight,
    coral = CoralLight,
    coralSoft = CoralSoftLight,
    amber = AmberLight,
    amberSoft = AmberSoftLight
)

private val DarkExtendedColors = RingSizerExtendedColors(
    card = DarkCard,
    gold = AccentDark,
    goldDeep = GoldDeepDark,
    goldSoft = GoldSoftDark,
    goldGlow = GoldGlowDark,
    emerald = EmeraldDark,
    emeraldSoft = EmeraldSoftDark,
    indigo = IndigoDark,
    indigoSoft = IndigoSoftDark,
    coral = CoralDark,
    coralSoft = CoralSoftDark,
    amber = AmberDark,
    amberSoft = AmberSoftDark
)

val LocalRingSizerColors = staticCompositionLocalOf { LightExtendedColors }

val MaterialTheme.ringSizerColors: RingSizerExtendedColors
    @Composable
    get() = LocalRingSizerColors.current

private val LightColorScheme = lightColorScheme(
    primary = LightInk,
    onPrimary = LightBackground,
    primaryContainer = LightSurface,
    onPrimaryContainer = LightInk,
    secondary = AccentLight,
    onSecondary = LightBackground,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightBackground,
    surfaceContainerHigh = LightBackground,
    surfaceContainerHighest = LightSurface,
    outline = LightLine,
    error = WarningLight,
    onError = LightBackground
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkInk,
    onPrimary = DarkBackground,
    primaryContainer = DarkSurface,
    onPrimaryContainer = DarkInk,
    secondary = AccentDark,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkMuted,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurface,
    surfaceContainerHighest = Color(0xFF232326),
    outline = DarkLine,
    error = WarningDark,
    onError = DarkBackground
)

@Composable
fun RingSizerTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalRingSizerColors provides extendedColors) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
            typography = RingSizerTypography,
            content = content
        )
    }
}