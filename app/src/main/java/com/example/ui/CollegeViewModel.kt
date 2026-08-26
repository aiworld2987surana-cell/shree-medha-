package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CollegeEvent
import com.example.data.CollegeNotice
import com.example.data.CollegeRepository
import com.example.data.EventCategory
import com.example.data.FirebaseManager
import com.example.util.NotificationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AdminAuditLog(
    val id: Long = System.currentTimeMillis(),
    val action: String,
    val detail: String,
    val timestamp: String = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()),
    val isSuccess: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class CollegeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = CollegeRepository(db.eventDao(), db.noticeDao())
    private val firebaseManager = FirebaseManager.getInstance()

    // Selected Tab: 0 = Calendar, 1 = Events, 2 = Notices, 3 = Admin Dashboard
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Unread / New Badge Counters for Navigation Bar & Cards
    private val _unreadEventsCount = MutableStateFlow(0)
    val unreadEventsCount: StateFlow<Int> = _unreadEventsCount.asStateFlow()

    private val _unreadNoticesCount = MutableStateFlow(0)
    val unreadNoticesCount: StateFlow<Int> = _unreadNoticesCount.asStateFlow()

    private val _recentNewEventIds = MutableStateFlow<Set<Int>>(emptySet())
    val recentNewEventIds: StateFlow<Set<Int>> = _recentNewEventIds.asStateFlow()

    private val _recentNewNoticeIds = MutableStateFlow<Set<Int>>(emptySet())
    val recentNewNoticeIds: StateFlow<Set<Int>> = _recentNewNoticeIds.asStateFlow()

    // In-App Push Notification Banner
    private val _inAppNotification = MutableStateFlow<String?>(null)
    val inAppNotification: StateFlow<String?> = _inAppNotification.asStateFlow()

    // Selected Date in Calendar (YYYY-MM-DD format) - Initialized to July 15, 2026
    private val _selectedDate = MutableStateFlow("2026-07-15")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Active Display Month and Year (Academic Session: July 2026 to November 2026)
    private val _selectedYear = MutableStateFlow(2026)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(7) // 1..12 (7 = July)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    // Search and Category Filters for Student View
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<EventCategory?>(null)
    val selectedCategoryFilter: StateFlow<EventCategory?> = _selectedCategoryFilter.asStateFlow()

    // Admin Auth State
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    // Admin Dashboard Internal Tab: 0 = Events Management, 1 = Notices Management, 2 = Firestore Cloud & Logs
    private val _adminSubTab = MutableStateFlow(0)
    val adminSubTab: StateFlow<Int> = _adminSubTab.asStateFlow()

    private val _adminEventsSearch = MutableStateFlow("")
    val adminEventsSearch: StateFlow<String> = _adminEventsSearch.asStateFlow()

    private val _adminEventsCategoryFilter = MutableStateFlow<EventCategory?>(null)
    val adminEventsCategoryFilter: StateFlow<EventCategory?> = _adminEventsCategoryFilter.asStateFlow()

    private val _adminNoticesSearch = MutableStateFlow("")
    val adminNoticesSearch: StateFlow<String> = _adminNoticesSearch.asStateFlow()

    private val _adminNoticesCategoryFilter = MutableStateFlow<String?>(null)
    val adminNoticesCategoryFilter: StateFlow<String?> = _adminNoticesCategoryFilter.asStateFlow()

    // Cloud Firestore Sync States
    private val _isSyncingWithFirestore = MutableStateFlow(false)
    val isSyncingWithFirestore: StateFlow<Boolean> = _isSyncingWithFirestore.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("Ready to sync")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<AdminAuditLog>>(listOf(
        AdminAuditLog(action = "System Ready", detail = "Local Room DB & Firestore manager initialized", isSuccess = true)
    ))
    val adminAuditLogs: StateFlow<List<AdminAuditLog>> = _adminAuditLogs.asStateFlow()

    // Dialog & UI States
    private val _showAdminLoginDialog = MutableStateFlow(false)
    val showAdminLoginDialog: StateFlow<Boolean> = _showAdminLoginDialog.asStateFlow()

    private val _showAdminMenuDialog = MutableStateFlow(false)
    val showAdminMenuDialog: StateFlow<Boolean> = _showAdminMenuDialog.asStateFlow()

    private val _showAddEventDialog = MutableStateFlow(false)
    val showAddEventDialog: StateFlow<Boolean> = _showAddEventDialog.asStateFlow()

    private val _showAddNoticeDialog = MutableStateFlow(false)
    val showAddNoticeDialog: StateFlow<Boolean> = _showAddNoticeDialog.asStateFlow()

    private val _editingEvent = MutableStateFlow<CollegeEvent?>(null)
    val editingEvent: StateFlow<CollegeEvent?> = _editingEvent.asStateFlow()

    private val _editingNotice = MutableStateFlow<CollegeNotice?>(null)
    val editingNotice: StateFlow<CollegeNotice?> = _editingNotice.asStateFlow()

    private val _selectedEventDetail = MutableStateFlow<CollegeEvent?>(null)
    val selectedEventDetail: StateFlow<CollegeEvent?> = _selectedEventDetail.asStateFlow()

    private val _selectedNoticeDetail = MutableStateFlow<CollegeNotice?>(null)
    val selectedNoticeDetail: StateFlow<CollegeNotice?> = _selectedNoticeDetail.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // All Events Flow
    val allEvents: StateFlow<List<CollegeEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Notices Flow
    val allNotices: StateFlow<List<CollegeNotice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Month events flow (used for rendering calendar dots and active badges)
    val currentMonthEvents: StateFlow<List<CollegeEvent>> = combine(allEvents, _selectedYear, _selectedMonth) { events, year, month ->
        val prefix = String.format(Locale.US, "%04d-%02d", year, month)
        events.filter { event ->
            event.startDate.startsWith(prefix) ||
            event.endDate.startsWith(prefix) ||
            event.date.startsWith(prefix) ||
            (event.startDate <= "$prefix-31" && event.endDate >= "$prefix-01")
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Events for currently selected date (checks date range: selectedDate >= startDate && selectedDate <= endDate)
    val selectedDateEvents: StateFlow<List<CollegeEvent>> = combine(allEvents, _selectedDate) { events, date ->
        events.filter { it.matchesDate(date) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered notices flow for Student Tab
    val notices: StateFlow<List<CollegeNotice>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) repository.allNotices else repository.searchNotices(query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            NotificationHelper.initNotificationChannel(getApplication())
        }
    }

    private fun addAuditLog(action: String, detail: String, isSuccess: Boolean = true) {
        val newLog = AdminAuditLog(action = action, detail = detail, isSuccess = isSuccess)
        _adminAuditLogs.value = listOf(newLog) + _adminAuditLogs.value.take(49)
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
        if (tabIndex == 1) {
            _unreadEventsCount.value = 0
        } else if (tabIndex == 2) {
            _unreadNoticesCount.value = 0
        }
    }

    fun clearInAppNotification() {
        _inAppNotification.value = null
    }

    fun setAdminSubTab(subTabIndex: Int) {
        _adminSubTab.value = subTabIndex
    }

    fun setAdminEventsSearch(query: String) {
        _adminEventsSearch.value = query
    }

    fun setAdminEventsCategoryFilter(category: EventCategory?) {
        _adminEventsCategoryFilter.value = category
    }

    fun setAdminNoticesSearch(query: String) {
        _adminNoticesSearch.value = query
    }

    fun setAdminNoticesCategoryFilter(category: String?) {
        _adminNoticesCategoryFilter.value = category
    }

    fun selectDate(dateString: String) {
        _selectedDate.value = dateString
        try {
            val parts = dateString.split("-")
            if (parts.size == 3) {
                _selectedYear.value = parts[0].toInt()
                _selectedMonth.value = parts[1].toInt()
            }
        } catch (_: Exception) {}
    }

    fun navigateMonth(delta: Int) {
        var newMonth = _selectedMonth.value + delta
        var newYear = _selectedYear.value
        if (newMonth > 12) {
            newMonth = 1
            newYear++
        } else if (newMonth < 1) {
            newMonth = 12
            newYear--
        }
        _selectedMonth.value = newMonth
        _selectedYear.value = newYear

        val newDateStr = String.format(Locale.US, "%04d-%02d-01", newYear, newMonth)
        _selectedDate.value = newDateStr
    }

    fun jumpToMonth(year: Int, month: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
        val newDateStr = String.format(Locale.US, "%04d-%02d-01", year, month)
        _selectedDate.value = newDateStr
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: EventCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun toggleAdminLoginDialog(show: Boolean) {
        _showAdminLoginDialog.value = show
    }

    fun toggleAdminMenuDialog(show: Boolean) {
        _showAdminMenuDialog.value = show
    }

    fun loginAdmin(passcode: String): Boolean {
        if (passcode == "admin123" || passcode.equals("admin", ignoreCase = true) || passcode == "1234") {
            _isAdminLoggedIn.value = true
            _showAdminLoginDialog.value = false
            _userMessage.value = "Admin authentication successful!"
            addAuditLog("Admin Login", "Authenticated with administrator passcode")
            return true
        } else {
            _userMessage.value = "Invalid Admin Passcode!"
            addAuditLog("Login Failed", "Incorrect passcode attempt", isSuccess = false)
            return false
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
        _userMessage.value = "Logged out from Admin mode."
        addAuditLog("Admin Logout", "Session ended by administrator")
    }

    fun openAddEventDialog(event: CollegeEvent? = null) {
        _editingEvent.value = event
        _showAddEventDialog.value = true
    }

    fun closeAddEventDialog() {
        _showAddEventDialog.value = false
        _editingEvent.value = null
    }

    fun openAddNoticeDialog(notice: CollegeNotice? = null) {
        _editingNotice.value = notice
        _showAddNoticeDialog.value = true
    }

    fun closeAddNoticeDialog() {
        _showAddNoticeDialog.value = false
        _editingNotice.value = null
    }

    fun showEventDetail(event: CollegeEvent?) {
        _selectedEventDetail.value = event
    }

    fun showNoticeDetail(notice: CollegeNotice?) {
        _selectedNoticeDetail.value = notice
    }

    /**
     * Add or Edit an event, with instant persistence to Room, Firestore sync, and Push Notification trigger.
     */
    fun saveEvent(
        title: String,
        category: EventCategory,
        startDate: String,
        endDate: String,
        displayDate: String,
        startTime: String,
        endTime: String,
        location: String,
        description: String,
        imageResName: String? = null,
        isPublished: Boolean = true
    ) {
        viewModelScope.launch {
            val currentEditing = _editingEvent.value
            val sDate = startDate.trim()
            val eDate = if (endDate.isNotBlank()) endDate.trim() else sDate
            val dispDate = if (displayDate.isNotBlank()) displayDate else formatDisplayDateRange(sDate, eDate)

            val eventToSave = CollegeEvent(
                id = currentEditing?.id ?: 0,
                eventCode = currentEditing?.eventCode ?: "smdc-${System.currentTimeMillis() % 100000}",
                title = title.trim(),
                category = category,
                startDate = sDate,
                endDate = eDate,
                date = sDate,
                displayDate = dispDate,
                startTime = startTime.ifBlank { "09:30 AM" },
                endTime = endTime.ifBlank { "04:30 PM" },
                location = location.ifBlank { "SMDC Campus" },
                description = description,
                imageResName = imageResName ?: currentEditing?.imageResName ?: "img_campus_banner_1786519479544",
                isPinned = currentEditing?.isPinned ?: false,
                isPublished = isPublished
            )

            val isNew = currentEditing == null
            val finalId: Int

            if (!isNew) {
                repository.updateEvent(eventToSave)
                finalId = eventToSave.id
                _userMessage.value = "Event '${eventToSave.title}' updated!"
                addAuditLog("Update Event", "Modified '${eventToSave.title}'")
            } else {
                val insertedId = repository.insertEvent(eventToSave)
                finalId = insertedId.toInt()
                _userMessage.value = "New event '${eventToSave.title}' added!"
                addAuditLog("Create Event", "Added '${eventToSave.title}'")

                // Update unread count & recent IDs
                _unreadEventsCount.value += 1
                _recentNewEventIds.value = _recentNewEventIds.value + finalId
                _inAppNotification.value = "📅 New Event: ${eventToSave.title} added!"

                // Dispatch System Push Notification
                val populatedEvent = eventToSave.copy(id = finalId)
                NotificationHelper.sendEventNotification(getApplication(), populatedEvent)
            }

            // Sync to Firestore
            val eventForFirestore = eventToSave.copy(id = finalId)
            firebaseManager.saveEvent(eventForFirestore) { success ->
                if (success) {
                    addAuditLog("Firestore Sync", "Event '${eventForFirestore.title}' saved in Firestore collection 'events'")
                }
            }

            _selectedDate.value = sDate
            closeAddEventDialog()
        }
    }

    /**
     * Delete an event from Room DB and Firestore.
     */
    fun deleteEvent(event: CollegeEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            _recentNewEventIds.value = _recentNewEventIds.value - event.id
            _userMessage.value = "Event '${event.title}' deleted."
            addAuditLog("Delete Event", "Deleted '${event.title}' (ID: ${event.id})")

            // Delete from Firestore
            firebaseManager.deleteEvent(event.id, event.eventCode) { success ->
                if (success) {
                    addAuditLog("Firestore Sync", "Event '${event.title}' removed from Firestore")
                }
            }

            if (_selectedEventDetail.value?.id == event.id) {
                _selectedEventDetail.value = null
            }
        }
    }

    /**
     * Toggle event pinned status in both Room and Firestore.
     */
    fun toggleEventPinned(event: CollegeEvent) {
        viewModelScope.launch {
            val updated = event.copy(isPinned = !event.isPinned)
            repository.updateEvent(updated)
            firebaseManager.saveEvent(updated) { success ->
                if (success) {
                    addAuditLog("Firestore Pin", "'${updated.title}' pinned=${updated.isPinned}")
                }
            }
            _userMessage.value = if (updated.isPinned) "'${event.title}' pinned to top" else "Unpinned"
        }
    }

    /**
     * Toggle event published status in both Room and Firestore.
     */
    fun toggleEventPublished(event: CollegeEvent) {
        viewModelScope.launch {
            val updated = event.copy(isPublished = !event.isPublished)
            repository.updateEvent(updated)
            firebaseManager.saveEvent(updated) { success ->
                if (success) {
                    addAuditLog("Firestore Publish", "'${updated.title}' published=${updated.isPublished}")
                }
            }
            _userMessage.value = if (updated.isPublished) "Published '${event.title}'" else "Unpublished '${event.title}'"
        }
    }

    /**
     * Add or Edit a notice, with instant persistence to Room, Firestore sync, and Push Notification trigger.
     */
    fun saveNotice(
        title: String,
        category: String,
        datePosted: String,
        summary: String,
        content: String,
        isImportant: Boolean,
        attachmentName: String?
    ) {
        viewModelScope.launch {
            val currentEditing = _editingNotice.value
            val noticeToSave = CollegeNotice(
                id = currentEditing?.id ?: 0,
                title = title.trim(),
                category = category,
                datePosted = datePosted.ifBlank { SimpleDateFormat("dd MMMM yyyy", Locale.US).format(Date()) },
                summary = summary.trim(),
                content = content.trim(),
                isImportant = isImportant,
                attachmentName = attachmentName
            )

            val isNew = currentEditing == null
            val finalId: Int

            if (!isNew) {
                repository.updateNotice(noticeToSave)
                finalId = noticeToSave.id
                _userMessage.value = "Notice updated!"
                addAuditLog("Update Notice", "Modified '${noticeToSave.title}'")
            } else {
                val insertedId = repository.insertNotice(noticeToSave)
                finalId = insertedId.toInt()
                _userMessage.value = "New notice posted!"
                addAuditLog("Create Notice", "Posted '${noticeToSave.title}'")

                // Update unread count & recent notice IDs
                _unreadNoticesCount.value += 1
                _recentNewNoticeIds.value = _recentNewNoticeIds.value + finalId
                _inAppNotification.value = "🔔 New Notice: ${noticeToSave.title} published!"

                // Dispatch System Push Notification
                val populatedNotice = noticeToSave.copy(id = finalId)
                NotificationHelper.sendNoticeNotification(getApplication(), populatedNotice)
            }

            // Sync to Firestore
            val noticeForFirestore = noticeToSave.copy(id = finalId)
            firebaseManager.saveNotice(noticeForFirestore) { success ->
                if (success) {
                    addAuditLog("Firestore Sync", "Notice '${noticeForFirestore.title}' synced to Firestore collection 'notices'")
                }
            }

            closeAddNoticeDialog()
        }
    }

    /**
     * Delete a notice from Room DB and Firestore.
     */
    fun deleteNotice(notice: CollegeNotice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
            _recentNewNoticeIds.value = _recentNewNoticeIds.value - notice.id
            _userMessage.value = "Notice removed."
            addAuditLog("Delete Notice", "Deleted notice '${notice.title}' (ID: ${notice.id})")

            // Delete from Firestore
            firebaseManager.deleteNotice(notice.id) { success ->
                if (success) {
                    addAuditLog("Firestore Sync", "Notice '${notice.title}' removed from Firestore")
                }
            }

            if (_selectedNoticeDetail.value?.id == notice.id) {
                _selectedNoticeDetail.value = null
            }
        }
    }

    /**
     * Toggle notice important/urgent status in both Room and Firestore.
     */
    fun toggleNoticeImportant(notice: CollegeNotice) {
        viewModelScope.launch {
            val updated = notice.copy(isImportant = !notice.isImportant)
            repository.updateNotice(updated)
            firebaseManager.saveNotice(updated) { success ->
                if (success) {
                    addAuditLog("Firestore Notice Priority", "'${updated.title}' priority=${updated.isImportant}")
                }
            }
            _userMessage.value = if (updated.isImportant) "Marked as Urgent notice" else "Normal notice"
        }
    }

    /**
     * Trigger a demo test push notification.
     */
    fun triggerTestPushNotification(type: String = "notice") {
        if (type == "event") {
            val sampleEvent = CollegeEvent(
                id = 8888,
                title = "College Foundation Day Celebrations",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-09-25",
                endDate = "2026-09-25",
                date = "2026-09-25",
                displayDate = "25 September 2026",
                startTime = "10:00 AM",
                endTime = "03:30 PM",
                location = "Main Auditorium",
                description = "Annual Shree Medha Foundation Day with awards ceremony and cultural program."
            )
            _unreadEventsCount.value += 1
            _inAppNotification.value = "📅 Test Push: ${sampleEvent.title}"
            NotificationHelper.sendEventNotification(getApplication(), sampleEvent)
            _userMessage.value = "Test Event Notification Sent!"
            addAuditLog("Test Notification", "Triggered sample event push notification")
        } else {
            val sampleNotice = CollegeNotice(
                id = 9999,
                title = "Mid-Term Examination Schedule Released",
                category = "Examinations",
                datePosted = "Today",
                summary = "Detailed time-table for upcoming university internal assessments.",
                content = "The official timetable for Mid-Term Examination is now published on the notice board and student portal.",
                isImportant = true
            )
            _unreadNoticesCount.value += 1
            _inAppNotification.value = "🔔 Test Push: ${sampleNotice.title}"
            NotificationHelper.sendNoticeNotification(getApplication(), sampleNotice)
            _userMessage.value = "Test Notice Notification Sent!"
            addAuditLog("Test Notification", "Triggered sample notice push notification")
        }
    }

    /**
     * Push all local events and notices into Firestore in real-time.
     */
    fun syncAllToFirestore() {
        viewModelScope.launch {
            _isSyncingWithFirestore.value = true
            val eventsList = allEvents.value
            val noticesList = repository.allNotices.stateIn(viewModelScope).value

            firebaseManager.syncAllEventsToFirestore(eventsList) { eventsSuccess, eventCount ->
                firebaseManager.syncAllNoticesToFirestore(noticesList) { noticesSuccess, noticeCount ->
                    _isSyncingWithFirestore.value = false
                    val timeStr = SimpleDateFormat("hh:mm a, dd MMM", Locale.US).format(Date())
                    _lastSyncTime.value = "Synced $timeStr"
                    if (eventsSuccess && noticesSuccess) {
                        _userMessage.value = "Cloud Sync Success: $eventCount events & $noticeCount notices synced to Firestore!"
                        addAuditLog("Full Cloud Sync", "Pushed $eventCount events and $noticeCount notices to Firestore", isSuccess = true)
                    } else {
                        _userMessage.value = "Cloud Sync completed with local cache."
                        addAuditLog("Sync Completed", "Synced to cloud / cached locally", isSuccess = true)
                    }
                }
            }
        }
    }

    /**
     * Pull remote data from Firestore into local Room storage.
     */
    fun fetchFromFirestore() {
        viewModelScope.launch {
            _isSyncingWithFirestore.value = true
            firebaseManager.fetchEventsFromFirestore { remoteEvents ->
                if (!remoteEvents.isNullOrEmpty()) {
                    viewModelScope.launch {
                        repository.insertAllEvents(remoteEvents)
                        addAuditLog("Pull Events", "Fetched ${remoteEvents.size} events from Firestore")
                    }
                }
                firebaseManager.fetchNoticesFromFirestore { remoteNotices ->
                    _isSyncingWithFirestore.value = false
                    val timeStr = SimpleDateFormat("hh:mm a, dd MMM", Locale.US).format(Date())
                    _lastSyncTime.value = "Pulled $timeStr"
                    if (!remoteNotices.isNullOrEmpty()) {
                        viewModelScope.launch {
                            repository.insertAllNotices(remoteNotices)
                            addAuditLog("Pull Notices", "Fetched ${remoteNotices.size} notices from Firestore")
                            _userMessage.value = "Fetched updates from Firestore!"
                        }
                    } else {
                        _userMessage.value = "Firestore sync checked. Up to date!"
                    }
                }
            }
        }
    }

    /**
     * Reset database back to default session schedule.
     */
    fun resetDataToSessionDefaults() {
        viewModelScope.launch {
            repository.resetToDefaultData()
            _userMessage.value = "Reset to Shree Medha 2026-2027 canonical calendar."
            addAuditLog("Reset Database", "Restored standard 2026-2027 academic session data")
            syncAllToFirestore()
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    private fun formatDisplayDateRange(startDateStr: String, endDateStr: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val sDate = parser.parse(startDateStr)
            val eDate = parser.parse(endDateStr)
            val dayFormat = SimpleDateFormat("dd MMMM yyyy", Locale.US)
            if (sDate != null && eDate != null) {
                if (startDateStr == endDateStr) {
                    val fullFormat = SimpleDateFormat("dd MMMM yyyy (EEEE)", Locale.US)
                    fullFormat.format(sDate)
                } else {
                    "${SimpleDateFormat("dd MMMM", Locale.US).format(sDate)} – ${dayFormat.format(eDate)}"
                }
            } else {
                startDateStr
            }
        } catch (e: Exception) {
            startDateStr
        }
    }
}
