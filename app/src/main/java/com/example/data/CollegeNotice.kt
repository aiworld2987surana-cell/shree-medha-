package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notices")
data class CollegeNotice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Examinations", "Admissions", "Circular", "Scholarships", "Placement"
    val datePosted: String, // e.g. "10 August 2025"
    val summary: String,
    val content: String,
    val isImportant: Boolean = false,
    val attachmentName: String? = null
)
