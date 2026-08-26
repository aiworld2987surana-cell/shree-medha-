package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CollegeEvent
import com.example.data.CollegeNotice
import com.example.data.CollegeRepository
import com.example.data.EventCategory
import com.example.util.NotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Shree Medha College", appName)
    }

    @Test
    fun `test multi-day event date matching`() {
        val olympicsEvent = CollegeEvent(
            eventCode = "smdc-004",
            title = "Olympics",
            category = EventCategory.COLLEGE_EVENT,
            startDate = "2026-08-17",
            endDate = "2026-08-19",
            date = "2026-08-17",
            displayDate = "17 August – 19 August 2026"
        )

        // All 3 days in range must match
        assertTrue(olympicsEvent.matchesDate("2026-08-17"))
        assertTrue(olympicsEvent.matchesDate("2026-08-18"))
        assertTrue(olympicsEvent.matchesDate("2026-08-19"))

        // Other dates must not match
        assertFalse(olympicsEvent.matchesDate("2026-08-16"))
        assertFalse(olympicsEvent.matchesDate("2026-08-20"))
        assertFalse(olympicsEvent.matchesDate("2026-08-22"))
    }

    @Test
    fun `test assessment test event matching`() {
        val iatEvent = CollegeEvent(
            eventCode = "smdc-007",
            title = "1st Internal Assessment Test (IAT)",
            category = EventCategory.INTERNAL_ASSESSMENT,
            startDate = "2026-09-01",
            endDate = "2026-09-03",
            date = "2026-09-01",
            displayDate = "01 September – 03 September 2026"
        )

        assertTrue(iatEvent.matchesDate("2026-09-01"))
        assertTrue(iatEvent.matchesDate("2026-09-02"))
        assertTrue(iatEvent.matchesDate("2026-09-03"))
        assertFalse(iatEvent.matchesDate("2026-09-04"))
    }

    @Test
    fun `test canonical dataset presence`() {
        val defaultEvents = CollegeRepository.getDefaultEvents()
        assertEquals(16, defaultEvents.size)

        val defaultNotices = CollegeRepository.getDefaultNotices()
        assertTrue(defaultNotices.isNotEmpty())

        val commencement = defaultEvents.find { it.eventCode == "smdc-001" }
        assertNotNull(commencement)
        assertEquals("Commencement of 2026-2027 Academic Year", commencement?.title)
    }

    @Test
    fun `test notice data model`() {
        val notice = CollegeNotice(
            id = 1,
            title = "Test Notice",
            category = "Examinations",
            datePosted = "15 August 2026",
            summary = "Summary text",
            content = "Detailed content",
            isImportant = true
        )
        assertEquals("Examinations", notice.category)
        assertTrue(notice.isImportant)
    }

    @Test
    fun `test notification helper channel initialization`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NotificationHelper.initNotificationChannel(context)

        // Sending an event and notice notification should run smoothly without crashing
        val sampleEvent = CollegeEvent(
            id = 101,
            title = "Annual Fest",
            category = EventCategory.COLLEGE_EVENT,
            startDate = "2026-10-10",
            endDate = "2026-10-11",
            date = "2026-10-10",
            displayDate = "10-11 October 2026"
        )
        NotificationHelper.sendEventNotification(context, sampleEvent)

        val sampleNotice = CollegeNotice(
            id = 202,
            title = "Library Timings Update",
            category = "Circular",
            datePosted = "Today",
            summary = "Extended library hours",
            content = "Library will remain open till 8 PM during exam week.",
            isImportant = false
        )
        NotificationHelper.sendNoticeNotification(context, sampleNotice)
    }
}
