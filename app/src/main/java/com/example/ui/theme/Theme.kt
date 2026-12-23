package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LuminaDarkColorScheme = darkColorScheme(
    primary = LuminaPrimary,
    onPrimary = Color.White,
    primaryContainer = LuminaPrimary.copy(alpha = 0.2f),
    onPrimaryContainer = LuminaPrimaryLight,
    secondary = LuminaCyan,
    onSecondary = Color.Black,
    secondaryContainer = LuminaCyan.copy(alpha = 0.2f),
    onSecondaryContainer = LuminaCyan,
    tertiary = LuminaCoral,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark luxury aesthetic for high quality media gallery
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LuminaDarkColorScheme,
        typography = Typography,
        content = content
    )
}
