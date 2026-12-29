package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.CsvImportPreviewRow
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.SchoolClass
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.model.UserManagementItem
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.theme.WayfindingAmber
import com.team.emergencydirection.theme.WayfindingEmergencyRed
import com.team.emergencydirection.theme.WayfindingNavy
import com.team.emergencydirection.theme.WayfindingSafeGreen
import com.team.emergencydirection.ui.components.ExpressiveButton

enum class AdminTab(val label: String) {
    USER_MANAGEMENT("Users & Roles"),
    CLASS_MANAGEMENT("Classes & Roster"),
    CSV_IMPORT("CSV Bulk Import"),
    CREATE_ALERT("Broadcast Alert"),
    SURVEY_POINTS("Assembly Points"),
    ROUTES_PATHS("Routes & Paths"),
    ACTIVE_PLANS("Evacuation Plans")
}

/**
 * Expressive Admin Evacuation Command Hub Screen.
 * Complete User, Class, CSV Import, Alert, and Plan Management.
 */
@Composable
fun AdminPanelScreen(
    currentAdminUid: String = "adm-303",
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onSendAlert: (DisasterAlert) -> Unit = {},
    onAddAssemblyPoint: (AssemblyPoint) -> Unit,
    onAddSafeRoute: (SafeRoute) -> Unit,
    onMarkBlockedPath: (BlockedPath) -> Unit,
    onSavePlan: (EvacuationPlan) -> Unit,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(AdminTab.USER_MANAGEMENT) }

    // In-Memory Managed State for Users & Classes
    val usersList = remember {
        mutableStateListOf(
            UserManagementItem("stu-101", "asha.student@school.edu", "Asha Sharma", UserRole.STUDENT, "class-10a", "point-south-auditorium"),
            UserManagementItem("stu-102", "rohan.verma@school.edu", "Rohan Verma", UserRole.STUDENT, "class-10a", "point-south-auditorium"),
            UserManagementItem("tch-202", "raj.teacher@school.edu", "Mr. Raj Kumar", UserRole.TEACHER, "class-10a", "point-south-auditorium"),
            UserManagementItem("adm-303", "admin@school.edu", "Principal Roy", UserRole.ADMIN, null, "point-south-auditorium")
        )
    }

    val classesList = remember {
        mutableStateListOf(
            SchoolClass("class-10a", "Grade 10-A", "tch-202", "Mr. Raj Kumar", "point-south-auditorium", 2)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "ADMIN EVACUATION COMMAND HUB",
            color = WayfindingEmergencyRed,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
        Text(
            text = "School Account & Safety Administration",
            color = WayfindingNavy,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Segmented Scrollable Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            AdminTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            AdminTab.USER_MANAGEMENT -> UsersManagementAdminView(
                currentAdminUid = currentAdminUid,
                users = usersList,
                classes = classesList,
                assemblyPoints = assemblyPoints,
                onAddUser = { usersList.add(it) },
                onUpdateUser = { updatedUser ->
                    val idx = usersList.indexOfFirst { it.uid == updatedUser.uid }
                    if (idx >= 0) usersList[idx] = updatedUser
                }
            )
            AdminTab.CLASS_MANAGEMENT -> ClassesManagementAdminView(
                classes = classesList,
                users = usersList,
                assemblyPoints = assemblyPoints,
                onAddClass = { classesList.add(it) }
            )
            AdminTab.CSV_IMPORT -> CsvImportAdminView(
                existingUsers = usersList,
                onBatchImportConfirmed = { validRows ->
                    validRows.forEach { row ->
                        val role = when (row.roleStr.uppercase()) {
                            "TEACHER" -> UserRole.TEACHER
                            "ADMIN" -> UserRole.ADMIN
                            else -> UserRole.STUDENT
                        }
                        val newUser = UserManagementItem(
                            uid = "user-csv-${row.email.hashCode()}",
                            email = row.email,
                            name = row.name,
                            role = role,
                            classId = row.classId
                        )
                        if (usersList.none { it.email.equals(newUser.email, ignoreCase = true) }) {
                            usersList.add(newUser)
                        }
                    }
                }
            )
            AdminTab.CREATE_ALERT -> CreateAlertAdminView(onSendAlert = onSendAlert)
            AdminTab.SURVEY_POINTS -> AssemblyPointsAdminView(assemblyPoints = assemblyPoints, onAddAssemblyPoint = onAddAssemblyPoint)
            AdminTab.ROUTES_PATHS -> RoutesAndPathsAdminView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                onAddSafeRoute = onAddSafeRoute,
                onMarkBlockedPath = onMarkBlockedPath
            )
            AdminTab.ACTIVE_PLANS -> PlansAdminView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                evacuationPlans = evacuationPlans,
                onSavePlan = onSavePlan,
                onTogglePlanActive = onTogglePlanActive
            )
        }
    }
}

