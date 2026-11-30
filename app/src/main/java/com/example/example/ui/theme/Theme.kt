package com.example.example.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = DarkPurple,
    onPrimary = DarkTextWhite,

    secondary = DarkPurpleLight,
    onSecondary = DarkTextWhite,

    tertiary = DarkPurpleLight,
    onTertiary = DarkTextWhite,

    background = DarkBackground,
    onBackground = DarkTextWhite,

    surface = DarkSurface,
    onSurface = DarkTextWhite,

    surfaceVariant = DarkSurfaceLight,
    onSurfaceVariant = DarkTextGrey,

    primaryContainer = DarkSurfaceLight,
    onPrimaryContainer = DarkTextWhite,

    outline = DarkBorder,

    error = DarkError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightPurple,
    onPrimary = Color.White,

    secondary = LightPurpleSoft,
    onSecondary = Color.White,

    tertiary = LightPurpleSoft,
    onTertiary = Color.White,

    background = LightBackground,
    onBackground = LightTextDark,

    surface = LightSurface,
    onSurface = LightTextDark,

    surfaceVariant = LightSurfacePurple,
    onSurfaceVariant = LightTextGrey,

    primaryContainer = LightSurfacePurple,
    onPrimaryContainer = LightTextDark,

    outline = LightBorder,

    error = LightError,
    onError = Color.White
)

@Composable
fun ExampleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}