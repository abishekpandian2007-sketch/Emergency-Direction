package com.team.emergencydirection.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Wayfinding Safety Palette Colors
val WayfindingNavy = Color(0xFF10233F)
val WayfindingEmergencyRed = Color(0xFFD92D20)
val WayfindingAmber = Color(0xFFFFB020)
val WayfindingSafeGreen = Color(0xFF0E7A52)
val WayfindingWarmOffWhite = Color(0xFFF7F5F0)

// High Contrast Wayfinding Dark Color Scheme
private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = WayfindingNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A3359),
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

    background = Color(0xFF0A1628),          // Deep Navy Background
    onBackground = WayfindingWarmOffWhite,
    surface = Color(0xFF132847),             // Dark Navy Surface
    onSurface = WayfindingWarmOffWhite,
    surfaceVariant = Color(0xFF1E3A66),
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

    background = WayfindingWarmOffWhite,     // Warm Off-White Background
    onBackground = WayfindingNavy,
    surface = Color.White,                   // Pure White Surface
    onSurface = WayfindingNavy,
    surfaceVariant = Color(0xFFEBE8E1),
    onSurfaceVariant = Color(0xFF475569)
)

// Expressive Shapes Token Definition (Large corners on hero, smaller elsewhere)
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Material 3 Expressive Theme wrapper for Emergency Direction.
 * Enforces bold, calm "wayfinding" safety colors and disables dynamic color.
 */
@Composable
fun MaterialExpressiveTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) ExpressiveDarkColorScheme else ExpressiveLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = ExpressiveShapes,
        content = content
    )
}
