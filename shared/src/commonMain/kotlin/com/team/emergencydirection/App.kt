package com.team.emergencydirection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.DrillReport
import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentSafetyStatus
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.repository.AuthRepository
import com.team.emergencydirection.repository.EmergencyRepository
import com.team.emergencydirection.repository.FakeAuthRepository
import com.team.emergencydirection.repository.FakeEmergencyRepository
import com.team.emergencydirection.repository.FakeRollCallRepository
import com.team.emergencydirection.repository.FakeSchoolRepository
import com.team.emergencydirection.repository.RollCallRepository
import com.team.emergencydirection.repository.SchoolRepository
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.screens.AdminPanelScreen
import com.team.emergencydirection.ui.screens.CampusMapScreen
import com.team.emergencydirection.ui.screens.DrillReportScreen
import com.team.emergencydirection.ui.screens.HomeScreen
import com.team.emergencydirection.ui.screens.RollCallScreen
import com.team.emergencydirection.ui.screens.SignInScreen
import com.team.emergencydirection.util.PdfReportExporter
import kotlinx.coroutines.launch

enum class Screen(val label: String) {
    HOME("Home"),
    ALERTS("Alerts"),
    MAP("Campus Map"),
    SOS("SOS"),
    ROLL_CALL("Roll Call"),
    ADMIN("Admin"),
    KIT("Kit"),
    FIRST_AID("First Aid")
}

