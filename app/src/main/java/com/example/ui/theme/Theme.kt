package com.example.ui.theme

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

// Premium Cosmic Theme Palette
val CosmicBackground = Color(0xFF0F111A)
val CosmicSurface = Color(0xFF1C1F30)
val CosmicSurfaceVariant = Color(0xFF262A42)
val CosmicPrimary = Color(0xFF7C4DFF) // Radiant Ultraviolet
val CosmicSecondary = Color(0xFF00E5FF) // Cyber Cyan
val CosmicTertiary = Color(0xFFFF4081) // Neon Coral Red
val CosmicTextPrimary = Color(0xFFFFFFFF)
val CosmicTextSecondary = Color(0xFFA5B4FC) // Muted lavender blue

private val DarkColorScheme = darkColorScheme(
    primary = CosmicPrimary,
    onPrimary = Color.White,
    secondary = CosmicSecondary,
    onSecondary = Color(0xFF001214),
    tertiary = CosmicTertiary,
    background = CosmicBackground,
    onBackground = CosmicTextPrimary,
    surface = CosmicSurface,
    onSurface = CosmicTextPrimary,
    surfaceVariant = CosmicSurfaceVariant,
    onSurfaceVariant = CosmicTextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = CosmicPrimary,
    secondary = CosmicSecondary,
    tertiary = CosmicTertiary,
    background = Color(0xFFFAFAFE),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF0F111A),
    onSurface = Color(0xFF0F111A)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for SkillSphere Cosmic AI experience
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce branding
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
