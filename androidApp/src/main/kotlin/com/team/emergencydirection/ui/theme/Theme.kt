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

// Stitch Design System Colors
val StitchNavyHeading = Color(0xFFDCE4F7)
val StitchNavyDarkBg = Color(0xFF0F131F)
val StitchEmergencyRed = Color(0xFFE53935)
val StitchSafetyEmerald = Color(0xFF82D7B7)
val StitchWarningAmber = Color(0xFFFBBF24)

// Backwards-compatible Wayfinding Color Aliases
val WayfindingNavy = Color(0xFF0F131F)
val WayfindingEmergencyRed = Color(0xFFE53935)
val WayfindingAmber = Color(0xFFFBBF24)
val WayfindingSafeGreen = Color(0xFF82D7B7)

// Stitch Dark Color Scheme (Material 3)
private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AA8FF),
    onPrimary = Color(0xFF00184A),
    primaryContainer = Color(0xFF2757C3),
    onPrimaryContainer = Color(0xFFFFFFFF),

    secondary = Color(0xFF82D7B7),
    onSecondary = Color(0xFF002117),
    secondaryContainer = Color(0xFF006C52),
    onSecondaryContainer = Color(0xFFFFFFFF),

    tertiary = Color(0xFFFF8A79),
    onTertiary = Color(0xFF410000),
    tertiaryContainer = Color(0xFFB91E14),
    onTertiaryContainer = Color(0xFFFFFFFF),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690004),
    errorContainer = Color(0xFF930009),
    onErrorContainer = Color(0xFFFFDAD5),

    background = Color(0xFF0F131F),
    onBackground = Color(0xFFDFE1F3),
    surface = Color(0xFF0F131F),
    onSurface = Color(0xFFDFE1F3),

    surfaceContainerLowest = Color(0xFF0A0E19),
    surfaceContainerLow = Color(0xFF181B27),
    surfaceContainer = Color(0xFF1C1F2B),
    surfaceContainerHigh = Color(0xFF262A36),
    surfaceContainerHighest = Color(0xFF313441),

    surfaceVariant = Color(0xFF1C1F2B),
    onSurfaceVariant = Color(0xFFC3C6D5),
    outline = Color(0xFF8D909F),
    outlineVariant = Color(0xFF434653)
)

// Stitch Light Color Scheme (Material 3)
private val ExpressiveLightColorScheme = lightColorScheme(
    primary = Color(0xFF1B49B2),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBE1FF),
    onPrimaryContainer = Color(0xFF00184A),

    secondary = Color(0xFF006C52),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF9DF4D2),
    onSecondaryContainer = Color(0xFF002117),

    tertiary = Color(0xFFB91E14),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD5),
    onTertiaryContainer = Color(0xFF410000),

    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF181B27),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF181B27),

    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECEEF8),
    surfaceContainer = Color(0xFFE6E8F2),
    surfaceContainerHigh = Color(0xFFE0E2EC),
    surfaceContainerHighest = Color(0xFFDADCE6),

    surfaceVariant = Color(0xFFE2E4F0),
    onSurfaceVariant = Color(0xFF434653),
    outline = Color(0xFF747683),
    outlineVariant = Color(0xFFC3C6D5)
)

// Expressive Shapes Token Definition (Stitch system radii)
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
