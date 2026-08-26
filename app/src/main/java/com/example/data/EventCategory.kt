package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EventBlue
import com.example.ui.theme.EventRed
import com.example.ui.theme.EventSlate
import com.example.ui.theme.EventYellow

enum class EventCategory(val displayName: String, val colorHex: String) {
    COLLEGE_EVENT("College Event", "#3B8DBD"),
    HOLIDAY("Gazetted Holiday", "#D86B72"),
    INTERNAL_ASSESSMENT("Internal Assessment Test", "#F2D84B"),
    ACADEMIC_ACTIVITY("Academic Activity", "#64748B"),
    // Backwards compatibility aliases
    ACADEMIC("Academic Activity", "#64748B"),
    EXAM("Internal Assessment Test", "#F2D84B"),
    OTHERS("College Event", "#3B8DBD");

    fun getColor(): Color {
        return when (this) {
            COLLEGE_EVENT, OTHERS -> EventBlue
            HOLIDAY -> EventRed
            INTERNAL_ASSESSMENT, EXAM -> EventYellow
            ACADEMIC_ACTIVITY, ACADEMIC -> EventSlate
        }
    }

    fun getLightBgColor(): Color {
        return when (this) {
            COLLEGE_EVENT, OTHERS -> Color(0xFFE8F3FA)
            HOLIDAY -> Color(0xFFFDECEE)
            INTERNAL_ASSESSMENT, EXAM -> Color(0xFFFEF9E0)
            ACADEMIC_ACTIVITY, ACADEMIC -> Color(0xFFF1F5F9)
        }
    }

    fun getBorderColor(): Color {
        return when (this) {
            COLLEGE_EVENT, OTHERS -> Color(0xFF93C5FD)
            HOLIDAY -> Color(0xFFFCA5A5)
            INTERNAL_ASSESSMENT, EXAM -> Color(0xFFFDE047)
            ACADEMIC_ACTIVITY, ACADEMIC -> Color(0xFFCBD5E1)
        }
    }
}
