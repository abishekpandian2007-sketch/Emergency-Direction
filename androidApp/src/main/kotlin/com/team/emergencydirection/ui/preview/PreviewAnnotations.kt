package com.team.emergencydirection.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Multi-preview annotation that represents light and dark themes for full screens.
 */
@Preview(
    name = "1. Light Theme",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait" // Pixel 7 Pro
)
@Preview(
    name = "2. Dark Theme",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait" // Pixel 7 Pro
)
annotation class ScreenPreviews

/**
 * Multi-preview annotation that represents light and dark themes for individual components.
 */
@Preview(
    name = "1. Light Component",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    backgroundColor = 0xFFFFFFFF
)
@Preview(
    name = "2. Dark Component",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    backgroundColor = 0xFF000000
)
annotation class ComponentPreviews

/**
 * Multi-preview annotation focusing on accessibility (large text).
 */
@Preview(
    name = "3. Accessibility (Large Font)",
    fontScale = 1.3f,
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420,isRound=false,chinSize=0dp,orientation=portrait"
)
annotation class AccessibilityPreview
