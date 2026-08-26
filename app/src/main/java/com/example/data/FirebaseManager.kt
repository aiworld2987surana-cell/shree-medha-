package com.example.data

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manager class to interact with Firebase Firestore for storing, retrieving, and syncing
 * college events and official notices in real-time.
 * Safely guards all Firestore operations so the application continues to operate smoothly
 * with offline Room persistence even if Firebase is unprovisioned or connecting.
 */
class FirebaseManager private constructor() {

    companion object {
        private const val TAG = "FirebaseManager"

        @Volatile
        private var INSTANCE: FirebaseManager? = null

        fun getInstance(): FirebaseManager {
            return INSTANCE ?: synchronized(this) {
                val instance = FirebaseManager()
                INSTANCE = instance
                instance
            }
        }
    }

    private fun getFirestoreSafe(): FirebaseFirestore? {
        return try {
            if (FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()) {
                FirebaseFirestore.getInstance()
            } else {
                null
            }
        } catch (e: Throwable) {
            try {
                FirebaseFirestore.getInstance()
            } catch (ex: Throwable) {
                Log.w(TAG, "Firestore is not currently initialized: ${ex.message}")
                null
            }
        }
    }

    private fun getEventsCollection(): CollectionReference? {
        return getFirestoreSafe()?.collection("events")
    }

    private fun getNoticesCollection(): CollectionReference? {
        return getFirestoreSafe()?.collection("notices")
    }

    // ==========================================
    // EVENTS FIRESTORE OPERATIONS
    // ==========================================

    /**
     * Observe real-time updates for all college events from Firestore.
     */
    fun getEventsFlow(): Flow<List<CollegeEvent>> {
        val collection = getEventsCollection() ?: return flowOf(emptyList())

        return callbackFlow {
            val listenerRegistration = collection
                .orderBy("startDate", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error listening to Firestore events updates", error)
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val eventsList = snapshot.documents.mapNotNull { doc ->
                            try {
                                val id = doc.getLong("id")?.toInt() ?: doc.id.hashCode()
                                val eventCode = doc.getString("eventCode") ?: ""
                                val title = doc.getString("title") ?: ""
                                val categoryStr = doc.getString("category") ?: EventCategory.COLLEGE_EVENT.name
                                val category = try {
                                    EventCategory.valueOf(categoryStr)
                                } catch (e: Exception) {
                                    EventCategory.COLLEGE_EVENT
                                }
                                val startDate = doc.getString("startDate") ?: doc.getString("date") ?: ""
                                val endDate = doc.getString("endDate") ?: startDate
                                val date = doc.getString("date") ?: startDate
                                val displayDate = doc.getString("displayDate") ?: date
                                val startTime = doc.getString("startTime") ?: "09:30 AM"
                                val endTime = doc.getString("endTime") ?: "04:30 PM"
                                val location = doc.getString("location") ?: "SMDC Campus"
                                val description = doc.getString("description") ?: ""
                                val imageResName = doc.getString("imageResName")
                                val isPinned = doc.getBoolean("isPinned") ?: false
                                val isPublished = doc.getBoolean("isPublished") ?: true

                                CollegeEvent(
                                    id = id,
                                    eventCode = eventCode,
                                    title = title,
                                    category = category,
                                    startDate = startDate,
                                    endDate = endDate,
                                    date = date,
                                    displayDate = displayDate,
                                    startTime = startTime,
                                    endTime = endTime,
                                    location = location,
                                    description = description,
                                    imageResName = imageResName,
                                    isPinned = isPinned,
                                    isPublished = isPublished
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing event document: ${doc.id}", e)
                                null
                            }
                        }
                        trySend(eventsList)
                    }
                }

            awaitClose {
                listenerRegistration.remove()
            }
        }
    }

    /**
     * Add or update an event in Firestore.
     */
    fun saveEvent(event: CollegeEvent, onComplete: (Boolean) -> Unit) {
        val collection = getEventsCollection()
        if (collection == null) {
            Log.w(TAG, "Cannot save event to Firestore: Firestore not initialized.")
            onComplete(false)
            return
        }

        val docId = if (event.id != 0) event.id.toString() else if (event.eventCode.isNotBlank()) event.eventCode else collection.document().id
        val eventData = hashMapOf(
            "id" to event.id,
            "eventCode" to event.eventCode,
            "title" to event.title,
            "category" to event.category.name,
            "startDate" to event.startDate,
            "endDate" to event.endDate,
            "date" to event.date,
            "displayDate" to event.displayDate,
            "startTime" to event.startTime,
            "endTime" to event.endTime,
            "location" to event.location,
            "description" to event.description,
            "imageResName" to event.imageResName,
            "isPinned" to event.isPinned,
            "isPublished" to event.isPublished,
            "lastUpdated" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        )

        collection.document(docId)
            .set(eventData, SetOptions.merge())
            .addOnSuccessListener {
                Log.d(TAG, "Event successfully saved to Firestore: $docId")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error saving event to Firestore", e)
                onComplete(false)
            }
    }

