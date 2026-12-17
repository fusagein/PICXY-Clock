package com.monoclock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MonoColors {
    val PureBlack = Color(0xFF080808)
    val SurfaceDark = Color(0xFF151515)
    val SurfaceElevated = Color(0xFF1B1B1B)
    val SurfacePressed = Color(0xFF202020)
    val Hairline = Color(0xFF202020)
    val SubtleBorder = Color(0xFF202020)
    val PureWhite = Color(0xFFF4F4F0)
    val OffWhite = Color(0xFFEDEDE8)
    val SoftWhite = Color(0xFFE3E3DC)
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
