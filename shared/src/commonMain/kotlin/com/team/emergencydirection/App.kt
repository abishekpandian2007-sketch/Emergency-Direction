package com.team.emergencydirection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.StudentSafetyStatus
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.repository.AuthRepository
import com.team.emergencydirection.repository.EmergencyRepository
import com.team.emergencydirection.repository.FirebaseAuthRepository
import com.team.emergencydirection.repository.FirebaseEmergencyRepository
import com.team.emergencydirection.repository.FirebaseRollCallRepository
import com.team.emergencydirection.repository.FirebaseSchoolRepository
import com.team.emergencydirection.repository.RollCallRepository
import com.team.emergencydirection.repository.SchoolRepository
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.screens.AdminPanelScreen
import com.team.emergencydirection.ui.screens.AlertDetailScreen
import com.team.emergencydirection.ui.screens.AlertsScreen
import com.team.emergencydirection.ui.screens.CampusMapScreen
import com.team.emergencydirection.ui.screens.DrillReportScreen
import com.team.emergencydirection.ui.screens.EmergencyKitScreen
import com.team.emergencydirection.ui.screens.FirstAidScreen
import com.team.emergencydirection.ui.screens.HomeScreen
import com.team.emergencydirection.ui.screens.PermissionOnboardingScreen
import com.team.emergencydirection.ui.screens.RollCallScreen
import com.team.emergencydirection.ui.screens.SignInScreen
import com.team.emergencydirection.ui.screens.SosScreen
import com.team.emergencydirection.ui.screens.SplashScreen
import com.team.emergencydirection.util.PdfReportExporter
import kotlinx.coroutines.launch

enum class Screen(val label: String) {
    HOME("Home"),
    ALERTS("Alerts"),
    MAP("Map"),
    SOS("SOS"),
    MORE("More"),
    KIT("Kit"),
    FIRST_AID("First Aid"),
    ROLL_CALL("Roll Call"),
    ADMIN("Admin"),
    ALERT_DETAIL("Alert Detail")
}

