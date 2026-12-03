package com.pussiber.suratgenerator.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class StudioExtendedColors(
    val deskBg: Color,
    val deskDot: Color,
    val railBg: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val borderStrong: Color,
    val brass: Color,
    val brassSoft: Color,
    val brassBorder: Color,
    val success: Color,
    val successSoft: Color,
    val successBorder: Color,
    val danger: Color,
    val dangerSoft: Color,
    val dangerBorder: Color,
    val accentSoft: Color,
    val accentBorder: Color,
    val accentInk: Color
)

private val LightStudioExtended = StudioExtendedColors(
    deskBg = StudioDeskBg,
    deskDot = StudioDeskDot,
    railBg = StudioRailBg,
    surfaceSubtle = StudioSurfaceSubtle,
    border = StudioBorder,
    borderStrong = StudioBorderStrong,
    brass = StudioBrass,
    brassSoft = StudioBrassSoft,
    brassBorder = StudioBrassBorder,
    success = StudioSuccess,
    successSoft = StudioSuccessSoft,
    successBorder = StudioSuccessBorder,
    danger = StudioDanger,
    dangerSoft = StudioDangerSoft,
    dangerBorder = StudioDangerBorder,
    accentSoft = StudioAccentSoft,
    accentBorder = StudioAccentBorder,
    accentInk = StudioAccentInk
)

private val DarkStudioExtended = StudioExtendedColors(
    deskBg = DarkDeskBg,
    deskDot = DarkDeskDot,
    railBg = DarkRailBg,
    surfaceSubtle = DarkSurfaceSubtle,
    border = DarkBorder,
    borderStrong = DarkBorderStrong,
    brass = DarkBrass,
    brassSoft = DarkBrassSoft,
    brassBorder = DarkBrass.copy(alpha = 0.45f),
    success = Color(0xFF4ADE80),
    successSoft = Color(0xFF152D1F),
    successBorder = Color(0xFF28593C),
    danger = DarkDanger,
    dangerSoft = DarkDangerSoft,
    dangerBorder = DarkDanger.copy(alpha = 0.45f),
    accentSoft = DarkAccentSoft,
    accentBorder = DarkAccent.copy(alpha = 0.45f),
    accentInk = DarkAccentInk
)

val LocalStudioColors = staticCompositionLocalOf { LightStudioExtended }

private val LightColorScheme = lightColorScheme(
    primary = StudioAccent,
    onPrimary = StudioInkOnAccent,
    primaryContainer = StudioAccentSoft,
    onPrimaryContainer = StudioAccentInk,
    secondary = StudioBrass,
    onSecondary = StudioInkOnAccent,
    secondaryContainer = StudioBrassSoft,
    onSecondaryContainer = StudioBrass,
    tertiary = StudioSuccess,
    onTertiary = StudioInkOnAccent,
    background = StudioDeskBg,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceSubtle,
    onSurfaceVariant = StudioInkMuted,
    outline = StudioBorder,
    outlineVariant = StudioBorderStrong,
    error = StudioDanger,
    onError = StudioInkOnAccent,
    errorContainer = StudioDangerSoft,
    onErrorContainer = StudioDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkDeskBg,
    primaryContainer = DarkAccentSoft,
    onPrimaryContainer = DarkAccentInk,
    secondary = DarkBrass,
    onSecondary = DarkDeskBg,
    secondaryContainer = DarkBrassSoft,
    onSecondaryContainer = DarkBrass,
    tertiary = Color(0xFF4ADE80),
    onTertiary = DarkDeskBg,
    background = DarkDeskBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderStrong,
    error = DarkDanger,
    onError = DarkDeskBg,
    errorContainer = DarkDangerSoft,
    onErrorContainer = DarkDanger
)

object StudioTheme {
    val colors: StudioExtendedColors
        @Composable get() = LocalStudioColors.current
}

@Composable
fun AppSuratGeneratorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkStudioExtended else LightStudioExtended

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = extended.railBg.toArgb()
            window.navigationBarColor = extended.railBg.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalStudioColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
