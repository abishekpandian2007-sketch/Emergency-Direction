package com.team.emergencydirection.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.SpringWayfindingButton
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

/**
 * Material 3 Expressive Alert Detail Screen.
 * Features:
 * - Clean back navigation + full-width hero severity banner.
 * - Structured "Recommended Actions" numbered timeline.
 * - Sticky bottom action bar anchored above system insets for fast Map navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertDetailScreen(
    alert: DisasterAlert,
    onNavigateToRoute: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alert Details", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding()
                ) {
                    if (alert.isActive) {
                        SpringWayfindingButton(
                            text = "NAVIGATE TO SAFE EXIT",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            onClick = onNavigateToRoute
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        onClick = { /* Confirm safe logic */ },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Safe", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm I Am Safe", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Severity Banner
            item {
                Surface(
                    color = when (alert.severity) {
                        SeverityLevel.RED -> MaterialTheme.colorScheme.errorContainer
                        SeverityLevel.ORANGE -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = when (alert.severity) {
                                    SeverityLevel.RED -> MaterialTheme.colorScheme.error
                                    SeverityLevel.ORANGE -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (alert.severity == SeverityLevel.RED) Icons.Rounded.ErrorOutline else Icons.Rounded.Info,
                                        contentDescription = "Severity",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = alert.severity.label.uppercase(),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            Text(
                                text = alert.timestamp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = alert.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 28.sp
                        )

                        Text(
                            text = "Source: Springfield Academy Security Command",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            // Description
            item {
                Text(
                    text = alert.description,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }

            // Timeline Instructions
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RECOMMENDED ACTIONS",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            itemsIndexed(alert.instructions) { index, instruction ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (index < alert.instructions.size - 1) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(24.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = instruction,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 4.dp, bottom = if (index < alert.instructions.size - 1) 16.dp else 0.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "Alert Detail Screen Preview - Light")
@Composable
fun AlertDetailScreenPreviewLight() {
    val sampleAlert = DisasterAlert(
        "1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED,
        "Rising water levels near Riverside District. Evacuate to higher ground immediately.",
        listOf("Proceed via Science Block Corridor to Area B.", "Report directly to South Auditorium Area B.", "Check in with Ms. Kapoor upon arrival."),
        "11:40 AM", 0.4
    )
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        AlertDetailScreen(alert = sampleAlert, onNavigateToRoute = {}, onBack = {})
    }
}

@Preview(name = "Alert Detail Screen Preview - Dark")
@Composable
fun AlertDetailScreenPreviewDark() {
    val sampleAlert = DisasterAlert(
        "1", DisasterType.EARTHQUAKE, "Earthquake Drill Instructions", SeverityLevel.ORANGE,
        "Mandatory campus-wide drill. Drop, cover, and hold on before evacuating.",
        listOf("Drop and cover under a sturdy desk.", "Wait for the all-clear bell.", "Proceed to designated assembly area."),
        "09:00 AM", 0.0
    )
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        AlertDetailScreen(alert = sampleAlert, onNavigateToRoute = {}, onBack = {})
    }
}
