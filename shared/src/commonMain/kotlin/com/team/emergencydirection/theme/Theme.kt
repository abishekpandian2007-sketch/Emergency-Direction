package com.team.emergencydirection.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Dark Color Scheme - High Contrast Navy & Slate
private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),             // Sky Blue
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFF8FAFC),

    secondary = Color(0xFF10B981),           // Safe Mint Green
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),

    tertiary = Color(0xFFF59E0B),            // Warning Amber
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFDE68A),

    error = Color(0xFFEF4444),               // STRICTLY RESERVED FOR SOS / DANGER
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFCA5A5),

    background = Color(0xFF0F172A),          // Deep Navy
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),             // Slate Surface
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1)
)

// Light Color Scheme - Clean High Contrast
private val ExpressiveLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),            // Deep Sky Blue
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),

    secondary = Color(0xFF059669),          // Safe Mint Green
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF047857),

    tertiary = Color(0xFFD97706),           // Warning Amber
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFFB45309),

    error = Color(0xFFDC2626),              // STRICTLY RESERVED FOR SOS / DANGER
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),

    background = Color(0xFFF8FAFC),         // Light Slate
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),            // Pure White Surface
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569)
)

// Expressive Shapes Token Definition
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Material 3 Expressive Theme wrapper for Emergency Direction.
 * Provides light & dark theme tokens, strict color-use guidelines,
 * and expressive shape/motion definitions across KMP targets.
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
