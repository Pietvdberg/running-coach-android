package io.github.pietvdberg.runningcoach

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF121212)
private val Paper = Color(0xFFF7F7F7)
private val LightPalette = lightColorScheme(
    primary = Color(0xFF094ECB), onPrimary = Paper, primaryContainer = Color(0xFF8ABDD8), onPrimaryContainer = Ink,
    secondary = Color(0xFF094ECB), onSecondary = Paper, secondaryContainer = Color(0xFFD8E9F3), onSecondaryContainer = Ink,
    tertiary = Color(0xFF54435F), onTertiary = Paper, tertiaryContainer = Color(0xFFE9E0EF), onTertiaryContainer = Ink,
    background = Color(0xFFEDF4F8), onBackground = Ink, surface = Color(0xFFF5F9FC), onSurface = Ink,
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF0F6FA),
    surfaceContainer = Color(0xFFE8F1F7), surfaceContainerHigh = Color(0xFFE0ECF4), surfaceContainerHighest = Color(0xFFD8E7F1),
    surfaceVariant = Color(0xFFDCE9F1), onSurfaceVariant = Color(0xFF293541), outline = Color(0xFF536574),
    error = Color(0xFFA02420), onError = Paper, errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002)
)
private val DarkPalette = darkColorScheme(
    primary = Color(0xFFFFB68C), onPrimary = Color(0xFF3B1300), primaryContainer = Color(0xFFB64A0D), onPrimaryContainer = Paper,
    secondary = Color(0xFFFFB68C), onSecondary = Color(0xFF3B1300), secondaryContainer = Color(0xFF59331E), onSecondaryContainer = Paper,
    tertiary = Color(0xFFCFC0D8), onTertiary = Color(0xFF21152A), tertiaryContainer = Color(0xFF4A3C55), onTertiaryContainer = Paper,
    background = Color(0xFF1D1C22), onBackground = Paper, surface = Color(0xFF2C2A31), onSurface = Paper,
    surfaceContainerLowest = Color(0xFF19181D), surfaceContainerLow = Color(0xFF25232A),
    surfaceContainer = Color(0xFF2C2A31), surfaceContainerHigh = Color(0xFF36333B), surfaceContainerHighest = Color(0xFF403C45),
    surfaceVariant = Color(0xFF3D3942), onSurfaceVariant = Color(0xFFE5DFE8), outline = Color(0xFFB6ADB9),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005), errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun CoachTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }
    MaterialTheme(colorScheme = if (dark) DarkPalette else LightPalette, content = content)
}
