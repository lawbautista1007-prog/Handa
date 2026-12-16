package com.teamname.handa.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = HandaBlue,
    onPrimary = Color.White,
    primaryContainer = HandaBlueLight,
    secondary = HandaOrange,
    onSecondary = Color.White,
    secondaryContainer = HandaOrangeLight,
    error = HandaRed,
    background = HandaSurfaceLight,
    surface = HandaSurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = HandaBlueDark,
    onPrimary = Color(0xFF00296B),
    secondary = HandaOrange,
    onSecondary = Color.White,
    error = Color(0xFFFFB4AB),
    background = HandaSurfaceDark,
    surface = HandaSurfaceDark
)

@Composable
fun HandaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HandaTypography,
        shapes = HandaShapes,
        content = content
    )
}
