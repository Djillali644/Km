package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = KhiterGold,
    onPrimary = Color(0xFF1E1705),
    primaryContainer = KhiterGoldDark,
    onPrimaryContainer = Color(0xFFFFEDB8),
    secondary = KhiterGoldLight,
    onSecondary = Color(0xFF1F1806),
    secondaryContainer = KhiterDarkSurfaceElevated,
    onSecondaryContainer = KhiterTextPrimary,
    tertiary = KhiterEmerald,
    onTertiary = Color.White,
    background = KhiterDarkBackground,
    onBackground = KhiterTextPrimary,
    surface = KhiterDarkSurface,
    onSurface = KhiterTextPrimary,
    surfaceVariant = KhiterDarkCard,
    onSurfaceVariant = KhiterTextSecondary,
    outline = KhiterDarkBorder,
    outlineVariant = Color(0xFF1E283D)
)

private val LightColorScheme = lightColorScheme(
    primary = KhiterGoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF0C9),
    onPrimaryContainer = Color(0xFF2C1E03),
    secondary = Color(0xFF1E2638),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9EDF5),
    onSecondaryContainer = Color(0xFF101724),
    tertiary = KhiterEmerald,
    onTertiary = Color.White,
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF121620),
    surface = Color.White,
    onSurface = Color(0xFF121620),
    surfaceVariant = Color(0xFFEFF2F7),
    onSurfaceVariant = Color(0xFF4A5568),
    outline = Color(0xFFD4DAE6),
    outlineVariant = Color(0xFFE2E8F0)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to Khiter Store's signature dark luxury look
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

