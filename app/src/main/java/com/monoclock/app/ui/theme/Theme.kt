package com.monoclock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MonoColors {
    val PureBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF0B0B0B)
    val SurfaceElevated = Color(0xFF141414)
    val SurfacePressed = Color(0xFF1E1E1E)
    val Hairline = Color(0xFF222222)
    val SubtleBorder = Color(0xFF2B2B2B)
    val PureWhite = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFE5E5E5)
    val TextSecondary = Color(0xFF8C8C8C)
    val TextMuted = Color(0xFF555555)
}

private val MonoDarkColorScheme = darkColorScheme(
    primary = MonoColors.PureWhite,
    onPrimary = MonoColors.PureBlack,
    secondary = MonoColors.OffWhite,
    onSecondary = MonoColors.PureBlack,
    background = MonoColors.PureBlack,
    onBackground = MonoColors.PureWhite,
    surface = MonoColors.SurfaceDark,
    onSurface = MonoColors.PureWhite,
    surfaceVariant = MonoColors.SurfaceElevated,
    onSurfaceVariant = MonoColors.TextSecondary,
    outline = MonoColors.Hairline,
    outlineVariant = MonoColors.SubtleBorder
)

@Composable
fun MonoClockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonoDarkColorScheme,
        typography = MonoTypography,
        content = content
    )
}
