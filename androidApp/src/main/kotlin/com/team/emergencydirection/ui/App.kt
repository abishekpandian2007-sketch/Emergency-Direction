package com.team.emergencydirection.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.DrillReport
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.RollCallSummary
import com.team.emergencydirection.model.SafeRoute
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
import com.team.emergencydirection.ui.components.*
import com.team.emergencydirection.ui.screens.*
import com.team.emergencydirection.ui.screens.admin.AdminPanelScreen
import com.team.emergencydirection.ui.screens.alerts.AlertDetailScreen
import com.team.emergencydirection.ui.screens.alerts.AlertsScreen
import com.team.emergencydirection.ui.screens.contacts.EmergencyContactsScreen
import com.team.emergencydirection.ui.screens.firstaid.FirstAidScreen
import com.team.emergencydirection.ui.screens.home.HomeScreen
import com.team.emergencydirection.ui.screens.kit.EmergencyKitScreen
import com.team.emergencydirection.ui.screens.more.MoreScreen
import com.team.emergencydirection.ui.screens.more.OfflineMapsScreen
import com.team.emergencydirection.ui.screens.onboarding.SplashScreen
import com.team.emergencydirection.ui.screens.rollcall.RollCallScreen
import com.team.emergencydirection.ui.theme.*
import com.team.emergencydirection.util.PdfReportExporter
import kotlinx.coroutines.launch

enum class Screen(val label: String, val pageIndex: Int) {
    HOME("Home", 0),
    ALERTS("Alerts", 1),
    MAP("Safe Route", 2),
    SOS("Emergency SOS", 3),
    MORE("More", 4),
    KIT("Kit", -1),
    FIRST_AID("First Aid", -1),
    CONTACTS("Emergency Contacts", -1),
    OFFLINE_MAPS("Offline Maps", -1),
    ROLL_CALL("Roll Call", -1),
    ADMIN("Admin", -1),
    ALERT_DETAIL("Alert Detail", -1)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    initialTargetScreen: String? = null,
    isEmergencyLaunch: Boolean = false,
    onGoogleSignIn: (suspend () -> Result<Pair<String, String>>)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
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

