// SPDX-License-Identifier: GPL-2.0-or-later
package org.obsandroid.kmp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ObsColors {
    // Noir Obsidiana & Champagne Gold Palette (obsAndroidbykuromi04)
    val BgCanvas = Color(0xFF0D0C0E)
    val Surface = Color(0xFF161418)
    val SurfaceElevated = Color(0xFF211E24)
    val SurfaceBorder = Color(0xFF3A333C)
    val Accent = Color(0xFFD4AF37)
    val AccentDim = Color(0xFFB38F2D)
    val LiveRed = Color(0xFFD93848)
    val RecAmber = Color(0xFFE6A13B)
    val OkGreen = Color(0xFFC8A96A)
    val TextPrimary = Color(0xFFF5F0EB)
    val TextSecondary = Color(0xFFA89F96)
    val Purple = Color(0xFF9E3B53)
}

private val ObsDarkScheme = darkColorScheme(
    primary = ObsColors.Accent,
    onPrimary = Color(0xFF120F08),
    secondary = ObsColors.Purple,
    onSecondary = Color.White,
    background = ObsColors.BgCanvas,
    onBackground = ObsColors.TextPrimary,
    surface = ObsColors.Surface,
    onSurface = ObsColors.TextPrimary,
    surfaceVariant = ObsColors.SurfaceElevated,
    onSurfaceVariant = ObsColors.TextSecondary,
    outline = ObsColors.SurfaceBorder,
    error = ObsColors.LiveRed,
    onError = Color.White,
)

@Composable
fun ObsStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ObsDarkScheme,
        content = content,
    )
}
