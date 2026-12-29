package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentRollCallItem
import com.team.emergencydirection.model.StudentSafetyStatus
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.components.ButtonGroupItem
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.ExpressiveButtonGroup
import kotlinx.coroutines.delay

/**
 * Expressive Teacher Roll Call Command Screen.
 * Teacher Flow: Alert Banner -> Class Roster -> Mark Missing/Injured via Expressive Button Groups -> Submit Report.
 */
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Active Drill / Evacuation Header Banner
        Surface(
            color = if (isDrillActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isDrillActive) "ACTIVE DISASTER DRILL" else "TEACHER ROLL CALL COMMAND",
                        color = if (isDrillActive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summary.className,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "⏱️ $formattedTime",
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Attendance Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("SAFE ✅", color = MaterialTheme.colorScheme.onSecondaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${summary.safeCount}", color = MaterialTheme.colorScheme.onSecondaryContainer, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("MISSING ⚠️", color = MaterialTheme.colorScheme.onTertiaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${summary.missingCount}", color = MaterialTheme.colorScheme.onTertiaryContainer, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("INJURED", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${summary.injuredCount}", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Student Roster Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Student Roster (${students.size})",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    students.forEach { onUpdateStatus(it.studentUid, StudentSafetyStatus.SAFE) }
                }
            ) {
                Text("Mark All Safe ✅", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }

        // Student Roster with Expressive Segmented Toggles
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(students) { student ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = student.studentName,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Assigned: ${student.assignedAssemblyPoint}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Expressive Segmented Status Buttons
                        ExpressiveButtonGroup(
                            items = listOf(
                                ButtonGroupItem(StudentSafetyStatus.SAFE, "SAFE", "✅"),
                                ButtonGroupItem(StudentSafetyStatus.MISSING, "MISSING", "⚠️"),
                                ButtonGroupItem(StudentSafetyStatus.INJURED, "INJURED")
                            ),
                            selectedItem = student.status,
                            onItemSelected = { newStatus ->
                                onUpdateStatus(student.studentUid, newStatus)
                            },
                            selectedContainerColor = when (student.status) {
                                StudentSafetyStatus.SAFE -> MaterialTheme.colorScheme.secondary
                                StudentSafetyStatus.MISSING -> MaterialTheme.colorScheme.tertiary
                                StudentSafetyStatus.INJURED -> MaterialTheme.colorScheme.error
                            },
                            selectedContentColor = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBroadcastCheckIn,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .fillMaxWidth()
            ) {
                Text("Broadcast Check-In Prompt to Students", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }

            ExpressiveButton(
                text = "Submit Class Roll Call Report",
                onClick = {
                    isSubmitting = true
                    onCompleteDrill(timerSeconds)
                },
                isLoading = isSubmitting,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    }
}

@Preview(name = "Roll Call Screen Preview")
@Composable
fun RollCallScreenPreview() {
    MaterialExpressiveTheme(useDarkTheme = true) {
        Surface {
            RollCallScreen(
                summary = RollCallSummary("class-10a", "Grade 10-A", 2, 1, 1, 4),
                students = listOf(
                    StudentRollCallItem("1", "Asha Sharma", "class-10a", StudentSafetyStatus.SAFE, "11:42 AM", "South Auditorium Area B"),
                    StudentRollCallItem("2", "Rohan Verma", "class-10a", StudentSafetyStatus.SAFE, "11:45 AM", "South Auditorium Area B"),
                    StudentRollCallItem("3", "Kiran Patel", "class-10a", StudentSafetyStatus.MISSING, null, "South Auditorium Area B"),
                    StudentRollCallItem("4", "Meena Joshi", "class-10a", StudentSafetyStatus.INJURED, "11:48 AM", "South Auditorium Area B")
                ),
                isDrillActive = true,
                onUpdateStatus = { _, _ -> },
                onBroadcastCheckIn = {},
                onCompleteDrill = {}
            )
        }
    }
}
