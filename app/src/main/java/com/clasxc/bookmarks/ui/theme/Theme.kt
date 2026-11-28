package com.clasxc.bookmarks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Sage600,
    onPrimary = Color.White,
    primaryContainer = Sage100,
    onPrimaryContainer = Sage700,
    secondary = Ink500,
    onSecondary = Color.White,
    background = Paper50,
    onBackground = Ink900,
    surface = Color.White,
    onSurface = Ink900,
    surfaceVariant = Paper200,
    onSurfaceVariant = Ink700,
    outline = Paper300,
    error = Rose600,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB8A9),
    onPrimary = Ink900,
    primaryContainer = Sage700,
    onPrimaryContainer = Sage100,
    secondary = Paper300,
    onSecondary = Ink900,
    background = Color(0xFF1C1917),
    onBackground = Paper50,
    surface = Color(0xFF292524),
    onSurface = Paper50,
    surfaceVariant = Color(0xFF3A3532),
    onSurfaceVariant = Paper300,
    outline = Color(0xFF57534E),
    error = Rose300,
    onError = Ink900
)

@Composable
fun BookmarksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}