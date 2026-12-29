package com.team.emergencydirection.ui.screens.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.ui.Screen

@Composable
fun MoreScreen(
    user: User,
    onNavigateTo: (Screen) -> Unit,
    onSignOutClick: () -> Unit
) {
    var showSignOutConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ACCOUNT & SETTINGS",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProfileCard(user)
        }

        item {
            Text(
                text = "OFFLINE PREPAREDNESS",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column {
                    ActionListItem(
                        title = "Emergency Kit",
                        subtitle = "Evacuation Checklist",
                        icon = Icons.Rounded.Backpack,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        onClick = { onNavigateTo(Screen.KIT) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    ActionListItem(
                        title = "First Aid Guides",
                        subtitle = "Offline Available",
                        icon = Icons.Rounded.MedicalServices,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigateTo(Screen.FIRST_AID) }
                    )
                }
            }
        }

        if (user.role == UserRole.TEACHER || user.role == UserRole.ADMIN) {
            item {
                Text(
                    text = "ROLE-BASED TOOLS",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column {
                        ActionListItem(
                            title = "Teacher Roll Call",
                            subtitle = "Check-in students during drills",
                            icon = Icons.Rounded.Checklist,
                            iconTint = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigateTo(Screen.ROLL_CALL) }
                        )
                        if (user.role == UserRole.ADMIN) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            ActionListItem(
                                title = "Admin Panel",
                                subtitle = "Evacuation Command Hub",
                                icon = Icons.Rounded.AdminPanelSettings,
                                iconTint = MaterialTheme.colorScheme.error,
                                onClick = { onNavigateTo(Screen.ADMIN) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "SYSTEM",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column {
                    ActionListItem(
                        title = "Permissions & GPS Status",
                        subtitle = "Manage location and notifications",
                        icon = Icons.Rounded.GpsFixed,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = { /* Handle permissions */ }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    ActionListItem(
                        title = "Sync Offline Queue",
                        subtitle = "All data synced",
                        icon = Icons.Rounded.CloudSync,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = { /* Handle sync */ }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { showSignOutConfirm = true },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Sign Out", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out of Emergency Direction?") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileCard(user: User) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(2).uppercase(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = user.email,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = when (user.role) {
                        UserRole.STUDENT -> MaterialTheme.colorScheme.primaryContainer
                        UserRole.TEACHER -> MaterialTheme.colorScheme.tertiaryContainer
                        UserRole.ADMIN -> MaterialTheme.colorScheme.errorContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${user.role.label} · ${user.classId ?: "Academy"}",
                        color = when (user.role) {
                            UserRole.STUDENT -> MaterialTheme.colorScheme.onPrimaryContainer
                            UserRole.TEACHER -> MaterialTheme.colorScheme.onTertiaryContainer
                            UserRole.ADMIN -> MaterialTheme.colorScheme.onErrorContainer
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionListItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = iconTint.copy(alpha = 0.15f),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = "Navigate",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(name = "1. Light Theme", showSystemUi = true)
@Composable
fun MoreScreenPreviewLight() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme(themeMode = com.team.emergencydirection.ui.theme.AppThemeMode.LIGHT) {
        MoreScreen(
            user = com.team.emergencydirection.ui.preview.PreviewData.MockStudentUser,
            onNavigateTo = {},
            onSignOutClick = {}
        )
    }
}

@Preview(name = "2. Dark Theme", showSystemUi = true)
@Composable
fun MoreScreenPreviewDark() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme(themeMode = com.team.emergencydirection.ui.theme.AppThemeMode.DARK) {
        MoreScreen(
            user = com.team.emergencydirection.ui.preview.PreviewData.MockAdminUser,
            onNavigateTo = {},
            onSignOutClick = {}
        )
    }
}
