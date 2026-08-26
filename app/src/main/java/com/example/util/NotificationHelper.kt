package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.CollegeEvent
import com.example.data.CollegeNotice

object NotificationHelper {
    const val CHANNEL_ID_UPDATES = "smdc_updates_channel"
    const val CHANNEL_NAME_UPDATES = "SMDC Official Notices & Events"
    const val EXTRA_TARGET_TAB = "extra_target_tab"
    const val EXTRA_ITEM_ID = "extra_item_id"

    private const val TAG = "NotificationHelper"

    fun initNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = CHANNEL_NAME_UPDATES
            val descriptionText = "Real-time alerts for new academic events, assessment schedules, and official circulars."
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID_UPDATES, name, importance).apply {
                description = descriptionText
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendEventNotification(context: Context, event: CollegeEvent) {
        try {
            initNotificationChannel(context)

            if (!hasNotificationPermission(context)) {
                Log.w(TAG, "Notification permission not granted. Skipping system push notification.")
                return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TARGET_TAB, 1) // Events Tab
                putExtra(EXTRA_ITEM_ID, event.id)
            }

            val pendingIntent: PendingIntent = PendingIntent.getActivity(
                context,
                event.id + 1000,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID_UPDATES)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("📅 New Event: ${event.title}")
                .setContentText("${event.displayDate} • ${event.location}")
                .setStyle(NotificationCompat.BigTextStyle().bigText("${event.title}\n${event.displayDate} (${event.startTime} - ${event.endTime})\nVenue: ${event.location}\n\n${event.description}"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(event.id + 1000, builder.build())
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException sending event notification: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Error posting event notification", e)
        }
    }

    fun sendNoticeNotification(context: Context, notice: CollegeNotice) {
        try {
            initNotificationChannel(context)

            if (!hasNotificationPermission(context)) {
                Log.w(TAG, "Notification permission not granted. Skipping system push notification.")
                return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TARGET_TAB, 2) // Notices Tab
                putExtra(EXTRA_ITEM_ID, notice.id)
            }

            val pendingIntent: PendingIntent = PendingIntent.getActivity(
                context,
                notice.id + 2000,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val titlePrefix = if (notice.isImportant) "🚨 [URGENT] New Circular" else "📢 New Official Notice"

            val builder = NotificationCompat.Builder(context, CHANNEL_ID_UPDATES)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("$titlePrefix: ${notice.title}")
                .setContentText(notice.summary)
                .setStyle(NotificationCompat.BigTextStyle().bigText("${notice.title}\nCategory: ${notice.category} • Date: ${notice.datePosted}\n\n${notice.content}"))
                .setPriority(if (notice.isImportant) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(notice.id + 2000, builder.build())
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException sending notice notification: ${e.message}")
        } catch (e: Exception) {
            Log.e(TAG, "Error posting notice notification", e)
        }
    }

    fun sendBroadcastNotification(context: Context, title: String, message: String, targetTab: Int = 2) {
        try {
            initNotificationChannel(context)

            if (!hasNotificationPermission(context)) {
                return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_TARGET_TAB, targetTab)
            }

            val pendingIntent: PendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 10000).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID_UPDATES)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            with(NotificationManagerCompat.from(context)) {
                notify(9999, builder.build())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error posting broadcast notification", e)
        }
    }
}
