package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class CollegeEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventCode: String = "", // e.g. "smdc-001"
    val title: String,
    val category: EventCategory,
    val startDate: String, // YYYY-MM-DD e.g. "2026-07-20"
    val endDate: String,   // YYYY-MM-DD e.g. "2026-07-25"
    val date: String = startDate, // Primary date for query index
    val displayDate: String, // e.g. "20 July – 25 July 2026"
    val startTime: String = "09:30 AM", // e.g. "09:30 AM"
    val endTime: String = "04:30 PM",   // e.g. "04:30 PM"
    val location: String = "SMDC Campus", // e.g. "Main Seminar Hall"
    val description: String = "",
    val imageResName: String? = null, // Drawable resource name string
    val isPinned: Boolean = false,
    val isPublished: Boolean = true
) {
    /**
     * Checks if this event covers or occurs on the given date string (YYYY-MM-DD).
     */
    fun matchesDate(dateStr: String): Boolean {
        if (dateStr.isBlank()) return false
        val s = startDate.ifBlank { date }
        val e = endDate.ifBlank { s }
        return (dateStr >= s && dateStr <= e) || (dateStr == date)
    }
}
