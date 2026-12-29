package com.team.emergencydirection.ui.screens.rollcall

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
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
import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import com.team.emergencydirection.ui.components.ButtonGroupItem
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.ExpressiveButtonGroup
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme
import kotlinx.coroutines.delay

enum class RosterFilter { ALL, UNCHECKED, HELP, SAFE }

/**
 * Material 3 Expressive Teacher Roll Call Command Screen.
 * Features:
 * - Hero Dashboard Card with animated progress bar for safe students.
 * - Fast Triage Controls (pill search and rapid filter chips).
 * - Expressive Roster Rows with avatar initials and compact segmented toggles.
 * - Zero Emojis (Vector Icons only).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RollCallScreen(
    summary: RollCallSummary,
    students: List<StudentRollCallItem>,
    isDrillActive: Boolean,
    onUpdateStatus: (studentUid: String, status: StudentSafetyStatus) -> Unit,
    onBroadcastCheckIn: () -> Unit,
    onCompleteDrill: (durationSeconds: Long) -> Unit
) {
    var timerSeconds by remember { mutableStateOf(165L) }
    var isSubmitting by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(RosterFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(isDrillActive) {
        if (isDrillActive) {
            while (true) {
                delay(1000L)
                timerSeconds++
            }
        }
    }

    val minutes = timerSeconds / 60
    val seconds = timerSeconds % 60
    val formattedTime = "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"

    val filteredStudents = remember(students, filter, searchQuery) {
        students.filter { student ->
            val matchesFilter = when (filter) {
                RosterFilter.ALL -> true
                RosterFilter.UNCHECKED -> student.status == StudentSafetyStatus.MISSING && student.lastCheckInTime == null
                RosterFilter.HELP -> student.status == StudentSafetyStatus.INJURED || (student.status == StudentSafetyStatus.MISSING && student.lastCheckInTime != null)
                RosterFilter.SAFE -> student.status == StudentSafetyStatus.SAFE
            }
            val matchesSearch = student.studentName.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val safePercentage = if (summary.totalStudents > 0) summary.safeCount.toFloat() / summary.totalStudents else 0f
    val animatedSafePercentage by animateFloatAsState(
        targetValue = safePercentage,
        animationSpec = tween(500),
        label = "safePercentage"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Active Drill / Evacuation Hero Dashboard
            Surface(
                color = if (isDrillActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isDrillActive) "ACTIVE DRILL ONGOING" else "ROLL CALL DASHBOARD",
                                color = if (isDrillActive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = summary.className,
                                color = if (isDrillActive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = formattedTime,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricBlock("SAFE", "${summary.safeCount}", Color(0xFF10B981))
                        MetricBlock("MISSING", "${summary.missingCount}", Color(0xFFF59E0B))
                        MetricBlock("INJURED", "${summary.injuredCount}", MaterialTheme.colorScheme.error)
                        MetricBlock("TOTAL", "${summary.totalStudents}", MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { animatedSafePercentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Color(0xFF10B981),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Fast Triage Controls (Search & Filter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search roster...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )

                Surface(
                    onClick = onBroadcastCheckIn,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = "Ping All", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf(
                    RosterFilter.ALL to "All",
                    RosterFilter.UNCHECKED to "Unchecked",
                    RosterFilter.HELP to "Need Help",
                    RosterFilter.SAFE to "Safe"
                )
                filters.forEach { (f, label) ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }
        }

        // Expressive Roster Rows
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredStudents) { student ->
                val cardColor = when (student.status) {
                    StudentSafetyStatus.SAFE -> Color(0xFF10B981).copy(alpha = 0.1f)
                    StudentSafetyStatus.INJURED -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    StudentSafetyStatus.MISSING -> MaterialTheme.colorScheme.surfaceContainerLow
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = student.studentName.take(2).uppercase(),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = student.studentName,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (student.lastCheckInTime != null) {
                                        Text(
                                            text = "Checked in at ${student.lastCheckInTime}",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            if (student.status == StudentSafetyStatus.SAFE) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Safe", tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                            } else if (student.status == StudentSafetyStatus.INJURED) {
                                Icon(Icons.Rounded.Error, contentDescription = "Injured", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(Icons.Rounded.Help, contentDescription = "Missing", tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Compact Expressive Segmented Toggles
                        ExpressiveButtonGroup(
                            items = listOf(
                                ButtonGroupItem(StudentSafetyStatus.SAFE, "SAFE"),
                                ButtonGroupItem(StudentSafetyStatus.MISSING, "MISSING"),
                                ButtonGroupItem(StudentSafetyStatus.INJURED, "INJURED")
                            ),
                            selectedItem = student.status,
                            onItemSelected = { newStatus ->
                                onUpdateStatus(student.studentUid, newStatus)
                            },
                            selectedContainerColor = when (student.status) {
                                StudentSafetyStatus.SAFE -> Color(0xFF10B981)
                                StudentSafetyStatus.MISSING -> Color(0xFFF59E0B)
                                StudentSafetyStatus.INJURED -> MaterialTheme.colorScheme.error
                            },
                            selectedContentColor = Color.White
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                ExpressiveButton(
                    text = "Submit Roll Call Report",
                    onClick = {
                        isSubmitting = true
                        onCompleteDrill(timerSeconds)
                    },
                    isLoading = isSubmitting,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun MetricBlock(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Text(text = value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Black)
    }
}

@Preview(name = "Roll Call Screen Preview - Light")
@Composable
fun RollCallScreenPreviewLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        RollCallScreen(
            summary = RollCallSummary("class-10a", "Grade 10-A", 2, 1, 1, 4),
            students = listOf(
                StudentRollCallItem("1", "Asha Sharma", "class-10a", StudentSafetyStatus.SAFE, "11:42 AM", "Area B"),
                StudentRollCallItem("3", "Kiran Patel", "class-10a", StudentSafetyStatus.MISSING, null, "Area B"),
                StudentRollCallItem("4", "Meena Joshi", "class-10a", StudentSafetyStatus.INJURED, "11:48 AM", "Area B")
            ),
            isDrillActive = true,
            onUpdateStatus = { _, _ -> },
            onBroadcastCheckIn = {},
            onCompleteDrill = {}
        )
    }
}

@Preview(name = "Roll Call Screen Preview - Dark")
@Composable
fun RollCallScreenPreviewDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        RollCallScreen(
            summary = RollCallSummary("class-10a", "Grade 10-A", 2, 1, 1, 4),
            students = listOf(
                StudentRollCallItem("1", "Asha Sharma", "class-10a", StudentSafetyStatus.SAFE, "11:42 AM", "Area B")
            ),
            isDrillActive = false,
            onUpdateStatus = { _, _ -> },
            onBroadcastCheckIn = {},
            onCompleteDrill = {}
        )
    }
}
