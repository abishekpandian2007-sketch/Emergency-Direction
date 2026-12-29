package com.team.emergencydirection.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class AppThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

// Wayfinding Safety Palette Colors
val WayfindingNavy = Color(0xFF0D1326)
val WayfindingEmergencyRed = Color(0xFFE53935)
val WayfindingAmber = Color(0xFFFFB300)
val WayfindingSafeGreen = Color(0xFF0E7A52)
val WayfindingWarmOffWhite = Color(0xFFF7F5F0)
val WayfindingMidnightDark = Color(0xFF0E1118)

// High Contrast Wayfinding Dark Color Scheme
private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = WayfindingNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF131D3B),
    onPrimaryContainer = WayfindingWarmOffWhite,

    secondary = WayfindingSafeGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF07472F),
    onSecondaryContainer = Color(0xFFA7F3D0),

    tertiary = WayfindingAmber,
    onTertiary = WayfindingNavy,
    tertiaryContainer = Color(0xFF5C3C00),
    onTertiaryContainer = WayfindingAmber,

    error = WayfindingEmergencyRed,
    onError = Color.White,
    errorContainer = Color(0xFF5C130D),
    onErrorContainer = Color(0xFFFCA5A5),

    background = WayfindingMidnightDark,
    onBackground = WayfindingWarmOffWhite,
    surface = Color(0xFF141924),
    onSurface = WayfindingWarmOffWhite,
    surfaceVariant = Color(0xFF1E283C),
    onSurfaceVariant = Color(0xFFCBD5E1)
)

// High Contrast Wayfinding Light Color Scheme
private val ExpressiveLightColorScheme = lightColorScheme(
    primary = WayfindingNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E9F5),
    onPrimaryContainer = WayfindingNavy,

    secondary = WayfindingSafeGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = WayfindingSafeGreen,

    tertiary = WayfindingAmber,
    onTertiary = WayfindingNavy,
    tertiaryContainer = Color(0xFFFFF3D6),
    onTertiaryContainer = WayfindingNavy,

    error = WayfindingEmergencyRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),

    background = Color.White,
    onBackground = WayfindingNavy,
    surface = Color.White,
    onSurface = WayfindingNavy,
    surfaceVariant = Color(0xFFEBE8E1),
    onSurfaceVariant = Color(0xFF475569)
)

// Expressive Shapes Token Definition
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Material 3 Expressive Theme wrapper supporting AppThemeMode (LIGHT, DARK, SYSTEM).
 * Leverages Android 12-16 Material You Dynamic Color when following System Theme.
 */
@Composable
fun MaterialExpressiveTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> useDarkTheme
    }

    val colorScheme = when {
        themeMode == AppThemeMode.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> ExpressiveDarkColorScheme
        else -> ExpressiveLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = ExpressiveShapes,
        content = content
    )
}