    val activeEvacuationState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    var isSplashActive by remember { mutableStateOf(!isEmergencyLaunch) }
    var isFirstLoginOnboarding by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = when (initialTargetScreen) {
            "MAP" -> 2
            "ALERTS" -> 1
            else -> 0
        },
        pageCount = { 5 }
    )

    var currentScreen by remember {
        mutableStateOf(
            when (initialTargetScreen) {
                "MAP" -> Screen.MAP
                "ALERTS" -> Screen.ALERTS
                else -> Screen.HOME
            }
        )
    }

    // Sync pager page with current screen when swiped
    LaunchedEffect(pagerState.currentPage) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        currentScreen = when (pagerState.currentPage) {
            0 -> Screen.HOME
            1 -> Screen.ALERTS
            2 -> Screen.MAP
            3 -> Screen.SOS
            4 -> Screen.MORE
            else -> Screen.HOME
        }
    }

    var selectedAlertForDetail by remember { mutableStateOf<DisasterAlert?>(null) }
    var activeDrillReport by remember { mutableStateOf<DrillReport?>(null) }
    var unauthenticatedFirstAidActive by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    val defaultUser = remember {
        com.team.emergencydirection.model.User(
            uid = "stu-101",
            email = "asha.student@school.edu",
            name = "Asha Sharma",
            role = UserRole.STUDENT,
            schoolId = "school-springfield-01",
            classId = "class-10a",
            assignedAssemblyPointId = "point-south-auditorium"
        )
    }

    MaterialExpressiveTheme {
        val user = authState.currentUser ?: defaultUser

        if (showProfileSheet) {
            ModalBottomSheet(
                onDismissRequest = { showProfileSheet = false }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = user.name.take(2).uppercase(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = user.email,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = when (user.role) {
                            UserRole.STUDENT -> MaterialTheme.colorScheme.primaryContainer
                            UserRole.TEACHER -> MaterialTheme.colorScheme.tertiaryContainer
                            UserRole.ADMIN -> MaterialTheme.colorScheme.errorContainer
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${user.role.label} · ${user.classId ?: "Springfield Academy"}",
                            color = when (user.role) {
                                UserRole.STUDENT -> MaterialTheme.colorScheme.primary
                                UserRole.TEACHER -> MaterialTheme.colorScheme.tertiary
                                UserRole.ADMIN -> MaterialTheme.colorScheme.error
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    ExpressiveButton(
                        text = "Sign Out of Account",
                        onClick = {
                            showProfileSheet = false
                            coroutineScope.launch { authRepository.signOut() }
                        },
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        if (isSplashActive) {
            SplashScreen(onSplashFinished = { isSplashActive = false })
        } else if (unauthenticatedFirstAidActive) {
            FirstAidScreen(
                onCallEmergency112 = { },
                onBack = { unauthenticatedFirstAidActive = false }
            )
        } else if (isFirstLoginOnboarding) {
            PermissionOnboardingScreen(onContinue = { _, _ -> isFirstLoginOnboarding = false })
        } else if (activeDrillReport != null) {
            DrillReportScreen(
                report = activeDrillReport!!,
                onExportPdf = { report: DrillReport -> PdfReportExporter.generateReportText(report) },
                onDismiss = { activeDrillReport = null }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                        com.team.emergencydirection.simulation.SimulationActiveTopBanner()
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = "App Shield",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = "EMERGENCY DIRECTION",
                                            color = MaterialTheme.colorScheme.error,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.8.sp
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = user.name,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "• ${user.role.label}",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { showProfileSheet = true },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = "User Profile",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    FloatingBottomNavBar(
                        currentScreen = currentScreen,
                        onScreenSelected = { screen ->
                            if (screen.pageIndex >= 0) {
                                currentScreen = screen
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(screen.pageIndex)
                                }
                            }
                        },
                        onSwipeHorizontal = { dragAmount ->
                            val targetPage = if (dragAmount > 20f) {
                                (pagerState.currentPage - 1).coerceAtLeast(0)
                            } else if (dragAmount < -20f) {
                                (pagerState.currentPage + 1).coerceAtMost(4)
                            } else {
                                pagerState.currentPage
                            }
                            if (targetPage != pagerState.currentPage) {
                                coroutineScope.launch { pagerState.animateScrollToPage(targetPage) }
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    val isSubScreen = currentScreen == Screen.KIT ||
                            currentScreen == Screen.FIRST_AID ||
                            currentScreen == Screen.CONTACTS ||
                            currentScreen == Screen.OFFLINE_MAPS ||
                            currentScreen == Screen.ROLL_CALL ||
                            currentScreen == Screen.ADMIN ||
                            currentScreen == Screen.ALERT_DETAIL

                    if (isSubScreen) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (currentScreen) {
                                Screen.ALERT_DETAIL -> selectedAlertForDetail?.let { alert ->
                                    AlertDetailScreen(
                                        alert = alert,
                                        onNavigateToRoute = {
                                            currentScreen = Screen.MAP
                                            coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                        },
                                        onBack = { currentScreen = Screen.ALERTS }
                                    )
                                }
                                Screen.KIT -> EmergencyKitScreen(onBack = { currentScreen = Screen.MORE })
                                Screen.FIRST_AID -> FirstAidScreen(onCallEmergency112 = { }, onBack = { currentScreen = Screen.MORE })
                                Screen.CONTACTS -> EmergencyContactsScreen(onBack = { currentScreen = Screen.MORE })
                                Screen.OFFLINE_MAPS -> OfflineMapsScreen(onBack = { currentScreen = Screen.MORE })
                                Screen.ROLL_CALL -> RollCallScreen(
                                    summary = rollCallSummary,
                                    students = rollCallStudents,
                                    isDrillActive = true,
                                    onUpdateStatus = { studentUid: String, status: StudentSafetyStatus ->
                                        coroutineScope.launch {
                                            rollCallRepository.updateStudentSafetyStatus("school-springfield-01", "class-10a", studentUid, status)
                                        }
                                    },
                                    onBroadcastCheckIn = {
                                        coroutineScope.launch {
                                            rollCallRepository.broadcastCheckInRequest("school-springfield-01", "class-10a")
                                        }
                                    },
                                    onCompleteDrill = { durationSecs: Long ->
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
                                    onAddAssemblyPoint = { point: AssemblyPoint ->
                                        coroutineScope.launch {
                                            schoolRepository.addAssemblyPoint("school-springfield-01", point)
                                        }
                                    },
                                    onAddSafeRoute = { route: SafeRoute ->
                                        coroutineScope.launch {
                                            schoolRepository.addSafeRoute("school-springfield-01", route)
                                        }
                                    },
                                    onMarkBlockedPath = { path: BlockedPath ->
                                        coroutineScope.launch {
                                            schoolRepository.markBlockedPath("school-springfield-01", path)
                                        }
                                    },
                                    onSavePlan = { plan: EvacuationPlan ->
                                        coroutineScope.launch {
                                            schoolRepository.saveEvacuationPlan("school-springfield-01", plan)
                                        }
                                    },
                                    onTogglePlanActive = { planId: String, isActive: Boolean ->
                                        coroutineScope.launch {
                                            schoolRepository.setPlanActive("school-springfield-01", planId, isActive)
                                        }
                                    }
                                )
                                else -> {}
                            }
                        }
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = pagerState.currentPage != 2,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (page) {
                                0 -> HomeScreen(
                                    user = user,
                                    activeAlerts = activeAlerts,
                                    evacuationPlans = evacuationPlans,
                                    assemblyPoints = assemblyPoints,
                                    safeRoutes = safeRoutes,
                                    blockedPaths = blockedPaths,
                                    onStartEvacuation = {
                                        currentScreen = Screen.MAP
                                        coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                    },
                                    onNavigateToKit = { currentScreen = Screen.KIT },
                                    onNavigateToFirstAid = { currentScreen = Screen.FIRST_AID },
                                    onNavigateToRollCall = { currentScreen = Screen.ROLL_CALL }
                                )
                                1 -> AlertsScreen(
                                    alerts = activeAlerts,
                                    onSelectAlert = { alert: DisasterAlert ->
                                        selectedAlertForDetail = alert
                                        currentScreen = Screen.ALERT_DETAIL
                                    }
                                )
                                2 -> CampusMapScreen(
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
                                3 -> SosScreen(
                                    onTriggerSos = { reason: DisasterType ->
                                        coroutineScope.launch {
                                            emergencyRepository.triggerSosAlert("school-springfield-01", user.uid, user.name, reason, assemblyPoints.first().location)
                                        }
                                    },
                                    onCallEmergency112 = { },
                                    onCancel = {
                                        currentScreen = Screen.HOME
                                        coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                    }
                                )
                                4 -> MoreScreen(
                                    user = user,
                                    onNavigateTo = { currentScreen = it },
                                    onSignOutClick = {
                                        coroutineScope.launch { authRepository.signOut() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
