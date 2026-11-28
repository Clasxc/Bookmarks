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
    surfaceVariant = Paper100,
    onSurfaceVariant = Ink700,
    outline = Paper300,
    error = Rose600,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = CoralDark,
    onPrimary = DarkBackground,
    primaryContainer = Color(0xFF3A2A24),
    onPrimaryContainer = Color(0xFFF6E3DA),
    secondary = DarkMuted,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkCard,
    onSurface = DarkText,
    surfaceVariant = DarkBorder,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    error = Rose300,
    onError = DarkBackground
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