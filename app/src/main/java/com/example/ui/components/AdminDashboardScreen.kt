package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CollegeEvent
import com.example.data.CollegeNotice
import com.example.data.EventCategory
import com.example.ui.AdminAuditLog
import com.example.ui.theme.CollegeGold
import com.example.ui.theme.CollegeNavy

@Composable
fun AdminDashboardScreen(
    isAdminLoggedIn: Boolean,
    allEvents: List<CollegeEvent>,
    allNotices: List<CollegeNotice>,
    auditLogs: List<AdminAuditLog>,
    isSyncingWithFirestore: Boolean,
    lastSyncTime: String,
    adminSubTab: Int,
    onAdminSubTabChange: (Int) -> Unit,
    onLogin: (String) -> Boolean,
    onLogout: () -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (CollegeEvent) -> Unit,
    onDeleteEvent: (CollegeEvent) -> Unit,
    onToggleEventPinned: (CollegeEvent) -> Unit,
    onToggleEventPublished: (CollegeEvent) -> Unit,
    onViewEventDetail: (CollegeEvent) -> Unit,
    onAddNotice: () -> Unit,
    onEditNotice: (CollegeNotice) -> Unit,
    onDeleteNotice: (CollegeNotice) -> Unit,
    onToggleNoticeImportant: (CollegeNotice) -> Unit,
    onViewNoticeDetail: (CollegeNotice) -> Unit,
    onSyncAllToFirestore: () -> Unit,
    onFetchFromFirestore: () -> Unit,
    onResetDefaults: () -> Unit,
    onTriggerTestNotification: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isAdminLoggedIn) {
        // Locked State: Show Admin Login Form
        AdminLockedCard(
            onLogin = onLogin,
            modifier = modifier
        )
    } else {
        // Authenticated State: Full Admin Management Dashboard
        AdminDashboardContent(
            allEvents = allEvents,
            allNotices = allNotices,
            auditLogs = auditLogs,
            isSyncingWithFirestore = isSyncingWithFirestore,
            lastSyncTime = lastSyncTime,
            adminSubTab = adminSubTab,
            onAdminSubTabChange = onAdminSubTabChange,
            onLogout = onLogout,
            onAddEvent = onAddEvent,
            onEditEvent = onEditEvent,
            onDeleteEvent = onDeleteEvent,
            onToggleEventPinned = onToggleEventPinned,
            onToggleEventPublished = onToggleEventPublished,
            onViewEventDetail = onViewEventDetail,
            onAddNotice = onAddNotice,
            onEditNotice = onEditNotice,
            onDeleteNotice = onDeleteNotice,
            onToggleNoticeImportant = onToggleNoticeImportant,
            onViewNoticeDetail = onViewNoticeDetail,
            onSyncAllToFirestore = onSyncAllToFirestore,
            onFetchFromFirestore = onFetchFromFirestore,
            onResetDefaults = onResetDefaults,
            onTriggerTestNotification = onTriggerTestNotification,
            modifier = modifier
        )
    }
}

/**
 * Gatekeeper view when not authenticated as admin.
 */
@Composable
private fun AdminLockedCard(
    onLogin: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var passcode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))

            // Icon & Title
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CollegeNavy.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Admin Gate",
                    tint = CollegeNavy,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Admin Portal Authentication",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = CollegeNavy
            )

            Text(
                text = "Shree Medha Degree College (SMDC)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF718096),
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_login_auth_card"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Sign in to manage academic calendar events, official notices, and sync updates directly with the cloud Firestore database.",
                        color = Color(0xFF4A5568),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = passcode,
                        onValueChange = {
                            passcode = it
                            errorText = null
                        },
                        label = { Text("Admin Passcode") },
                        placeholder = { Text("e.g. admin123") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = CollegeNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = Color(0xFF718096),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = errorText != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_passcode_input_field")
                    )

                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorText ?: "",
                            color = Color(0xFFE53935),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Fill helper
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .clickable {
                                passcode = "admin123"
                                errorText = null
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "💡 Default Passcode: admin123 (Tap to auto-fill)",
                            color = Color(0xFF334155),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (passcode.isBlank()) {
                                errorText = "Please enter administrator passcode."
                            } else {
                                val success = onLogin(passcode)
                                if (!success) {
                                    errorText = "Invalid Passcode. Use 'admin123'."
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Authenticate as Admin",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Admin capabilities card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ADMINISTRATOR PRIVILEGES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        letterSpacing = 0.8.sp
                    )
                    AdminFeatureRow(text = "Add, edit, and delete academic events & holidays")
                    AdminFeatureRow(text = "Publish and manage student notices and circulars")
                    AdminFeatureRow(text = "Real-time bi-directional Firebase Firestore cloud synchronization")
                    AdminFeatureRow(text = "Pin priority events & mark urgent notices")
                }
            }
        }
    }
}

