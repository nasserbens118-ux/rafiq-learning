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

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFF4511E),                // Vibrant Orange/Peach Accent
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDECE7),       // Soft peach/orange background
    onPrimaryContainer = Color(0xFF2D1006),     // Deep orange text
    secondary = Color(0xFF009688),              // Vibrant Teal
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2F1),     // Light teal background
    onSecondaryContainer = Color(0xFF004D40),   // Dark teal text
    tertiary = Color(0xFF9C27B0),               // Vibrant Purple
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E5F5),      // Soft purple background
    onTertiaryContainer = Color(0xFF4A148C),    // Dark purple text
    background = Color(0xFFFCF8F7),             // Warm cream off-white background
    onBackground = Color(0xFF0F172A),           // Dark slate text
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF64748B)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF7043),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3E1D13),
    onPrimaryContainer = Color(0xFFFFCCBC),
    secondary = Color(0xFF26A69A),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFFAB47BC),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF4A148C),
    onTertiaryContainer = Color(0xFFE1BEE7),
    background = Color(0xFF090B0F),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1E2024),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF141517),
    onSurfaceVariant = Color(0xFF94A3B8)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Standardize branding colors on both newer and older OS versions
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
