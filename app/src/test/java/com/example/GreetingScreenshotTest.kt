package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.CollegeEvent
import com.example.data.EventCategory
import com.example.ui.components.InteractiveCalendar
import com.example.ui.theme.ShreeMedhaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun calendar_screenshot() {
        val sampleEvents = listOf(
            CollegeEvent(
                eventCode = "smdc-004",
                title = "Olympics",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-08-17",
                endDate = "2026-08-19",
                date = "2026-08-17",
                displayDate = "17 August – 19 August 2026"
            ),
            CollegeEvent(
                eventCode = "smdc-003",
                title = "Independence Day",
                category = EventCategory.HOLIDAY,
                startDate = "2026-08-15",
                endDate = "2026-08-15",
                date = "2026-08-15",
                displayDate = "15 August 2026 (Saturday)"
            )
        )

        composeTestRule.setContent {
            ShreeMedhaTheme {
                InteractiveCalendar(
                    selectedYear = 2026,
                    selectedMonth = 8,
                    selectedDateStr = "2026-08-17",
                    monthEvents = sampleEvents,
                    onDateSelected = {},
                    onMonthNavigate = {}
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/calendar.png")
    }
}