@Composable
private fun AdminFeatureRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF10B981),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            lineHeight = 16.sp
        )
    }
}

/**
 * Main Authenticated Admin Dashboard Screen
 */
@Composable
private fun AdminDashboardContent(
    allEvents: List<CollegeEvent>,
    allNotices: List<CollegeNotice>,
    auditLogs: List<AdminAuditLog>,
    isSyncingWithFirestore: Boolean,
    lastSyncTime: String,
    adminSubTab: Int,
    onAdminSubTabChange: (Int) -> Unit,
    onLogout: () -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (CollegeEvent) -> Unit,
    onDeleteEvent: (CollegeEvent) -> Unit,
    onToggleEventPinned: (CollegeEvent) -> Unit,
    onToggleEventPublished: (CollegeEvent) -> Unit,
    onViewEventDetail: (CollegeEvent) -> Unit,
    onAddNotice: () -> Unit,
    onEditNotice: (CollegeNotice) -> Unit,
    onDeleteNotice: (CollegeNotice) -> Unit,
    onToggleNoticeImportant: (CollegeNotice) -> Unit,
    onViewNoticeDetail: (CollegeNotice) -> Unit,
    onSyncAllToFirestore: () -> Unit,
    onFetchFromFirestore: () -> Unit,
    onResetDefaults: () -> Unit,
    onTriggerTestNotification: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var eventToDelete by remember { mutableStateOf<CollegeEvent?>(null) }
    var noticeToDelete by remember { mutableStateOf<CollegeNotice?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    // Search and filter states
    var eventSearchQuery by remember { mutableStateOf("") }
    var selectedEventCategory by remember { mutableStateOf<EventCategory?>(null) }
    var noticeSearchQuery by remember { mutableStateOf("") }
    var selectedNoticeCategory by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 80.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Admin Status & Profile Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8F5E9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Admin Dashboard",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CollegeNavy
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Online (Full Privileges)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF10B981)
                                    )
                                }
                            }
                        }

                        // Logout Button
                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                            modifier = Modifier.testTag("admin_logout_button")
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "Log Out", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Logout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F5F9))

                    // Firestore Cloud Sync Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Cloud Status",
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Firestore Cloud Database",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = lastSyncTime,
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Sync / Push Button
                            Button(
                                onClick = onSyncAllToFirestore,
                                enabled = !isSyncingWithFirestore,
                                colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("admin_sync_all_button")
                            ) {
                                if (isSyncingWithFirestore) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sync All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Fetch Button
                            OutlinedButton(
                                onClick = onFetchFromFirestore,
                                enabled = !isSyncingWithFirestore,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("admin_pull_cloud_button")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(14.dp), tint = CollegeNavy)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Pull Cloud", fontSize = 11.sp, color = CollegeNavy, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Metrics / Stat Cards
        item {
            val holidayCount = allEvents.count { it.category == EventCategory.HOLIDAY }
            val examCount = allEvents.count { it.category == EventCategory.INTERNAL_ASSESSMENT }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    title = "Total Events",
                    value = "${allEvents.size}",
                    color = CollegeNavy,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Holidays",
                    value = "$holidayCount",
                    color = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Exams",
                    value = "$examCount",
                    color = Color(0xFFE53935),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    title = "Notices",
                    value = "${allNotices.size}",
                    color = Color(0xFF2563EB),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Sub-Navigation Tabs: Events | Notices | Cloud Activity
        item {
            TabRow(
                selectedTabIndex = adminSubTab,
                containerColor = Color.White,
                contentColor = CollegeNavy,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("admin_sub_tabs")
            ) {
                Tab(
                    selected = adminSubTab == 0,
                    onClick = { onAdminSubTabChange(0) },
                    text = { Text("Events (${allEvents.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = adminSubTab == 1,
                    onClick = { onAdminSubTabChange(1) },
                    text = { Text("Notices (${allNotices.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = adminSubTab == 2,
                    onClick = { onAdminSubTabChange(2) },
                    text = { Text("Cloud & Logs", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }
        }

        // 4. Content Based on Selected Sub-Tab
        when (adminSubTab) {
            0 -> {
                // ==================== EVENTS MANAGEMENT ====================
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MANAGE ACADEMIC EVENTS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CollegeNavy,
                            letterSpacing = 0.5.sp
                        )

                        Button(
                            onClick = onAddEvent,
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_add_event_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Event", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Search & Filter
                item {
                    OutlinedTextField(
                        value = eventSearchQuery,
                        onValueChange = { eventSearchQuery = it },
                        placeholder = { Text("Search events by title or location...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_event_search_field")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val isSelected = selectedEventCategory == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) CollegeNavy else Color.White)
                                    .clickable { selectedEventCategory = null }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "All Categories",
                                    color = if (isSelected) Color.White else CollegeNavy,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        items(EventCategory.values()) { cat ->
                            val isSelected = selectedEventCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) cat.getColor() else Color.White)
                                    .clickable { selectedEventCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.displayName,
                                    color = if (isSelected) Color.White else cat.getColor(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                val filteredEvents = allEvents.filter { event ->
                    val matchesSearch = eventSearchQuery.isBlank() ||
                            event.title.contains(eventSearchQuery, ignoreCase = true) ||
                            event.location.contains(eventSearchQuery, ignoreCase = true) ||
                            event.description.contains(eventSearchQuery, ignoreCase = true)
                    val matchesCat = selectedEventCategory == null || event.category == selectedEventCategory
                    matchesSearch && matchesCat
                }

                if (filteredEvents.isEmpty()) {
                    item {
                        AdminEmptyStateCard(message = "No events matching the search or category filter.")
                    }
                } else {
                    items(filteredEvents, key = { it.id }) { event ->
                        AdminEventItemCard(
                            event = event,
                            onEdit = { onEditEvent(event) },
                            onDelete = { eventToDelete = event },
                            onTogglePinned = { onToggleEventPinned(event) },
                            onTogglePublished = { onToggleEventPublished(event) },
                            onViewDetail = { onViewEventDetail(event) }
                        )
                    }
                }
            }

            1 -> {
                // ==================== NOTICES MANAGEMENT ====================
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MANAGE OFFICIAL NOTICES",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CollegeNavy,
                            letterSpacing = 0.5.sp
                        )

                        Button(
                            onClick = onAddNotice,
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_add_notice_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Post Notice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Notice Search
                item {
                    OutlinedTextField(
                        value = noticeSearchQuery,
                        onValueChange = { noticeSearchQuery = it },
                        placeholder = { Text("Search notices by title, category, content...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notice_search_field")
                    )
                }

                val filteredNotices = allNotices.filter { notice ->
                    noticeSearchQuery.isBlank() ||
                            notice.title.contains(noticeSearchQuery, ignoreCase = true) ||
                            notice.category.contains(noticeSearchQuery, ignoreCase = true) ||
                            notice.summary.contains(noticeSearchQuery, ignoreCase = true) ||
                            notice.content.contains(noticeSearchQuery, ignoreCase = true)
                }

                if (filteredNotices.isEmpty()) {
                    item {
                        AdminEmptyStateCard(message = "No notices matching search query.")
                    }
                } else {
                    items(filteredNotices, key = { it.id }) { notice ->
                        AdminNoticeItemCard(
                            notice = notice,
                            onEdit = { onEditNotice(notice) },
                            onDelete = { noticeToDelete = notice },
                            onToggleImportant = { onToggleNoticeImportant(notice) },
                            onViewDetail = { onViewNoticeDetail(notice) }
                        )
                    }
                }
            }

            2 -> {
                // ==================== CLOUD SYNC & AUDIT LOGS ====================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "CLOUD FIRESTORE INTEGRATION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CollegeNavy,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "All changes made by administrators are automatically recorded in the local Room database and synced to Firestore cloud collections ('events' and 'notices').",
                                fontSize = 12.sp,
                                color = Color(0xFF4A5568),
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onSyncAllToFirestore,
                                    enabled = !isSyncingWithFirestore,
                                    colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Push to Cloud", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = onFetchFromFirestore,
                                    enabled = !isSyncingWithFirestore,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = CollegeNavy)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pull from Cloud", fontSize = 12.sp, color = CollegeNavy, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Reset Session Calendar Button
                            OutlinedButton(
                                onClick = { showResetConfirmDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD97706)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_reset_defaults_btn")
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFD97706))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore Standard 2026-2027 Calendar", fontSize = 12.sp, color = Color(0xFFD97706), fontWeight = FontWeight.SemiBold)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(14.dp))

                            // Push Notification Simulator
                            Text(
                                text = "PUSH NOTIFICATIONS & BADGE SIMULATOR",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CollegeNavy,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Test sending real Android system push notifications and triggering in-app 'NEW POST' and 'NEW' item badges.",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                lineHeight = 15.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onTriggerTestNotification("notice") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test Notice Push", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onTriggerTestNotification("event") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test Event Push", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "ADMINISTRATIVE AUDIT LOG",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CollegeNavy,
                        letterSpacing = 0.5.sp
                    )
                }

                if (auditLogs.isEmpty()) {
                    item {
                        AdminEmptyStateCard(message = "No audit log entries yet.")
                    }
                } else {
                    items(auditLogs, key = { it.id }) { log ->
                        AdminAuditLogCard(log = log)
                    }
                }
            }
        }
    }

    // Delete Event Confirmation Dialog
    if (eventToDelete != null) {
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFE53935)) },
            title = { Text("Delete Event from Database?") },
            text = {
                Text(
                    "Are you sure you want to permanently remove '${eventToDelete?.title}'? This action will delete it from both the local database and Cloud Firestore.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        eventToDelete?.let { onDeleteEvent(it) }
                        eventToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Delete Event", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { eventToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Notice Confirmation Dialog
    if (noticeToDelete != null) {
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFE53935)) },
            title = { Text("Delete Notice from Database?") },
            text = {
                Text(
                    "Are you sure you want to permanently remove the notice '${noticeToDelete?.title}'? This will delete it from both the local database and Cloud Firestore.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        noticeToDelete?.let { onDeleteNotice(it) }
                        noticeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Delete Notice", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { noticeToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset Defaults Confirmation Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = { Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color(0xFFD97706)) },
            title = { Text("Reset to Canonical 2026-2027 Calendar?") },
            text = {
                Text(
                    "This will restore all default academic events (Commencement, Induction Week, Olympics, Savishkar, IAT-1, VIVWAAN, Dandiya, IAT-2) and official notices for Shree Medha Degree College.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDefaults()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                ) {
                    Text("Restore Calendar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Metric stat counter card.
 */
@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Event card for Admin management view with direct Edit, Delete, Pin, and View controls.
 */
@Composable
private fun AdminEventItemCard(
    event: CollegeEvent,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTogglePinned: () -> Unit,
    onTogglePublished: () -> Unit,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_event_item_${event.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category Badge + Pinned / Publish indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(event.category.getColor().copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = event.category.displayName,
                        color = event.category.getColor(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (event.isPinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CollegeGold.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("PINNED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    if (!event.isPublished) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE2E8F0))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("DRAFT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = event.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CollegeNavy
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Date & Time
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${event.displayDate} • ${event.startTime}",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            // Venue
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = event.location,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Secondary actions: Details & Pin
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onViewDetail,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = CollegeNavy)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View", fontSize = 11.sp, color = CollegeNavy, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = onTogglePinned,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (event.isPinned) CollegeGold else Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (event.isPinned) "Unpin" else "Pin",
                            fontSize = 11.sp,
                            color = if (event.isPinned) Color(0xFFB45309) else Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Primary actions: Edit & Delete
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_edit_event_${event.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = CollegeNavy)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 11.sp, color = CollegeNavy, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_delete_event_${event.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFDC2626))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Notice card for Admin management view with direct Edit, Delete, Priority, and View controls.
 */
@Composable
private fun AdminNoticeItemCard(
    notice: CollegeNotice,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleImportant: () -> Unit,
    onViewDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_notice_item_${notice.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Category Badge + Priority Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CollegeNavy.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = notice.category,
                        color = CollegeNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (notice.isImportant) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFEE2E2))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("URGENT / PRIORITY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = notice.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CollegeNavy
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Date
            Text(
                text = "Posted: ${notice.datePosted}",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Summary
            Text(
                text = notice.summary,
                fontSize = 12.sp,
                color = Color(0xFF4A5568),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Secondary actions: Details & Priority Toggle
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onViewDetail,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = CollegeNavy)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Read", fontSize = 11.sp, color = CollegeNavy, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = onToggleImportant,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            Icons.Default.NotificationImportant,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (notice.isImportant) Color(0xFFDC2626) else Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (notice.isImportant) "Unmark Urgent" else "Mark Urgent",
                            fontSize = 11.sp,
                            color = if (notice.isImportant) Color(0xFFDC2626) else Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Primary actions: Edit & Delete
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_edit_notice_${notice.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = CollegeNavy)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 11.sp, color = CollegeNavy, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_delete_notice_${notice.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFDC2626))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Audit log entry card.
 */
@Composable
private fun AdminAuditLogCard(log: AdminAuditLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (log.isSuccess) Color(0xFF10B981) else Color(0xFFE53935))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = log.action,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = log.detail,
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = log.timestamp,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AdminEmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = message, fontSize = 12.sp, color = Color(0xFF64748B))
        }
    }
}