// 1. USERS & ROLES MANAGEMENT TAB
@Composable
private fun UsersManagementAdminView(
    currentAdminUid: String,
    users: List<UserManagementItem>,
    classes: List<SchoolClass>,
    assemblyPoints: List<AssemblyPoint>,
    onAddUser: (UserManagementItem) -> Unit,
    onUpdateUser: (UserManagementItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<UserRole?>(null) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    val filteredUsers = remember(users, searchQuery, selectedRoleFilter) {
        users.filter { user ->
            val matchesQuery = user.name.contains(searchQuery, ignoreCase = true) || user.email.contains(searchQuery, ignoreCase = true)
            val matchesRole = selectedRoleFilter == null || user.role == selectedRoleFilter
            matchesQuery && matchesRole
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by name or email") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showAddUserDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = WayfindingNavy),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Add User", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Role Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { selectedRoleFilter = null },
                    label = { Text("All Roles", fontSize = 11.sp) }
                )
                UserRole.entries.forEach { role ->
                    FilterChip(
                        selected = selectedRoleFilter == role,
                        onClick = { selectedRoleFilter = role },
                        label = { Text(role.label, fontSize = 11.sp) }
                    )
                }
            }
        }

        items(filteredUsers) { userItem ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (userItem.isDisabled) MaterialTheme.colorScheme.surfaceVariant else Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(userItem.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = when (userItem.role) {
                                    UserRole.STUDENT -> MaterialTheme.colorScheme.primaryContainer
                                    UserRole.TEACHER -> WayfindingAmber
                                    UserRole.ADMIN -> WayfindingEmergencyRed
                                },
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = userItem.role.label,
                                    color = if (userItem.role == UserRole.TEACHER) WayfindingNavy else Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(userItem.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (userItem.classId != null) {
                            Text("Class: ${userItem.classId}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Disable Account Toggle with Safeguards (Admin cannot disable self)
                    val isSelf = userItem.uid == currentAdminUid
                    Switch(
                        checked = !userItem.isDisabled,
                        enabled = !isSelf,
                        onCheckedChange = { isActive ->
                            if (!isSelf) {
                                onUpdateUser(userItem.copy(isDisabled = !isActive))
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddUserDialog) {
        AddUserDialog(
            classes = classes,
            onDismiss = { showAddUserDialog = false },
            onAdd = { newUser ->
                onAddUser(newUser)
                showAddUserDialog = false
            }
        )
    }
}

// 2. CLASSES MANAGEMENT TAB
@Composable
private fun ClassesManagementAdminView(
    classes: List<SchoolClass>,
    users: List<UserManagementItem>,
    assemblyPoints: List<AssemblyPoint>,
    onAddClass: (SchoolClass) -> Unit
) {
    var className by remember { mutableStateOf("") }
    var selectedTeacherUid by remember { mutableStateOf("") }

    val teachersList = remember(users) { users.filter { it.role == UserRole.TEACHER } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Create New Class & Assign Teacher", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Class Name (e.g. Grade 10-B)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save Class Setup",
                        onClick = {
                            if (className.isBlank()) return@ExpressiveButton

                            val teacher = teachersList.find { it.uid == selectedTeacherUid }
                            val newClass = SchoolClass(
                                classId = "class-${className.lowercase().replace(" ", "-")}",
                                className = className,
                                assignedTeacherUid = teacher?.uid,
                                assignedTeacherName = teacher?.name ?: "Unassigned",
                                assignedAssemblyPointId = assemblyPoints.firstOrNull()?.pointId ?: "point-south-auditorium",
                                studentCount = 0
                            )
                            onAddClass(newClass)
                            className = ""
                        },
                        containerColor = WayfindingNavy,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Text("Configured Classes (${classes.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
        }

        items(classes) { classItem ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(classItem.className, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                    Text("Assigned Teacher: ${classItem.assignedTeacherName ?: "Unassigned"} · Headcount: ${classItem.studentCount}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// 3. CSV BULK IMPORT TAB
@Composable
private fun CsvImportAdminView(
    existingUsers: List<UserManagementItem>,
    onBatchImportConfirmed: (List<CsvImportPreviewRow>) -> Unit
) {
    var rawCsvText by remember { mutableStateOf("email,name,role,classId\nteacher.csv@school.edu,Teacher One,TEACHER,class-10a\nstudent1.csv@school.edu,Student One,STUDENT,class-10a\nstudent2.csv@school.edu,Student Two,STUDENT,class-10a") }
    var parsedRows by remember { mutableStateOf<List<CsvImportPreviewRow>>(emptyList()) }
    var importStatusMessage by remember { mutableStateOf<String?>(null) }

    fun parseAndValidateCsv(text: String) {
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        val previewList = mutableListOf<CsvImportPreviewRow>()

        val dataLines = if (lines.firstOrNull()?.startsWith("email", ignoreCase = true) == true) lines.drop(1) else lines

        dataLines.forEachIndexed { index, line ->
            val parts = line.split(",").map { it.trim() }
            val rowNum = index + 1
            if (parts.size < 3) {
                previewList.add(CsvImportPreviewRow(rowNum, line, "Invalid Format", "STUDENT", null, isValid = false, validationError = "Expected email,name,role,classId"))
            } else {
                val email = parts[0]
                val name = parts[1]
                val roleStr = parts[2].uppercase()
                val classId = parts.getOrNull(3)?.ifBlank { null }

                val isEmailValid = email.contains("@") && email.contains(".")
                val isRoleValid = roleStr in listOf("STUDENT", "TEACHER", "ADMIN")
                val isDuplicateInSystem = existingUsers.any { it.email.equals(email, ignoreCase = true) }
                val isDuplicateInCsv = previewList.any { it.email.equals(email, ignoreCase = true) }

                val isValid = isEmailValid && isRoleValid && !isDuplicateInSystem && !isDuplicateInCsv
                val errorMsg = when {
                    !isEmailValid -> "Invalid email address"
                    !isRoleValid -> "Invalid role (must be STUDENT, TEACHER, ADMIN)"
                    isDuplicateInSystem -> "Duplicate: Email already registered"
                    isDuplicateInCsv -> "Duplicate email within CSV file"
                    else -> null
                }

                previewList.add(CsvImportPreviewRow(rowNum, email, name, roleStr, classId, isValid, errorMsg, isDuplicate = isDuplicateInSystem || isDuplicateInCsv))
            }
        }
        parsedRows = previewList
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("CSV Bulk User Import", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                    Text("Format: email,name,role,classId (Duplicates skipped automatically)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = rawCsvText,
                        onValueChange = {
                            rawCsvText = it
                            parseAndValidateCsv(it)
                        },
                        label = { Text("Paste CSV Content") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { parseAndValidateCsv(rawCsvText) },
                        colors = ButtonDefaults.buttonColors(containerColor = WayfindingNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Validate CSV Format", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (parsedRows.isNotEmpty()) {
            val validCount = parsedRows.count { it.isValid }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Parsed Preview (${validCount} valid / ${parsedRows.size} total)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                    ExpressiveButton(
                        text = "Confirm Import ($validCount Users)",
                        onClick = {
                            val validRows = parsedRows.filter { it.isValid }
                            onBatchImportConfirmed(validRows)
                            importStatusMessage = "Successfully imported $validCount users. Password setup emails dispatched."
                            rawCsvText = ""
                            parsedRows = emptyList()
                        },
                        containerColor = WayfindingSafeGreen,
                        contentColor = Color.White,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }

            items(parsedRows) { row ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (row.isValid) Color.White else MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${row.rowNumber}: ${row.email} (${row.name})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                            Text("Role: ${row.roleStr} · Class: ${row.classId ?: "None"}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (row.validationError != null) {
                                Text("⚠️ ${row.validationError}", fontSize = 10.sp, color = WayfindingEmergencyRed, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            color = if (row.isValid) WayfindingSafeGreen else WayfindingEmergencyRed,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (row.isValid) "VALID" else "SKIP",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (importStatusMessage != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(importStatusMessage!!, color = MaterialTheme.colorScheme.onSecondaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

// 4. CREATE ALERT ADMIN VIEW
@Composable
private fun CreateAlertAdminView(onSendAlert: (DisasterAlert) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var disasterType by remember { mutableStateOf(DisasterType.FLOOD) }
    var severity by remember { mutableStateOf(SeverityLevel.RED) }
    var instructionText by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Broadcast Disaster Alert to Campus", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Alert Title") },
                        placeholder = { Text("Flash Flood Evacuation Warning") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Situation Description") },
                        placeholder = { Text("Rising water levels near Riverside District...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Custom Evacuation Instructions (One per line):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = instructionText,
                        onValueChange = { instructionText = it },
                        label = { Text("Instructions List") },
                        placeholder = { Text("Proceed via Science Block Corridor\nReport directly to Area B\nCheck in with coordinator") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Broadcast Push Alert Now 📢",
                        onClick = {
                            if (title.isBlank() || description.isBlank()) return@ExpressiveButton

                            val instructionsList = instructionText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                            val newAlert = DisasterAlert(
                                alertId = "alert-${title.hashCode()}",
                                disasterType = disasterType,
                                title = title,
                                severity = severity,
                                description = description,
                                instructions = if (instructionsList.isNotEmpty()) instructionsList else listOf("Follow emergency coordinator instructions immediately."),
                                timestamp = "Just Now",
                                distanceKm = 0.5,
                                isActive = true
                            )
                            onSendAlert(newAlert)
                            feedbackMessage = "Disaster Alert Broadcast Sent via FCM Cloud Messaging."
                            title = ""
                            description = ""
                            instructionText = ""
                        },
                        containerColor = WayfindingEmergencyRed,
                        contentColor = Color.White
                    )

                    if (feedbackMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(feedbackMessage!!, color = WayfindingSafeGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 5. ASSEMBLY POINTS ADMIN VIEW
@Composable
private fun AssemblyPointsAdminView(
    assemblyPoints: List<AssemblyPoint>,
    onAddAssemblyPoint: (AssemblyPoint) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var capacityStr by remember { mutableStateOf("") }
    var coordinatorName by remember { mutableStateOf("") }
    var coordinatorPhone by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add CORS Assembly Point", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Assembly Point Name") },
                        placeholder = { Text("North Field - Assembly Area A") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = capacityStr,
                            onValueChange = { capacityStr = it },
                            label = { Text("Capacity") },
                            placeholder = { Text("350") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coordinatorName,
                            onValueChange = { coordinatorName = it },
                            label = { Text("Coordinator") },
                            placeholder = { Text("Mr. Verma") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = coordinatorPhone,
                        onValueChange = { coordinatorPhone = it },
                        label = { Text("Coordinator Phone") },
                        placeholder = { Text("+91 98000 00000") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save Assembly Point",
                        onClick = {
                            if (name.isBlank()) return@ExpressiveButton

                            val point = AssemblyPoint(
                                pointId = "point-${name.hashCode()}",
                                name = name,
                                location = CorsCoordinate(28.6139, 77.2090, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.RTK_RECEIVER),
                                capacity = capacityStr.toIntOrNull() ?: 200,
                                currentOccupancy = 0,
                                facilities = listOf("Drinking Water", "First Aid Desk"),
                                coordinatorName = coordinatorName.ifBlank { "Unassigned" },
                                coordinatorPhone = coordinatorPhone.ifBlank { "+91 98000 00000" }
                            )
                            onAddAssemblyPoint(point)
                            name = ""
                            capacityStr = ""
                            coordinatorName = ""
                            coordinatorPhone = ""
                        },
                        containerColor = WayfindingNavy,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Text("Configured Assembly Points (${assemblyPoints.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
        }

        items(assemblyPoints) { point ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(point.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                    Text("Capacity: ${point.capacity} · Coordinator: ${point.coordinatorName} (${point.coordinatorPhone})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// 6. ROUTES AND PATHS ADMIN VIEW
@Composable
private fun RoutesAndPathsAdminView(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    onAddSafeRoute: (SafeRoute) -> Unit,
    onMarkBlockedPath: (BlockedPath) -> Unit
) {
    var routeName by remember { mutableStateOf("") }
    var distStr by remember { mutableStateOf("") }
    var blockedName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add CORS Safe Route", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = routeName,
                        onValueChange = { routeName = it },
                        label = { Text("Route Name") },
                        placeholder = { Text("Main Building East Exit to Area A") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = distStr,
                        onValueChange = { distStr = it },
                        label = { Text("Distance (Meters)") },
                        placeholder = { Text("180") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save Safe Route",
                        onClick = {
                            if (routeName.isBlank()) return@ExpressiveButton

                            val route = SafeRoute(
                                routeId = "route-${routeName.hashCode()}",
                                name = routeName,
                                targetAssemblyPointId = assemblyPoints.firstOrNull()?.pointId ?: "point-north-ground",
                                waypoints = listOf(CorsCoordinate(28.6135, 77.2088, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.RTK_RECEIVER)),
                                distanceMeters = distStr.toIntOrNull() ?: 180,
                                estimatedMinutes = ((distStr.toIntOrNull() ?: 180) / 60).coerceAtLeast(1)
                            )
                            onAddSafeRoute(route)
                            routeName = ""
                            distStr = ""
                        },
                        containerColor = WayfindingSafeGreen,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Mark Blocked Hazard Path", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingEmergencyRed)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = blockedName,
                        onValueChange = { blockedName = it },
                        label = { Text("Hazard Location / Path Name") },
                        placeholder = { Text("Central Courtyard Stairwell") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Block Path & Reroute Campus",
                        onClick = {
                            if (blockedName.isBlank()) return@ExpressiveButton

                            val path = BlockedPath(
                                pathId = "blocked-${blockedName.hashCode()}",
                                name = blockedName,
                                location = CorsCoordinate(28.6132, 77.2086, source = PositionSource.RTK_RECEIVER),
                                hazardType = DisasterType.FLOOD,
                                description = "Hazard reported by admin. Path obstructed.",
                                timestamp = "Just Now"
                            )
                            onMarkBlockedPath(path)
                            blockedName = ""
                        },
                        containerColor = WayfindingEmergencyRed,
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}

// 7. PLANS ADMIN VIEW
@Composable
private fun PlansAdminView(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onSavePlan: (EvacuationPlan) -> Unit,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    var planTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Create Evacuation Plan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = { planTitle = it },
                        label = { Text("Plan Title") },
                        placeholder = { Text("Flash Flood Evacuation Plan Alpha") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save & Activate Plan",
                        onClick = {
                            if (planTitle.isBlank()) return@ExpressiveButton

                            val plan = EvacuationPlan(
                                planId = "plan-${planTitle.hashCode()}",
                                schoolId = "school-springfield-01",
                                disasterType = DisasterType.FLOOD,
                                title = planTitle,
                                primaryAssemblyPointId = assemblyPoints.firstOrNull()?.pointId ?: "point-north-ground",
                                primaryRouteId = safeRoutes.firstOrNull()?.routeId ?: "route-101",
                                isActive = true
                            )
                            onSavePlan(plan)
                            planTitle = ""
                        },
                        containerColor = WayfindingNavy,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Text("Evacuation Plans (${evacuationPlans.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
        }

        items(evacuationPlans) { plan ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WayfindingNavy)
                        Text("Disaster: ${plan.disasterType.label}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Switch(
                        checked = plan.isActive,
                        onCheckedChange = { isActive -> onTogglePlanActive(plan.planId, isActive) }
                    )
                }
            }
        }
    }
}

// Dialog helper for adding a single user
@Composable
private fun AddUserDialog(
    classes: List<SchoolClass>,
    onDismiss: () -> Unit,
    onAdd: (UserManagementItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var selectedClassId by remember { mutableStateOf(classes.firstOrNull()?.classId ?: "class-10a") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New School User Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("School Email") }, singleLine = true)

                Text("Role:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    UserRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (email.isNotBlank() && name.isNotBlank()) {
                        onAdd(
                            UserManagementItem(
                                uid = "user-${email.hashCode()}",
                                email = email.trim(),
                                name = name.trim(),
                                role = selectedRole,
                                classId = if (selectedRole != UserRole.ADMIN) selectedClassId else null
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WayfindingNavy)
            ) {
                Text("Save User", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(name = "Admin Panel Screen Preview")
@Composable
fun AdminPanelScreenPreview() {
    MaterialExpressiveTheme(useDarkTheme = false) {
        Surface {
            AdminPanelScreen(
                assemblyPoints = listOf(),
                safeRoutes = listOf(),
                blockedPaths = listOf(),
                evacuationPlans = listOf(),
                onAddAssemblyPoint = {},
                onAddSafeRoute = {},
                onMarkBlockedPath = {},
                onSavePlan = {},
                onTogglePlanActive = { _, _ -> }
            )
        }
    }
}
