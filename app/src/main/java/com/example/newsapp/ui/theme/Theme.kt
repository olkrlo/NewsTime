package com.example.newsapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Blue600,
    onPrimary = Slate50,
    primaryContainer = Blue50,
    onPrimaryContainer = Blue700,
    secondary = Blue400,
    onSecondary = Slate900,
    background = Slate50,
    onBackground = Slate900,
    surface = Slate100,
    onSurface = Slate800,
    surfaceVariant = Slate200,
    onSurfaceVariant = Slate500,
    outline = Slate300,
    outlineVariant = Slate200
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue400,
    onPrimary = Slate950,
    primaryContainer = Blue700,
    onPrimaryContainer = Blue50,
    secondary = Blue600,
    onSecondary = Slate50,
    background = DarkBackground,
    onBackground = Slate100,
    surface = DarkSurface,
    onSurface = Slate200,
    surfaceVariant = DarkCard,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800
)

@Composable
fun NewsAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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