@Composable
fun App(
    initialTargetScreen: String? = null,
    onGoogleSignIn: (suspend () -> Result<Pair<String, String>>)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val authRepository: AuthRepository = remember { FirebaseAuthRepository() }
    val schoolRepository: SchoolRepository = remember { FirebaseSchoolRepository() }
    val emergencyRepository: EmergencyRepository = remember { FirebaseEmergencyRepository() }
    val rollCallRepository: RollCallRepository = remember { FirebaseRollCallRepository() }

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

    // ONE SINGLE SOURCE OF TRUTH RESOLUTION
    val activeEvacuationState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    var isSplashActive by remember { mutableStateOf(true) }
    var isFirstLoginOnboarding by remember { mutableStateOf(false) }
    var currentScreen by remember {
        mutableStateOf(
            if (initialTargetScreen == "MAP") Screen.MAP
            else if (initialTargetScreen == "ALERTS") Screen.ALERTS
            else Screen.HOME
        )
    }
    var selectedAlertForDetail by remember { mutableStateOf<com.team.emergencydirection.model.DisasterAlert?>(null) }
    var activeDrillReport by remember { mutableStateOf<DrillReport?>(null) }
    var unauthenticatedFirstAidActive by remember { mutableStateOf(false) }

    MaterialExpressiveTheme {
        val user = authState.currentUser

        if (isSplashActive) {
            SplashScreen(onSplashFinished = { isSplashActive = false })
        } else if (unauthenticatedFirstAidActive) {
            FirstAidScreen(
                onCallEmergency112 = { },
                onBack = { unauthenticatedFirstAidActive = false }
            )
        } else if (user == null) {
            SignInScreen(
                authState = authState,
                onSignInSubmitted = { email, pass ->
                    coroutineScope.launch {
                        val result = authRepository.signInWithEmailAndPassword(email, pass)
                        if (result.isSuccess) {
                            isFirstLoginOnboarding = true
                        }
                    }
                },
                onGoogleSignInClicked = {
                    coroutineScope.launch {
                        if (onGoogleSignIn != null) {
                            val googleResult = onGoogleSignIn()
                            if (googleResult.isSuccess) {
                                val pair = googleResult.getOrThrow()
                                val authResult = authRepository.signInWithGoogle(pair.first, pair.second)
                                if (authResult.isSuccess) {
                                    isFirstLoginOnboarding = true
                                }
                            }
                        } else {
                            val authResult = authRepository.signInWithGoogle("google-token-id", "asha.student@school.edu")
                            if (authResult.isSuccess) {
                                isFirstLoginOnboarding = true
                            }
                        }
                    }
                },
                onCallEmergency112 = { },
                onNavigateToFirstAid = { unauthenticatedFirstAidActive = true }
            )
        } else if (isFirstLoginOnboarding) {
            PermissionOnboardingScreen(onContinue = { _, _ -> isFirstLoginOnboarding = false })
        } else if (activeDrillReport != null) {
            DrillReportScreen(
                report = activeDrillReport!!,
                onExportPdf = { report -> PdfReportExporter.generateReportText(report) },
                onDismiss = { activeDrillReport = null }
            )
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                topBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "EMERGENCY DIRECTION",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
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
                                        coroutineScope.launch { authRepository.signOut() }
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
                        val main5NavItems = listOf(Screen.HOME, Screen.ALERTS, Screen.MAP, Screen.SOS, Screen.MORE)

                        main5NavItems.forEach { screen ->
                            NavigationBarItem(
                                selected = currentScreen == screen ||
                                        (screen == Screen.MORE && (currentScreen == Screen.KIT || currentScreen == Screen.FIRST_AID || currentScreen == Screen.ROLL_CALL || currentScreen == Screen.ADMIN)),
                                onClick = { currentScreen = screen },
                                label = { Text(screen.label, fontSize = 11.sp, maxLines = 1) },
                                icon = {
                                    Surface(
                                        color = if (screen == Screen.SOS) MaterialTheme.colorScheme.error else Color.Transparent,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = when (screen) {
                                                Screen.HOME -> "🏠"
                                                Screen.ALERTS -> "📢"
                                                Screen.MAP -> "🗺️"
                                                Screen.SOS -> "🚨"
                                                else -> "⚙️"
                                            },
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
                        Screen.HOME -> HomeScreen(
                            user = user,
                            activeAlerts = activeAlerts,
                            evacuationPlans = evacuationPlans,
                            assemblyPoints = assemblyPoints,
                            safeRoutes = safeRoutes,
                            blockedPaths = blockedPaths,
                            onStartEvacuation = { currentScreen = Screen.MAP },
                            onNavigateToKit = { currentScreen = Screen.KIT },
                            onNavigateToFirstAid = { currentScreen = Screen.FIRST_AID }
                        )
                        Screen.ALERTS -> AlertsScreen(
                            alerts = activeAlerts,
                            onSelectAlert = { alert ->
                                selectedAlertForDetail = alert
                                currentScreen = Screen.ALERT_DETAIL
                            }
                        )
                        Screen.ALERT_DETAIL -> selectedAlertForDetail?.let { alert ->
                            AlertDetailScreen(
                                alert = alert,
                                onNavigateToRoute = { currentScreen = Screen.MAP },
                                onBack = { currentScreen = Screen.ALERTS }
                            )
                        }
                        Screen.MAP -> CampusMapScreen(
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
                        Screen.SOS -> SosScreen(
                            onTriggerSos = { reason ->
                                coroutineScope.launch {
                                    emergencyRepository.triggerSosAlert("school-springfield-01", user.uid, user.name, reason, assemblyPoints.first().location)
                                }
                            },
                            onCallEmergency112 = { },
                            onCancel = { currentScreen = Screen.HOME }
                        )
                        Screen.MORE -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Text(
                                        text = "ADDITIONAL EVACUATION TOOLS",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "More Options & System Commands",
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }

                                item {
                                    ExpressiveButton(
                                        text = "🎒 Emergency Evacuation Kit Checklist",
                                        onClick = { currentScreen = Screen.KIT },
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                item {
                                    ExpressiveButton(
                                        text = "🩹 Offline First Aid Guides",
                                        onClick = { currentScreen = Screen.FIRST_AID },
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (user.role == UserRole.TEACHER || user.role == UserRole.ADMIN) {
                                    item {
                                        ExpressiveButton(
                                            text = "📋 Teacher Class Roll Call Command",
                                            onClick = { currentScreen = Screen.ROLL_CALL },
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }

                                if (user.role == UserRole.ADMIN) {
                                    item {
                                        ExpressiveButton(
                                            text = "🛠️ Admin Evacuation Command Hub",
                                            onClick = { currentScreen = Screen.ADMIN },
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                        }
                        Screen.KIT -> EmergencyKitScreen(onBack = { currentScreen = Screen.MORE })
                        Screen.FIRST_AID -> FirstAidScreen(onCallEmergency112 = { }, onBack = { currentScreen = Screen.MORE })
                        Screen.ROLL_CALL -> RollCallScreen(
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
                        Screen.ADMIN -> AdminPanelScreen(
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
                }
            }
        }
    }
}
