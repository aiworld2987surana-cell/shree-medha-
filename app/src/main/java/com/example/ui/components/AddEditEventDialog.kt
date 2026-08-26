package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CollegeEvent
import com.example.data.EventCategory
import com.example.ui.theme.CollegeNavy

@Composable
fun AddEditEventDialog(
    initialEvent: CollegeEvent?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: EventCategory,
        startDate: String,
        endDate: String,
        displayDate: String,
        startTime: String,
        endTime: String,
        location: String,
        description: String,
        isPublished: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var category by remember { mutableStateOf(initialEvent?.category ?: EventCategory.COLLEGE_EVENT) }
    var startDate by remember { mutableStateOf(initialEvent?.startDate ?: defaultDate) }
    var endDate by remember { mutableStateOf(initialEvent?.endDate ?: defaultDate) }
    var displayDate by remember { mutableStateOf(initialEvent?.displayDate ?: "") }
    var startTime by remember { mutableStateOf(initialEvent?.startTime ?: "09:30 AM") }
    var endTime by remember { mutableStateOf(initialEvent?.endTime ?: "04:30 PM") }
    var location by remember { mutableStateOf(initialEvent?.location ?: "SMDC Campus") }
    var description by remember { mutableStateOf(initialEvent?.description ?: "") }
    var isPublished by remember { mutableStateOf(initialEvent?.isPublished ?: true) }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val selectableCategories = listOf(
        EventCategory.COLLEGE_EVENT,
        EventCategory.HOLIDAY,
        EventCategory.INTERNAL_ASSESSMENT,
        EventCategory.ACADEMIC_ACTIVITY
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("add_edit_event_dialog"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (initialEvent == null) "Add College Event / Holiday" else "Edit Event",
                    color = CollegeNavy,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event / Holiday Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("event_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category (Color Coded)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { categoryDropdownExpanded = true }
                            .testTag("event_category_input")
                    )

                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        selectableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = when (cat) {
                                                EventCategory.COLLEGE_EVENT -> "🔵 ${cat.displayName}"
                                                EventCategory.HOLIDAY -> "🔴 ${cat.displayName}"
                                                EventCategory.INTERNAL_ASSESSMENT -> "🟡 ${cat.displayName}"
                                                EventCategory.ACADEMIC_ACTIVITY -> "⚪ ${cat.displayName}"
                                                else -> cat.displayName
                                            }
                                        )
                                    }
                                },
                                onClick = {
                                    category = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Start Date & End Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = {
                            startDate = it
                            if (endDate.isBlank() || endDate < it) endDate = it
                        },
                        label = { Text("Start (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("event_start_date_input")
                    )

                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("End (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("event_end_date_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Display Date Text (e.g. 17 August – 19 August 2026)
                OutlinedTextField(
                    value = displayDate,
                    onValueChange = { displayDate = it },
                    label = { Text("Custom Display Date (Optional)") },
                    placeholder = { Text("e.g. 17 August – 19 August 2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Time Range
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Venue / Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & Notes") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Publish Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Publish to Student Calendar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2D3748)
                    )
                    Switch(
                        checked = isPublished,
                        onCheckedChange = { isPublished = it }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel", color = Color(0xFF718096))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank() && startDate.isNotBlank()) {
                                onSave(
                                    title,
                                    category,
                                    startDate,
                                    endDate.ifBlank { startDate },
                                    displayDate,
                                    startTime,
                                    endTime,
                                    location,
                                    description,
                                    isPublished
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                        shape = RoundedCornerShape(8.dp),
                        enabled = title.isNotBlank() && startDate.isNotBlank(),
                        modifier = Modifier.testTag("save_event_button")
                    ) {
                        Text("Save & Sync", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
