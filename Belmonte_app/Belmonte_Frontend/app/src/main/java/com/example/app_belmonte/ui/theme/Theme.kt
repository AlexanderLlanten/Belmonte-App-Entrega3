package com.example.app_belmonte.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = BelmonteGreen,
    onPrimary = Color.White,

    secondary = BelmonteBlue,
    onSecondary = Color.White,

    tertiary = BelmonteDarkGreen,

    background = BelmonteBackground,
    onBackground = BelmonteText,

    surface = BelmonteSurface,
    onSurface = BelmonteText,

    error = BelmonteError,
    outline = BelmonteBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = BelmonteLightGreen,
    onPrimary = BelmonteDarkBackground,

    secondary = BelmonteBlue,
    tertiary = BelmonteLightGreen,

    background = BelmonteDarkBackground,
    onBackground = Color.White,

    surface = BelmonteDarkSurface,
    onSurface = Color.White,

    error = BelmonteError
)

@Composable
fun App_BelmonteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}