    /**
     * Delete an event from Firestore by ID or eventCode.
     */
    fun deleteEvent(eventId: Int, eventCode: String? = null, onComplete: (Boolean) -> Unit) {
        val collection = getEventsCollection()
        if (collection == null) {
            onComplete(false)
            return
        }

        val docId = if (eventId != 0) eventId.toString() else eventCode ?: ""
        if (docId.isBlank()) {
            onComplete(false)
            return
        }

        collection.document(docId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "Event successfully deleted from Firestore: $docId")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error deleting event from Firestore", e)
                onComplete(false)
            }
    }

    // ==========================================
    // NOTICES FIRESTORE OPERATIONS
    // ==========================================

    /**
     * Observe real-time updates for all college notices from Firestore.
     */
    fun getNoticesFlow(): Flow<List<CollegeNotice>> {
        val collection = getNoticesCollection() ?: return flowOf(emptyList())

        return callbackFlow {
            val listenerRegistration = collection
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "Error listening to Firestore notices updates", error)
                        close(error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val noticesList = snapshot.documents.mapNotNull { doc ->
                            try {
                                val id = doc.getLong("id")?.toInt() ?: doc.id.hashCode()
                                val title = doc.getString("title") ?: ""
                                val category = doc.getString("category") ?: "Circular"
                                val datePosted = doc.getString("datePosted") ?: "August 2026"
                                val summary = doc.getString("summary") ?: ""
                                val content = doc.getString("content") ?: ""
                                val isImportant = doc.getBoolean("isImportant") ?: false
                                val attachmentName = doc.getString("attachmentName")

                                CollegeNotice(
                                    id = id,
                                    title = title,
                                    category = category,
                                    datePosted = datePosted,
                                    summary = summary,
                                    content = content,
                                    isImportant = isImportant,
                                    attachmentName = attachmentName
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing notice document: ${doc.id}", e)
                                null
                            }
                        }
                        trySend(noticesList)
                    }
                }

            awaitClose {
                listenerRegistration.remove()
            }
        }
    }

    /**
     * Add or update a notice in Firestore.
     */
    fun saveNotice(notice: CollegeNotice, onComplete: (Boolean) -> Unit) {
        val collection = getNoticesCollection()
        if (collection == null) {
            Log.w(TAG, "Cannot save notice: Firestore not initialized.")
            onComplete(false)
            return
        }

        val docId = if (notice.id != 0) notice.id.toString() else collection.document().id
        val noticeData = hashMapOf(
            "id" to notice.id,
            "title" to notice.title,
            "category" to notice.category,
            "datePosted" to notice.datePosted,
            "summary" to notice.summary,
            "content" to notice.content,
            "isImportant" to notice.isImportant,
            "attachmentName" to notice.attachmentName,
            "lastUpdated" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        )

        collection.document(docId)
            .set(noticeData, SetOptions.merge())
            .addOnSuccessListener {
                Log.d(TAG, "Notice successfully saved to Firestore: $docId")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error saving notice to Firestore", e)
                onComplete(false)
            }
    }

    /**
     * Delete a notice from Firestore by ID.
     */
    fun deleteNotice(noticeId: Int, onComplete: (Boolean) -> Unit) {
        val collection = getNoticesCollection()
        if (collection == null) {
            onComplete(false)
            return
        }

        val docId = noticeId.toString()
        collection.document(docId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "Notice successfully deleted from Firestore: $docId")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error deleting notice from Firestore", e)
                onComplete(false)
            }
    }

    // ==========================================
    // BATCH SYNC OPERATIONS
    // ==========================================

    /**
     * Push all local events to Firestore in a batch.
     */
    fun syncAllEventsToFirestore(events: List<CollegeEvent>, onComplete: (Boolean, Int) -> Unit) {
        val db = getFirestoreSafe()
        val collection = getEventsCollection()
        if (db == null || collection == null) {
            Log.w(TAG, "Sync events skipped: Firestore not connected.")
            onComplete(false, 0)
            return
        }

        if (events.isEmpty()) {
            onComplete(true, 0)
            return
        }

        val batch = db.batch()
        events.forEach { event ->
            val docId = if (event.id != 0) event.id.toString() else event.eventCode
            val docRef = collection.document(docId)
            val data = hashMapOf(
                "id" to event.id,
                "eventCode" to event.eventCode,
                "title" to event.title,
                "category" to event.category.name,
                "startDate" to event.startDate,
                "endDate" to event.endDate,
                "date" to event.date,
                "displayDate" to event.displayDate,
                "startTime" to event.startTime,
                "endTime" to event.endTime,
                "location" to event.location,
                "description" to event.description,
                "imageResName" to event.imageResName,
                "isPinned" to event.isPinned,
                "isPublished" to event.isPublished,
                "lastUpdated" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            )
            batch.set(docRef, data, SetOptions.merge())
        }

        batch.commit()
            .addOnSuccessListener {
                Log.d(TAG, "Batch synced ${events.size} events to Firestore successfully.")
                onComplete(true, events.size)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Batch sync events failed", e)
                onComplete(false, 0)
            }
    }

    /**
     * Push all local notices to Firestore in a batch.
     */
    fun syncAllNoticesToFirestore(notices: List<CollegeNotice>, onComplete: (Boolean, Int) -> Unit) {
        val db = getFirestoreSafe()
        val collection = getNoticesCollection()
        if (db == null || collection == null) {
            Log.w(TAG, "Sync notices skipped: Firestore not connected.")
            onComplete(false, 0)
            return
        }

        if (notices.isEmpty()) {
            onComplete(true, 0)
            return
        }

        val batch = db.batch()
        notices.forEach { notice ->
            val docId = notice.id.toString()
            val docRef = collection.document(docId)
            val data = hashMapOf(
                "id" to notice.id,
                "title" to notice.title,
                "category" to notice.category,
                "datePosted" to notice.datePosted,
                "summary" to notice.summary,
                "content" to notice.content,
                "isImportant" to notice.isImportant,
                "attachmentName" to notice.attachmentName,
                "lastUpdated" to SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            )
            batch.set(docRef, data, SetOptions.merge())
        }

        batch.commit()
            .addOnSuccessListener {
                Log.d(TAG, "Batch synced ${notices.size} notices to Firestore successfully.")
                onComplete(true, notices.size)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Batch sync notices failed", e)
                onComplete(false, 0)
            }
    }

    /**
     * Fetch events one-time from Firestore.
     */
    fun fetchEventsFromFirestore(onResult: (List<CollegeEvent>?) -> Unit) {
        val collection = getEventsCollection()
        if (collection == null) {
            onResult(null)
            return
        }

        collection.get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        val id = doc.getLong("id")?.toInt() ?: doc.id.hashCode()
                        val eventCode = doc.getString("eventCode") ?: ""
                        val title = doc.getString("title") ?: ""
                        val categoryStr = doc.getString("category") ?: EventCategory.COLLEGE_EVENT.name
                        val category = try {
                            EventCategory.valueOf(categoryStr)
                        } catch (e: Exception) {
                            EventCategory.COLLEGE_EVENT
                        }
                        val startDate = doc.getString("startDate") ?: doc.getString("date") ?: ""
                        val endDate = doc.getString("endDate") ?: startDate
                        val date = doc.getString("date") ?: startDate
                        val displayDate = doc.getString("displayDate") ?: date
                        val startTime = doc.getString("startTime") ?: "09:30 AM"
                        val endTime = doc.getString("endTime") ?: "04:30 PM"
                        val location = doc.getString("location") ?: "SMDC Campus"
                        val description = doc.getString("description") ?: ""
                        val imageResName = doc.getString("imageResName")
                        val isPinned = doc.getBoolean("isPinned") ?: false
                        val isPublished = doc.getBoolean("isPublished") ?: true

                        CollegeEvent(
                            id = id,
                            eventCode = eventCode,
                            title = title,
                            category = category,
                            startDate = startDate,
                            endDate = endDate,
                            date = date,
                            displayDate = displayDate,
                            startTime = startTime,
                            endTime = endTime,
                            location = location,
                            description = description,
                            imageResName = imageResName,
                            isPinned = isPinned,
                            isPublished = isPublished
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                onResult(list)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching events from Firestore", e)
                onResult(null)
            }
    }

    /**
     * Fetch notices one-time from Firestore.
     */
    fun fetchNoticesFromFirestore(onResult: (List<CollegeNotice>?) -> Unit) {
        val collection = getNoticesCollection()
        if (collection == null) {
            onResult(null)
            return
        }

        collection.get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        val id = doc.getLong("id")?.toInt() ?: doc.id.hashCode()
                        val title = doc.getString("title") ?: ""
                        val category = doc.getString("category") ?: "Circular"
                        val datePosted = doc.getString("datePosted") ?: "August 2026"
                        val summary = doc.getString("summary") ?: ""
                        val content = doc.getString("content") ?: ""
                        val isImportant = doc.getBoolean("isImportant") ?: false
                        val attachmentName = doc.getString("attachmentName")

                        CollegeNotice(
                            id = id,
                            title = title,
                            category = category,
                            datePosted = datePosted,
                            summary = summary,
                            content = content,
                            isImportant = isImportant,
                            attachmentName = attachmentName
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                onResult(list)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error fetching notices from Firestore", e)
                onResult(null)
            }
    }
}
