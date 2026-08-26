package com.example.ui.components

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CollegeEvent
import com.example.ui.theme.CollegeNavy

@Composable
fun EventDetailDialog(
    event: CollegeEvent,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(event.imageResName) {
        if (!event.imageResName.isNullOrEmpty()) {
            context.resources.getIdentifier(event.imageResName, "drawable", context.packageName)
        } else 0
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("event_detail_dialog"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Image or Gradient Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(CollegeNavy)
                ) {
                    if (imageResId != 0) {
                        Image(
                            painter = painterResource(id = imageResId),
                            contentDescription = event.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    }

                    // Close Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Category Tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(event.category.getLightBgColor())
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = event.category.displayName.uppercase(),
                            color = event.category.getColor(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = event.title,
                        color = CollegeNavy,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Date Row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Date",
                            tint = event.category.getColor(),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Date & Schedule",
                                fontSize = 11.sp,
                                color = Color(0xFFA0AEC0),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = event.displayDate.ifBlank {
                                    if (event.startDate == event.endDate) event.startDate else "${event.startDate} – ${event.endDate}"
                                },
                                fontSize = 13.sp,
                                color = Color(0xFF2D3748),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Time Row
                    if (event.startTime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Time",
                                tint = CollegeNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Timing",
                                    fontSize = 11.sp,
                                    color = Color(0xFFA0AEC0),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (event.endTime.isNotBlank() && event.endTime != event.startTime)
                                        "${event.startTime} - ${event.endTime}"
                                    else event.startTime,
                                    fontSize = 13.sp,
                                    color = Color(0xFF2D3748),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Location Row
                    if (event.location.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Venue",
                                tint = Color(0xFFE53935),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Venue / Location",
                                    fontSize = 11.sp,
                                    color = Color(0xFFA0AEC0),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = event.location,
                                    fontSize = 13.sp,
                                    color = Color(0xFF2D3748),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = Color(0xFFEDF2F7)
                    )

                    // Description
                    Text(
                        text = "About this Event",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CollegeNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = event.description.ifBlank { "No detailed description provided." },
                        fontSize = 13.sp,
                        color = Color(0xFF4A5568),
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "SMDC Event: ${event.title}")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "📌 *${event.title}*\n" +
                                                "📅 Date: ${event.displayDate}\n" +
                                                "⏰ Time: ${event.startTime} - ${event.endTime}\n" +
                                                "📍 Venue: ${event.location}\n\n" +
                                                "${event.description}\n\n" +
                                                "— Shree Medha Degree College (SMDC)"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Event via"))
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = CollegeNavy
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = CollegeNavy, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, event.title)
                                    putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
                                    putExtra(CalendarContract.Events.DESCRIPTION, event.description)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Device calendar app not found fallback
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CollegeNavy),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to Cal", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
