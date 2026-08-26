package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CollegeEvent
import com.example.data.EventCategory
import com.example.ui.theme.CollegeNavy
import com.example.ui.theme.EventBlue
import com.example.ui.theme.EventRed
import com.example.ui.theme.EventYellow
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveCalendar(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDateStr: String,
    monthEvents: List<CollegeEvent>,
    onDateSelected: (String) -> Unit,
    onMonthNavigate: (Int) -> Unit,
    onJumpToMonth: ((Int, Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedYear)
        set(Calendar.MONTH, selectedMonth - 1)
        set(Calendar.DAY_OF_MONTH, 1)
    }

    val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val monthName = monthNames.getOrElse(selectedMonth - 1) { "July" }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val dayOfWeekSun1 = cal.get(Calendar.DAY_OF_WEEK)
    val firstDayOfWeek = if (dayOfWeekSun1 == Calendar.SUNDAY) 7 else dayOfWeekSun1 - 1

    val prevCal = Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedYear)
        set(Calendar.MONTH, selectedMonth - 2)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val prevMonthYear = prevCal.get(Calendar.YEAR)
    val prevMonthValue = prevCal.get(Calendar.MONTH) + 1
    val daysInPrevMonth = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val nextCal = Calendar.getInstance().apply {
        set(Calendar.YEAR, selectedYear)
        set(Calendar.MONTH, selectedMonth)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val nextMonthYear = nextCal.get(Calendar.YEAR)
    val nextMonthValue = nextCal.get(Calendar.MONTH) + 1

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Main Calendar Rounded Card Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Month Header with Prev/Next buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Arrow Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF7FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                            .clickable { onMonthNavigate(-1) }
                            .testTag("prev_month_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous Month",
                            tint = Color(0xFF4A5568)
                        )
                    }

                    // Month Title + Subtext
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$monthName $selectedYear",
                            color = CollegeNavy,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp,
                            modifier = Modifier.testTag("month_header_text")
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${monthEvents.size} LISTED ENTRIES",
                            color = Color(0xFFA0AEC0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp
                        )
                    }

                    // Right Arrow Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF7FAFC))
                            .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                            .clickable { onMonthNavigate(1) }
                            .testTag("next_month_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Month",
                            tint = Color(0xFF4A5568)
                        )
                    }
                }

                // Single-letter Weekday Labels (M, T, W, T, F, S, S)
                val weekDays = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    weekDays.forEachIndexed { index, day ->
                        Text(
                            text = day,
                            color = if (index == 6) EventRed else Color(0xFFA0AEC0),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Grid Cells (7 columns)
                val offset = firstDayOfWeek - 1 // 0-indexed offset

                Column(modifier = Modifier.fillMaxWidth()) {
                    var currentCell = 0
                    for (week in 0 until 6) {
                        if (currentCell >= daysInMonth + offset && week >= 5) break

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.5.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (dayOfWeek in 0 until 7) {
                                val dayNum: Int
                                val isCurrentMonth: Boolean
                                val dateString: String

                                if (currentCell < offset) {
                                    dayNum = daysInPrevMonth - offset + currentCell + 1
                                    isCurrentMonth = false
                                    dateString = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        prevMonthYear,
                                        prevMonthValue,
                                        dayNum
                                    )
                                } else if (currentCell - offset < daysInMonth) {
                                    dayNum = currentCell - offset + 1
                                    isCurrentMonth = true
                                    dateString = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        selectedYear,
                                        selectedMonth,
                                        dayNum
                                    )
                                } else {
                                    dayNum = currentCell - offset - daysInMonth + 1
                                    isCurrentMonth = false
                                    dateString = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        nextMonthYear,
                                        nextMonthValue,
                                        dayNum
                                    )
                                }

                                val isSelected = isCurrentMonth && (dateString == selectedDateStr)
                                val isSunday = (dayOfWeek == 6)
                                
                                // Find all events covering this specific date (supports multi-day spans!)
                                val matchingEvents = monthEvents.filter { it.matchesDate(dateString) }
                                val primaryCategory = matchingEvents.firstOrNull()?.category

                                // Determine background, border and text styling based on exact category color
                                val cellBgColor = when {
                                    !isCurrentMonth -> Color(0xFFFAFAFA)
                                    isSelected -> Color(0xFFE2E8F0)
                                    primaryCategory == EventCategory.HOLIDAY -> Color(0xFFFDECEE) // Red tint
                                    primaryCategory == EventCategory.COLLEGE_EVENT || primaryCategory == EventCategory.OTHERS -> Color(0xFFEBF5FB) // Blue tint
                                    primaryCategory == EventCategory.INTERNAL_ASSESSMENT || primaryCategory == EventCategory.EXAM -> Color(0xFFFEFBE8) // Yellow tint
                                    primaryCategory == EventCategory.ACADEMIC_ACTIVITY || primaryCategory == EventCategory.ACADEMIC -> Color(0xFFF1F5F9)
                                    else -> Color(0xFFFFFFFF)
                                }

                                val cellBorderColor = when {
                                    isSelected -> CollegeNavy
                                    primaryCategory == EventCategory.HOLIDAY -> EventRed.copy(alpha = 0.6f)
                                    primaryCategory == EventCategory.COLLEGE_EVENT || primaryCategory == EventCategory.OTHERS -> EventBlue.copy(alpha = 0.6f)
                                    primaryCategory == EventCategory.INTERNAL_ASSESSMENT || primaryCategory == EventCategory.EXAM -> EventYellow.copy(alpha = 0.9f)
                                    primaryCategory == EventCategory.ACADEMIC_ACTIVITY || primaryCategory == EventCategory.ACADEMIC -> Color(0xFFCBD5E1)
                                    else -> Color(0xFFEDF2F7)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellBgColor)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = cellBorderColor,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onDateSelected(dateString) }
                                        .testTag("calendar_day_$dateString"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            color = when {
                                                !isCurrentMonth -> Color(0xFFCBD5E0)
                                                isSelected -> CollegeNavy
                                                primaryCategory == EventCategory.HOLIDAY -> EventRed
                                                primaryCategory == EventCategory.COLLEGE_EVENT || primaryCategory == EventCategory.OTHERS -> EventBlue
                                                primaryCategory == EventCategory.INTERNAL_ASSESSMENT || primaryCategory == EventCategory.EXAM -> Color(0xFF8D6E00)
                                                isSunday -> EventRed
                                                else -> Color(0xFF2D3748)
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected || matchingEvents.isNotEmpty() || isSunday) FontWeight.Bold else FontWeight.Normal
                                        )

                                        if (matchingEvents.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 1.dp)
                                            ) {
                                                val categories = matchingEvents.map { it.category }.distinct().take(2)
                                                categories.forEach { category ->
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(horizontal = 1.dp)
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(category.getColor())
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                currentCell++
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Month Quick Selector Pills (July, August, September, October, November)
                val academicMonths = listOf(
                    7 to "July",
                    8 to "August",
                    9 to "September",
                    10 to "October",
                    11 to "November"
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    maxItemsInEachRow = 5
                ) {
                    academicMonths.forEach { (mVal, mName) ->
                        val isCurrentSelectedMonth = (selectedYear == 2026 && selectedMonth == mVal)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isCurrentSelectedMonth) CollegeNavy else Color(0xFFF7FAFC))
                                .border(
                                    width = 1.dp,
                                    color = if (isCurrentSelectedMonth) CollegeNavy else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (onJumpToMonth != null) {
                                        onJumpToMonth(2026, mVal)
                                    } else {
                                        val diff = mVal - selectedMonth
                                        if (diff != 0) onMonthNavigate(diff)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mName,
                                color = if (isCurrentSelectedMonth) Color.White else Color(0xFF4A5568),
                                fontSize = 11.sp,
                                fontWeight = if (isCurrentSelectedMonth) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // EXACT Color Legend below the calendar as requested
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "ACADEMIC CALENDAR LEGEND",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF718096),
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gazetted Holidays (Red #D86B72)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EventRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gazetted Holidays",
                            fontSize = 11.sp,
                            color = Color(0xFF2D3748),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // College Events (Blue #3B8DBD)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EventBlue)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "College Events",
                            fontSize = 11.sp,
                            color = Color(0xFF2D3748),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Internal Assessment Tests (Yellow #F2D84B)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EventYellow)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Internal Assessment Tests",
                            fontSize = 11.sp,
                            color = Color(0xFF2D3748),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Sunday Holiday Note
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "S",
                            fontSize = 11.sp,
                            color = EventRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Sundays",
                            fontSize = 11.sp,
                            color = Color(0xFF718096),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
