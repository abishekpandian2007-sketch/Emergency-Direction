package com.team.emergencydirection.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.ui.Screen
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

/**
 * Material 3 Expressive Floating Capsule Bottom Navigation Bar.
 * Features:
 * - Floating capsule container with 32.dp rounded corners and elevation.
 * - Material You theme-aware surfaceContainerHigh background & subtle outline.
 * - Distinct Safety-Red (#E53935) high-contrast SOS tab highlight.
 * - Smooth spring animated pill container for active tabs.
 */
@Composable
fun FloatingBottomNavBar(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        NavItem(Screen.HOME, "Home", Icons.Rounded.Home),
        NavItem(Screen.ALERTS, "Alerts", Icons.Rounded.NotificationsActive),
        NavItem(Screen.MAP, "Map", Icons.Rounded.Map),
        NavItem(Screen.SOS, "SOS", Icons.Rounded.Warning, isSos = true),
        NavItem(Screen.MORE, "More", Icons.Rounded.GridView)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(32.dp),
                spotColor = Color.Black.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = currentScreen == item.screen ||
                        (item.screen == Screen.MORE && (
                                currentScreen == Screen.KIT ||
                                        currentScreen == Screen.FIRST_AID ||
                                        currentScreen == Screen.ROLL_CALL ||
                                        currentScreen == Screen.ADMIN
                                ))

                FloatingNavItemView(
                    item = item,
                    isSelected = isSelected,
                    onClick = { onScreenSelected(item.screen) }
                )
            }
        }
    }
}

private data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val isSos: Boolean = false
)

@Composable
private fun FloatingNavItemView(
    item: NavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor by animateColorAsState(
        targetValue = when {
            item.isSos -> Color(0xFFE53935)
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "containerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            item.isSos -> Color.White
            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "contentColor"
    )

    val pillWidth by animateDpAsState(
        targetValue = if (isSelected || item.isSos) 64.dp else 48.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pillWidth"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(34.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = item.label,
            color = if (isSelected || item.isSos) {
                if (item.isSos) Color(0xFFE53935) else MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontSize = 11.sp,
            fontWeight = if (isSelected || item.isSos) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Preview(name = "Floating Bottom Nav Bar - Light")
@Composable
fun PreviewFloatingBottomNavBarLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        FloatingBottomNavBar(
            currentScreen = Screen.HOME,
            onScreenSelected = {}
        )
    }
}

@Preview(name = "Floating Bottom Nav Bar - Dark")
@Composable
fun PreviewFloatingBottomNavBarDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        FloatingBottomNavBar(
            currentScreen = Screen.MAP,
            onScreenSelected = {}
        )
    }
}