@Composable
fun App() {
    val coroutineScope = rememberCoroutineScope()
    val authRepository: AuthRepository = remember { FakeAuthRepository() }
    val schoolRepository: SchoolRepository = remember { FakeSchoolRepository() }
    val emergencyRepository: EmergencyRepository = remember { FakeEmergencyRepository() }
    val rollCallRepository: RollCallRepository = remember { FakeRollCallRepository() }

    val authState by authRepository.authState.collectAsState()
    val assemblyPoints by schoolRepository.getAssemblyPoints("school-springfield-01").collectAsState(initial = emptyList())
    val safeRoutes by schoolRepository.getSafeRoutes("school-springfield-01").collectAsState(initial = emptyList())
    val blockedPaths by schoolRepository.getBlockedPaths("school-springfield-01").collectAsState(initial = emptyList())
    val evacuationPlans by schoolRepository.getEvacuationPlans("school-springfield-01").collectAsState(initial = emptyList())
    val activeAlerts by emergencyRepository.getActiveAlerts("school-springfield-01").collectAsState(initial = emptyList())

    val rollCallSummary by rollCallRepository.getRollCallSummary("school-springfield-01", "class-10a").collectAsState(
        initial = RollCallSummary("class-10a", "Grade 10-A", 2, 1, 1, 4)
    )
    val rollCallStudents by rollCallRepository.getStudentRollCallList("school-springfield-01", "class-10a").collectAsState(initial = emptyList())

    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var activeDrillReport by remember { mutableStateOf<DrillReport?>(null) }

    MaterialExpressiveTheme {
        val user = authState.currentUser

        if (user == null) {
            SignInScreen(
                authState = authState,
                onSignInSubmitted = { email, pass ->
                    coroutineScope.launch {
                        authRepository.signInWithEmailAndPassword(email, pass)
                    }
                },
                onToggleDemoMode = { enabled ->
                    authRepository.toggleDemoMode(enabled)
                },
                onSwitchDemoRole = { role ->
                    authRepository.switchDemoRole(role)
                }
            )
        } else if (activeDrillReport != null) {
            DrillReportScreen(
                report = activeDrillReport!!,
                onExportPdf = { report ->
                    val text = PdfReportExporter.generateReportText(report)
                },
                onDismiss = {
                    activeDrillReport = null
                }
            )
        } else {
            Scaffold(
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "EMERGENCY DIRECTION",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = user.name,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = when (user.role) {
                                        UserRole.STUDENT -> MaterialTheme.colorScheme.primaryContainer
                                        UserRole.TEACHER -> MaterialTheme.colorScheme.tertiaryContainer
                                        UserRole.ADMIN -> MaterialTheme.colorScheme.errorContainer
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = user.role.label,
                                        color = when (user.role) {
                                            UserRole.STUDENT -> MaterialTheme.colorScheme.primary
                                            UserRole.TEACHER -> MaterialTheme.colorScheme.tertiary
                                            UserRole.ADMIN -> MaterialTheme.colorScheme.error
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            authRepository.signOut()
                                        }
                                    }
                                ) {
                                    Text("Sign Out", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) {
                        val availableScreens = mutableListOf(
                            Screen.HOME,
                            Screen.ALERTS,
                            Screen.MAP,
                            Screen.SOS
                        )
                        if (user.role == UserRole.TEACHER || user.role == UserRole.ADMIN) {
                            availableScreens.add(Screen.ROLL_CALL)
                        }
                        if (user.role == UserRole.ADMIN) {
                            availableScreens.add(Screen.ADMIN)
                        }
                        availableScreens.add(Screen.KIT)
                        availableScreens.add(Screen.FIRST_AID)

                        availableScreens.forEach { screen ->
                            NavigationBarItem(
                                selected = currentScreen == screen,
                                onClick = { currentScreen = screen },
                                label = { Text(screen.label, fontSize = 10.sp) },
                                icon = {
                                    Surface(
                                        color = if (screen == Screen.SOS) MaterialTheme.colorScheme.error else Color.Transparent,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (screen == Screen.SOS) "🚨" else "📍",
                                            modifier = Modifier.padding(if (screen == Screen.SOS) 4.dp else 0.dp)
                                        )
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSurface,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (currentScreen) {
                        Screen.HOME -> {
                            HomeScreen(
                                user = user,
                                activeAlerts = activeAlerts,
                                evacuationPlans = evacuationPlans,
                                assemblyPoints = assemblyPoints,
                                safeRoutes = safeRoutes,
                                onNavigateToMap = { currentScreen = Screen.MAP },
                                onNavigateToKit = { currentScreen = Screen.KIT },
                                onNavigateToFirstAid = { currentScreen = Screen.FIRST_AID }
                            )
                        }
                        Screen.MAP -> {
                            CampusMapScreen(
                                activeAlerts = activeAlerts,
                                evacuationPlans = evacuationPlans,
                                assemblyPoints = assemblyPoints,
                                safeRoutes = safeRoutes,
                                blockedPaths = blockedPaths,
                                onMarkSafe = {
                                    coroutineScope.launch {
                                        rollCallRepository.updateStudentSafetyStatus("school-springfield-01", "class-10a", user.uid, StudentSafetyStatus.SAFE)
                                    }
                                },
                                onTriggerSos = {
                                    coroutineScope.launch {
                                        emergencyRepository.triggerSosAlert("school-springfield-01", user.uid, user.name, DisasterType.FLOOD, assemblyPoints.first().location)
                                    }
                                },
                                onTogglePathBlocked = { _, _ -> }
                            )
                        }
                        Screen.ROLL_CALL -> {
                            RollCallScreen(
                                summary = rollCallSummary,
                                students = rollCallStudents,
                                isDrillActive = true,
                                onUpdateStatus = { studentUid, status ->
                                    coroutineScope.launch {
                                        rollCallRepository.updateStudentSafetyStatus("school-springfield-01", "class-10a", studentUid, status)
                                    }
                                },
                                onBroadcastCheckIn = {
                                    coroutineScope.launch {
                                        rollCallRepository.broadcastCheckInRequest("school-springfield-01", "class-10a")
                                    }
                                },
                                onCompleteDrill = { durationSecs ->
                                    activeDrillReport = DrillReport(
                                        reportId = "rep-101",
                                        drillId = "drill-101",
                                        title = "Flash Flood Evacuation Drill Alpha",
                                        disasterType = DisasterType.FLOOD,
                                        schoolId = "school-springfield-01",
                                        classId = "Grade 10-A",
                                        durationSeconds = durationSecs,
                                        safeCount = rollCallSummary.safeCount,
                                        missingCount = rollCallSummary.missingCount,
                                        injuredCount = rollCallSummary.injuredCount,
                                        totalStudents = rollCallSummary.totalStudents,
                                        timestamp = "Today at 11:45 AM",
                                        corsVerifiedRoutesUsed = listOf("Main Building East Exit to Area A"),
                                        summaryText = "Evacuation completed with CORS Verified Route 101."
                                    )
                                }
                            )
                        }
                        Screen.ADMIN -> {
                            AdminPanelScreen(
                                assemblyPoints = assemblyPoints,
                                safeRoutes = safeRoutes,
                                blockedPaths = blockedPaths,
                                evacuationPlans = evacuationPlans,
                                onAddAssemblyPoint = { point ->
                                    coroutineScope.launch {
                                        schoolRepository.addAssemblyPoint("school-springfield-01", point)
                                    }
                                },
                                onAddSafeRoute = { route ->
                                    coroutineScope.launch {
                                        schoolRepository.addSafeRoute("school-springfield-01", route)
                                    }
                                },
                                onMarkBlockedPath = { path ->
                                    coroutineScope.launch {
                                        schoolRepository.markBlockedPath("school-springfield-01", path)
                                    }
                                },
                                onSavePlan = { plan ->
                                    coroutineScope.launch {
                                        schoolRepository.saveEvacuationPlan("school-springfield-01", plan)
                                    }
                                },
                                onTogglePlanActive = { planId, isActive ->
                                    coroutineScope.launch {
                                        schoolRepository.setPlanActive("school-springfield-01", planId, isActive)
                                    }
                                }
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${currentScreen.label} Screen",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
