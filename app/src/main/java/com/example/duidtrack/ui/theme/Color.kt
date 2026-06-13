package com.example.duidtrack.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)
val Gray900 = Color(0xFF111111)
val Gray800 = Color(0xFF1A1A1A)
val Gray500 = Color(0xFF888888)
val Gray300 = Color(0xFFCCCCCC)

val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = Gray300,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Gray900,
    onSurface = White,
    surfaceVariant = Gray800,
    onSurfaceVariant = White,
    outline = Gray500
)

val LightColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    secondary = Gray500,
    onSecondary = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = Gray300,
    onSurfaceVariant = Black,
    outline = Gray500
)
