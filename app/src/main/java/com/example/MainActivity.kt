package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EventCategory
import com.example.ui.CollegeViewModel
import com.example.ui.components.AddEditEventDialog
import com.example.ui.components.AddEditNoticeDialog
import com.example.ui.components.AdminDashboardScreen
import com.example.ui.components.AdminLoginDialog
import com.example.ui.components.AdminMenuDialog
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CollegeHeader
import com.example.ui.components.EventCard
import com.example.ui.components.EventDetailDialog
import com.example.ui.components.InteractiveCalendar
import com.example.ui.components.NoticeDetailDialog
import com.example.ui.components.NoticesScreen
import com.example.ui.theme.CollegeLightBg
import com.example.ui.theme.CollegeNavy
import com.example.ui.theme.ShreeMedhaTheme
import com.example.util.NotificationHelper

class MainActivity : ComponentActivity() {

    private val viewModel: CollegeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleNotificationIntent(intent)

        setContent {
            ShreeMedhaTheme {
                CollegeAppContent(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent != null && intent.hasExtra(NotificationHelper.EXTRA_TARGET_TAB)) {
            val targetTab = intent.getIntExtra(NotificationHelper.EXTRA_TARGET_TAB, 0)
            viewModel.selectTab(targetTab)
        }
    }
}

@Composable
fun CollegeAppContent(viewModel: CollegeViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Request Notification Permission for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(context, "Notifications enabled for SMDC updates!", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val unreadEventsCount by viewModel.unreadEventsCount.collectAsStateWithLifecycle()
    val unreadNoticesCount by viewModel.unreadNoticesCount.collectAsStateWithLifecycle()
    val recentNewEventIds by viewModel.recentNewEventIds.collectAsStateWithLifecycle()
    val recentNewNoticeIds by viewModel.recentNewNoticeIds.collectAsStateWithLifecycle()
    val inAppNotification by viewModel.inAppNotification.collectAsStateWithLifecycle()

    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()

    val currentMonthEvents by viewModel.currentMonthEvents.collectAsStateWithLifecycle()
    val selectedDateEvents by viewModel.selectedDateEvents.collectAsStateWithLifecycle()
    val allEvents by viewModel.allEvents.collectAsStateWithLifecycle()
    val allNotices by viewModel.allNotices.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()

    val adminSubTab by viewModel.adminSubTab.collectAsStateWithLifecycle()
    val isSyncingWithFirestore by viewModel.isSyncingWithFirestore.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    val adminAuditLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()

    val showAdminLoginDialog by viewModel.showAdminLoginDialog.collectAsStateWithLifecycle()
    val showAdminMenuDialog by viewModel.showAdminMenuDialog.collectAsStateWithLifecycle()
    val showAddEventDialog by viewModel.showAddEventDialog.collectAsStateWithLifecycle()
    val showAddNoticeDialog by viewModel.showAddNoticeDialog.collectAsStateWithLifecycle()

    val editingEvent by viewModel.editingEvent.collectAsStateWithLifecycle()
    val editingNotice by viewModel.editingNotice.collectAsStateWithLifecycle()

    val selectedEventDetail by viewModel.selectedEventDetail.collectAsStateWithLifecycle()
    val selectedNoticeDetail by viewModel.selectedNoticeDetail.collectAsStateWithLifecycle()

    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    // Show Toast / Snackbar for status messages
    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CollegeLightBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BottomNavBar(
                selectedTab = selectedTab,
                isAdminLoggedIn = isAdminLoggedIn,
                unreadEventsCount = unreadEventsCount,
                unreadNoticesCount = unreadNoticesCount,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddEventDialog() },
                    containerColor = CollegeNavy,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Event") },
                    text = { Text("Add Event", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("add_event_fab")
                )
            } else if (selectedTab == 2) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddNoticeDialog() },
                    containerColor = CollegeNavy,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Post Notice") },
                    text = { Text("Post Notice", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("post_notice_fab")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header with Campus background & Admin status button
            CollegeHeader(
                isAdminLoggedIn = isAdminLoggedIn,
                onAdminLoginClick = {
                    if (isAdminLoggedIn) {
                        viewModel.toggleAdminMenuDialog(true)
                    } else {
                        viewModel.toggleAdminLoginDialog(true)
                    }
                }
            )

            // In-App Notification Banner
            AnimatedVisibility(
                visible = inAppNotification != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                inAppNotification?.let { msg ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("in_app_notification_banner"),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        listOf(CollegeNavy, Color(0xFF1E3A8A))
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = msg,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = {
                                            if (msg.contains("Notice", ignoreCase = true)) {
                                                viewModel.selectTab(2)
                                            } else {
                                                viewModel.selectTab(1)
                                            }
                                            viewModel.clearInAppNotification()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("View", color = CollegeNavy, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { viewModel.clearInAppNotification() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Main View Body based on Selected Tab
            when (selectedTab) {
                0 -> {
                    // TAB 0: INTERACTIVE MONTHLY CALENDAR VIEW
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 80.dp)
                    ) {
                        // Interactive Calendar
                        item {
                            InteractiveCalendar(
                                selectedYear = selectedYear,
                                selectedMonth = selectedMonth,
                                selectedDateStr = selectedDate,
                                monthEvents = currentMonthEvents,
                                onDateSelected = { viewModel.selectDate(it) },
                                onMonthNavigate = { viewModel.navigateMonth(it) },
                                onJumpToMonth = { y, m -> viewModel.jumpToMonth(y, m) }
                            )
                        }

                        // Date Events Title Bar
                        item {
                            val formattedDateTitle = formatDisplayTitle(selectedDate).uppercase()
                            Text(
                                text = "EVENTS ON $formattedDateTitle",
                                color = CollegeNavy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                                    .testTag("events_on_date_header")
                            )
                        }

                        // List of events for selected date
                        if (selectedDateEvents.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventBusy,
                                            contentDescription = null,
                                            tint = Color(0xFFA0AEC0),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "No Events",
                                            color = CollegeNavy,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "There are no events scheduled for this date.",
                                            color = Color(0xFF718096),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            items(selectedDateEvents, key = { it.id }) { event ->
                                EventCard(
                                    event = event,
                                    isAdminLoggedIn = isAdminLoggedIn,
                                    isNewEvent = recentNewEventIds.contains(event.id),
                                    onViewDetailsClick = { viewModel.showEventDetail(event) },
                                    onEditClick = { viewModel.openAddEventDialog(event) },
                                    onDeleteClick = { viewModel.deleteEvent(event) }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: ALL EVENTS LIST
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 80.dp)
                    ) {
                        // Category Filter Chips
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                val isSelected = categoryFilter == null
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) CollegeNavy else Color.White)
                                        .clickable { viewModel.setCategoryFilter(null) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "All Events",
                                        color = if (isSelected) Color.White else CollegeNavy,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            val categories = listOf(
                                EventCategory.COLLEGE_EVENT,
                                EventCategory.HOLIDAY,
                                EventCategory.INTERNAL_ASSESSMENT,
                                EventCategory.ACADEMIC_ACTIVITY
                            )

                            items(categories) { category ->
                                val isSelected = categoryFilter == category
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) category.getColor() else Color.White)
                                        .clickable { viewModel.setCategoryFilter(category) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = category.displayName,
                                        color = if (isSelected) Color.White else category.getColor(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        val filteredEvents = remember(allEvents, categoryFilter) {
                            if (categoryFilter == null) allEvents
                            else allEvents.filter { it.category == categoryFilter }
                        }

                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(filteredEvents, key = { it.id }) { event ->
                                EventCard(
                                    event = event,
                                    isAdminLoggedIn = isAdminLoggedIn,
                                    isNewEvent = recentNewEventIds.contains(event.id),
                                    onViewDetailsClick = { viewModel.showEventDetail(event) },
                                    onEditClick = { viewModel.openAddEventDialog(event) },
                                    onDeleteClick = { viewModel.deleteEvent(event) }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: NOTICES
                    NoticesScreen(
                        notices = notices,
                        searchQuery = searchQuery,
                        isAdminLoggedIn = isAdminLoggedIn,
                        recentNewNoticeIds = recentNewNoticeIds,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onReadNotice = { viewModel.showNoticeDetail(it) },
                        onEditNotice = { viewModel.openAddNoticeDialog(it) },
                        onDeleteNotice = { viewModel.deleteNotice(it) },
                        modifier = Modifier.padding(bottom = 80.dp)
                    )
                }

                3 -> {
                    // TAB 3: DEDICATED ADMIN DASHBOARD SCREEN
                    AdminDashboardScreen(
                        isAdminLoggedIn = isAdminLoggedIn,
                        allEvents = allEvents,
                        allNotices = allNotices,
                        auditLogs = adminAuditLogs,
                        isSyncingWithFirestore = isSyncingWithFirestore,
                        lastSyncTime = lastSyncTime,
                        adminSubTab = adminSubTab,
                        onAdminSubTabChange = { viewModel.setAdminSubTab(it) },
                        onLogin = { passcode -> viewModel.loginAdmin(passcode) },
                        onLogout = { viewModel.logoutAdmin() },
                        onAddEvent = { viewModel.openAddEventDialog() },
                        onEditEvent = { viewModel.openAddEventDialog(it) },
                        onDeleteEvent = { viewModel.deleteEvent(it) },
                        onToggleEventPinned = { viewModel.toggleEventPinned(it) },
                        onToggleEventPublished = { viewModel.toggleEventPublished(it) },
                        onViewEventDetail = { viewModel.showEventDetail(it) },
                        onAddNotice = { viewModel.openAddNoticeDialog() },
                        onEditNotice = { viewModel.openAddNoticeDialog(it) },
                        onDeleteNotice = { viewModel.deleteNotice(it) },
                        onToggleNoticeImportant = { viewModel.toggleNoticeImportant(it) },
                        onViewNoticeDetail = { viewModel.showNoticeDetail(it) },
                        onSyncAllToFirestore = { viewModel.syncAllToFirestore() },
                        onFetchFromFirestore = { viewModel.fetchFromFirestore() },
                        onResetDefaults = { viewModel.resetDataToSessionDefaults() },
                        onTriggerTestNotification = { viewModel.triggerTestPushNotification(it) }
                    )
                }
            }
        }

        // Dialogs
        if (showAdminLoginDialog) {
            AdminLoginDialog(
                onDismiss = { viewModel.toggleAdminLoginDialog(false) },
                onLogin = { passcode -> viewModel.loginAdmin(passcode) }
            )
        }

        if (showAdminMenuDialog) {
            AdminMenuDialog(
                onDismiss = { viewModel.toggleAdminMenuDialog(false) },
                onOpenDashboard = { viewModel.selectTab(3) },
                onAddEvent = { viewModel.openAddEventDialog() },
                onAddNotice = { viewModel.openAddNoticeDialog() },
                onLogout = { viewModel.logoutAdmin() }
            )
        }

        if (showAddEventDialog) {
            AddEditEventDialog(
                initialEvent = editingEvent,
                defaultDate = selectedDate,
                onDismiss = { viewModel.closeAddEventDialog() },
                onSave = { title, category, startDate, endDate, displayDate, startTime, endTime, location, description, isPublished ->
                    viewModel.saveEvent(
                        title, category, startDate, endDate, displayDate, startTime, endTime, location, description, isPublished = isPublished
                    )
                }
            )
        }

        if (showAddNoticeDialog) {
            AddEditNoticeDialog(
                initialNotice = editingNotice,
                onDismiss = { viewModel.closeAddNoticeDialog() },
                onSave = { title, category, datePosted, summary, content, isImportant, attachmentName ->
                    viewModel.saveNotice(
                        title, category, datePosted, summary, content, isImportant, attachmentName
                    )
                }
            )
        }

        if (selectedEventDetail != null) {
            EventDetailDialog(
                event = selectedEventDetail!!,
                onDismiss = { viewModel.showEventDetail(null) }
            )
        }

        if (selectedNoticeDetail != null) {
            NoticeDetailDialog(
                notice = selectedNoticeDetail!!,
                onDismiss = { viewModel.showNoticeDetail(null) }
            )
        }
    }
}

private fun formatDisplayTitle(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        if (parts.size == 3) {
            val day = parts[2].toInt()
            val monthNum = parts[1].toInt()
            val year = parts[0]
            val monthNames = arrayOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
            val monthName = if (monthNum in 1..12) monthNames[monthNum - 1] else "July"
            "$day $monthName $year"
        } else {
            dateStr
        }
    } catch (e: Exception) {
        dateStr
    }
}
