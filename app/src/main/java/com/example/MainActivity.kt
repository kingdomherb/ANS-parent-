package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AnsBranches
import com.example.data.AnsRepository
import com.example.data.Student
import com.example.data.UiState
import com.example.ui.AnsViewModel
import com.example.ui.components.AnsCenteredTopBar
import com.example.ui.screens.AcademicScreen
import com.example.ui.screens.AddEditStudentDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.ParentProfileDialog
import com.example.ui.signOut
import com.example.ui.theme.ANSParentTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ANSParentTheme {
                AnsAppRoot()
            }
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun AnsAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: AnsViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        AnsViewModel(
                            repository = AnsRepository(db),
                            currentUserId = user.uid,
                            currentUserEmail = user.email.orEmpty(),
                            currentUserDisplayName = user.displayName.orEmpty()
                        )
                    }
                }
            )
            AnsAuthenticatedShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun AnsAuthenticatedShell(viewModel: AnsViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val selectedBranchId by viewModel.selectedBranchId.collectAsStateWithLifecycle()
    val selectedStudentId by viewModel.selectedStudentId.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val studentsState by viewModel.students.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendance.collectAsStateWithLifecycle()
    val tahfidzState by viewModel.tahfidz.collectAsStateWithLifecycle()
    val dailyState by viewModel.dailyReports.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoices.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val teachersState by viewModel.teachers.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcements.collectAsStateWithLifecycle()
    val eventsState by viewModel.calendarEvents.collectAsStateWithLifecycle()

    val userProfile = (profileState as? UiState.Success)?.data
    val students = (studentsState as? UiState.Success)?.data.orEmpty()
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val tahfidz = (tahfidzState as? UiState.Success)?.data.orEmpty()
    val dailyReports = (dailyState as? UiState.Success)?.data.orEmpty()
    val invoices = (invoicesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val teachers = (teachersState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()

    val selectedStudent = students.firstOrNull { it.id == selectedStudentId } ?: students.firstOrNull()
    val unreadNotifCount = notifications.count { !it.readFlag }

    var currentTab by remember { mutableIntStateOf(0) }
    var academicSubTab by remember { mutableIntStateOf(0) }
    var infoSubTab by remember { mutableIntStateOf(0) }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Student?>(null) }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Back handler returns to Beranda from secondary tabs
    BackHandler(enabled = currentTab != 0) {
        currentTab = 0
    }

    val navTabs = listOf(
        NavTab("Beranda", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavTab("Akademik", Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_academic"),
        NavTab("Keuangan", Icons.Filled.Payments, Icons.Outlined.Payments, "nav_finance"),
        NavTab("Info", Icons.Filled.Campaign, Icons.Outlined.Campaign, "nav_info"),
        NavTab("Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                AnsCenteredTopBar(
                    unreadNotifications = unreadNotifCount,
                    onNotificationsClick = { showNotificationsDialog = true },
                    onProfileClick = { showProfileDialog = true },
                    branchLabel = AnsBranches.byId(selectedBranchId).name
                )
            },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = currentTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = currentTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        0 -> HomeScreen(
                            userProfile = userProfile,
                            students = students,
                            selectedStudent = selectedStudent,
                            selectedBranchId = selectedBranchId,
                            attendance = attendance,
                            tahfidz = tahfidz,
                            invoices = invoices,
                            notifications = notifications,
                            teachers = teachers,
                            onSelectBranch = { viewModel.selectBranch(it) },
                            onSelectStudent = { viewModel.selectStudent(it) },
                            onAddStudentClick = { editingStudent = null; showStudentDialog = true },
                            onEditStudentClick = { editingStudent = it; showStudentDialog = true },
                            onUpdateStudentPhoto = { stu, uri ->
                                viewModel.saveStudent(stu.copy(photoUri = uri))
                            },
                            onQuickNavigate = { target ->
                                when (target) {
                                    "academic_attendance" -> { academicSubTab = 0; currentTab = 1 }
                                    "academic_tahfidz" -> { academicSubTab = 1; currentTab = 1 }
                                    "academic_daily" -> { academicSubTab = 2; currentTab = 1 }
                                    "info_calendar" -> { infoSubTab = 1; currentTab = 3 }
                                }
                            },
                            onOpenNotifications = { showNotificationsDialog = true }
                        )

                        1 -> AcademicScreen(
                            initialTab = academicSubTab,
                            students = students,
                            selectedStudent = selectedStudent,
                            attendance = attendance,
                            tahfidz = tahfidz,
                            dailyReports = dailyReports,
                            onAddAttendance = { viewModel.addAttendance(it) },
                            onDeleteAttendance = { viewModel.deleteAttendance(it) },
                            onAddTahfidz = { viewModel.addTahfidz(it) },
                            onDeleteTahfidz = { viewModel.deleteTahfidz(it) },
                            onAddDailyReport = { viewModel.addDailyReport(it) },
                            onDeleteDailyReport = { viewModel.deleteDailyReport(it) },
                            onNeedStudentClick = { editingStudent = null; showStudentDialog = true }
                        )

                        2 -> FinanceScreen(
                            isAdmin = isAdmin,
                            students = students,
                            selectedStudent = selectedStudent,
                            invoices = invoices,
                            onAddInvoice = { viewModel.addInvoice(it) },
                            onSubmitPaymentProof = { id, m, ref, note ->
                                viewModel.submitPaymentProof(id, m, ref, note)
                            },
                            onMarkPaid = { viewModel.markInvoicePaid(it) },
                            onDeleteInvoice = { viewModel.deleteInvoice(it) },
                            onNeedStudentClick = { editingStudent = null; showStudentDialog = true }
                        )

                        3 -> InfoScreen(
                            initialTab = infoSubTab,
                            isAdmin = isAdmin,
                            announcements = announcements,
                            calendarEvents = events,
                            onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) },
                            onDeleteCalendarEvent = { viewModel.deleteCalendarEvent(it) }
                        )

                        4 -> AdminDashboardScreen(
                            isAdmin = isAdmin,
                            selectedBranchId = selectedBranchId,
                            students = students,
                            teachers = teachers,
                            attendance = attendance,
                            invoices = invoices,
                            onSelectBranch = { viewModel.selectBranch(it) },
                            onAddStudent = { editingStudent = null; showStudentDialog = true },
                            onEditStudent = { editingStudent = it; showStudentDialog = true },
                            onDeleteStudent = { viewModel.deleteStudent(it) },
                            onSaveTeacher = { viewModel.saveTeacher(it) },
                            onDeleteTeacher = { viewModel.deleteTeacher(it) },
                            onSyncBranchTeachers = { viewModel.seedBranchTeachersIfAdmin(it) },
                            onAddAnnouncement = { viewModel.addAnnouncement(it) },
                            onAddCalendarEvent = { viewModel.addCalendarEvent(it) }
                        )
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ParentProfileDialog(
            profile = userProfile,
            authEmail = viewModel.currentUserEmail,
            authName = viewModel.currentUserDisplayName,
            isAdmin = isAdmin,
            onDismiss = { showProfileDialog = false },
            onSave = { name, email, phone, branch ->
                viewModel.saveUserProfile(name, email, phone, branch)
            },
            onSignOut = {
                showProfileDialog = false
                signOut(credentialManager = credentialManager, scope = scope)
            }
        )
    }

    if (showStudentDialog) {
        AddEditStudentDialog(
            initial = editingStudent,
            defaultBranchId = selectedBranchId,
            defaultParentName = userProfile?.fullName?.ifBlank { viewModel.currentUserDisplayName } ?: viewModel.currentUserDisplayName,
            defaultParentEmail = userProfile?.email?.ifBlank { viewModel.currentUserEmail } ?: viewModel.currentUserEmail,
            defaultParentPhone = userProfile?.phoneNumber.orEmpty(),
            teachers = teachers,
            onDismiss = { showStudentDialog = false; editingStudent = null },
            onSave = { stu -> viewModel.saveStudent(stu) }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = notifications,
            onMarkRead = { viewModel.markNotificationRead(it) },
            onDismiss = { showNotificationsDialog = false }
        )
    }
}
