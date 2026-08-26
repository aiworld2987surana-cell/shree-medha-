package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CollegeRepository(
    private val eventDao: EventDao,
    private val noticeDao: NoticeDao
) {
    val allEvents: Flow<List<CollegeEvent>> = eventDao.getAllEvents()
    val allNotices: Flow<List<CollegeNotice>> = noticeDao.getAllNotices()

    fun getEventsForDate(dateString: String): Flow<List<CollegeEvent>> {
        return eventDao.getEventsForDate(dateString)
    }

    fun getEventsForMonth(yearMonth: String): Flow<List<CollegeEvent>> {
        return eventDao.getEventsForMonth(yearMonth)
    }

    fun searchNotices(query: String): Flow<List<CollegeNotice>> {
        return noticeDao.searchNotices(query)
    }

    suspend fun insertEvent(event: CollegeEvent): Long = eventDao.insertEvent(event)
    suspend fun updateEvent(event: CollegeEvent) = eventDao.updateEvent(event)
    suspend fun deleteEvent(event: CollegeEvent) = eventDao.deleteEvent(event)
    suspend fun deleteEventById(id: Int) = eventDao.deleteEventById(id)
    suspend fun insertAllEvents(events: List<CollegeEvent>) = eventDao.insertAll(events)
    suspend fun deleteAllEvents() = eventDao.deleteAllEvents()

    suspend fun insertNotice(notice: CollegeNotice): Long = noticeDao.insertNotice(notice)
    suspend fun updateNotice(notice: CollegeNotice) = noticeDao.updateNotice(notice)
    suspend fun deleteNotice(notice: CollegeNotice) = noticeDao.deleteNotice(notice)
    suspend fun deleteNoticeById(id: Int) = noticeDao.deleteNoticeById(id)
    suspend fun insertAllNotices(notices: List<CollegeNotice>) = noticeDao.insertAll(notices)
    suspend fun deleteAllNotices() = noticeDao.deleteAllNotices()

    /**
     * Seeds the exact reference dataset for Academic Session 2026-2027 (July 2026 to November 2026).
     */
    suspend fun seedInitialDataIfEmpty() {
        val existingEvents = allEvents.first()
        val has2026Data = existingEvents.any { it.startDate.startsWith("2026") || it.date.startsWith("2026") }
        if (!has2026Data) {
            if (existingEvents.isNotEmpty()) {
                eventDao.deleteAllEvents()
            }
            eventDao.insertAll(getDefaultEvents())
        }

        val existingNotices = allNotices.first()
        if (existingNotices.isEmpty()) {
            noticeDao.insertAll(getDefaultNotices())
        }
    }

    /**
     * Hard resets data to default academic session.
     */
    suspend fun resetToDefaultData() {
        eventDao.deleteAllEvents()
        eventDao.insertAll(getDefaultEvents())
        noticeDao.deleteAllNotices()
        noticeDao.insertAll(getDefaultNotices())
    }

    companion object {
        fun getDefaultEvents(): List<CollegeEvent> = listOf(
            CollegeEvent(
                eventCode = "smdc-001",
                title = "Commencement of 2026-2027 Academic Year",
                category = EventCategory.ACADEMIC_ACTIVITY,
                startDate = "2026-07-15",
                endDate = "2026-07-15",
                date = "2026-07-15",
                displayDate = "15 July 2026 (Wednesday)",
                startTime = "09:30 AM",
                endTime = "01:00 PM",
                location = "SMDC Main Campus",
                description = "Official commencement of academic classes, orientation, and induction for the 2026-2027 Academic Session.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-002",
                title = "Induction Week",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-07-20",
                endDate = "2026-07-25",
                date = "2026-07-20",
                displayDate = "20 July – 25 July 2026",
                startTime = "10:00 AM",
                endTime = "04:00 PM",
                location = "Main Auditorium (Block A)",
                description = "Comprehensive orientation, departmental introductions, bridge courses, talent showcase, and campus immersion for degree students.",
                imageResName = "img_campus_banner_1786519479544",
                isPinned = true
            ),
            CollegeEvent(
                eventCode = "smdc-003",
                title = "Independence Day",
                category = EventCategory.HOLIDAY,
                startDate = "2026-08-15",
                endDate = "2026-08-15",
                date = "2026-08-15",
                displayDate = "15 August 2026 (Saturday)",
                startTime = "08:00 AM",
                endTime = "11:30 AM",
                location = "College Quadrangle",
                description = "80th Independence Day flag hoisting ceremony, cultural patriotic songs, parade, and student merit felicitation.",
                imageResName = "img_independence_day_1786519490114"
            ),
            CollegeEvent(
                eventCode = "smdc-004",
                title = "Olympics",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-08-17",
                endDate = "2026-08-19",
                date = "2026-08-17",
                displayDate = "17 August – 19 August 2026",
                startTime = "08:30 AM",
                endTime = "05:00 PM",
                location = "Sports Complex & Athletic Ground",
                description = "Annual intra-college sports fest 'Olympics' featuring track and field events, cricket, volleyball, table tennis, and badminton championships.",
                imageResName = "img_campus_banner_1786519479544",
                isPinned = true
            ),
            CollegeEvent(
                eventCode = "smdc-005",
                title = "Savishkar",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-08-25",
                endDate = "2026-08-25",
                date = "2026-08-25",
                displayDate = "25 August 2026 (Tuesday)",
                startTime = "09:30 AM",
                endTime = "04:30 PM",
                location = "Seminar Hall & Innovation Lab",
                description = "State-level science, commerce, startup ideas, and technical student project exhibition and innovation competition.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-006",
                title = "Eid-Milad",
                category = EventCategory.HOLIDAY,
                startDate = "2026-08-26",
                endDate = "2026-08-26",
                date = "2026-08-26",
                displayDate = "26 August 2026 (Wednesday)",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holiday on account of Eid-e-Milad. College academic and administrative offices remain closed.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-007",
                title = "1st Internal Assessment Test (IAT)",
                category = EventCategory.INTERNAL_ASSESSMENT,
                startDate = "2026-09-01",
                endDate = "2026-09-03",
                date = "2026-09-01",
                displayDate = "01 September – 03 September 2026",
                startTime = "09:30 AM",
                endTime = "12:30 PM",
                location = "Assigned Examination Classrooms",
                description = "First continuous internal assessment examinations for all 1st, 3rd, and 5th Semester degree courses (B.Com, BBA, BCA, B.Sc).",
                imageResName = "img_exam_notice_1786519500543",
                isPinned = true
            ),
            CollegeEvent(
                eventCode = "smdc-008",
                title = "Krishnashtami",
                category = EventCategory.HOLIDAY,
                startDate = "2026-09-04",
                endDate = "2026-09-04",
                date = "2026-09-04",
                displayDate = "04 September 2026 (Friday)",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holiday on account of Sri Krishna Janmashtami.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-009",
                title = "Ganesh Chaturthi",
                category = EventCategory.HOLIDAY,
                startDate = "2026-09-14",
                endDate = "2026-09-14",
                date = "2026-09-14",
                displayDate = "14 September 2026 (Monday)",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holiday on account of Ganesh Chaturthi.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-010",
                title = "VIVWAAN Fest",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-09-17",
                endDate = "2026-09-19",
                date = "2026-09-17",
                displayDate = "17 September – 19 September 2026",
                startTime = "09:00 AM",
                endTime = "06:00 PM",
                location = "Open Air Theatre & Main Auditorium",
                description = "Flagship national-level inter-collegiate management, commerce, cultural, and technology mega fest 'VIVWAAN'.",
                imageResName = "img_campus_banner_1786519479544",
                isPinned = true
            ),
            CollegeEvent(
                eventCode = "smdc-011",
                title = "Gandhi Jayanti",
                category = EventCategory.HOLIDAY,
                startDate = "2026-10-02",
                endDate = "2026-10-02",
                date = "2026-10-02",
                displayDate = "02 October 2026 (Friday)",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holiday on account of Mahatma Gandhi Jayanti.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-012",
                title = "Dandiya",
                category = EventCategory.COLLEGE_EVENT,
                startDate = "2026-10-17",
                endDate = "2026-10-17",
                date = "2026-10-17",
                displayDate = "17 October 2026 (Saturday)",
                startTime = "04:00 PM",
                endTime = "08:30 PM",
                location = "College Quadrangle",
                description = "Grand Navratri cultural festival with traditional Dandiya & Garba Raas, live orchestra, and traditional dress awards.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-013",
                title = "Dasara",
                category = EventCategory.HOLIDAY,
                startDate = "2026-10-20",
                endDate = "2026-10-21",
                date = "2026-10-20",
                displayDate = "20 October – 21 October 2026",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holidays on account of Ayudha Pooja, Maha Navami, and Vijayadashami (Dasara).",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-014",
                title = "Valmiki Jayanti",
                category = EventCategory.HOLIDAY,
                startDate = "2026-10-26",
                endDate = "2026-10-26",
                date = "2026-10-26",
                displayDate = "26 October 2026 (Monday)",
                startTime = "All Day",
                endTime = "All Day",
                location = "Campus Closed",
                description = "Gazetted holiday on account of Maharshi Valmiki Jayanti.",
                imageResName = "img_campus_banner_1786519479544"
            ),
            CollegeEvent(
                eventCode = "smdc-015",
                title = "2nd Internal Assessment Test (IAT)",
                category = EventCategory.INTERNAL_ASSESSMENT,
                startDate = "2026-10-29",
                endDate = "2026-10-31",
                date = "2026-10-29",
                displayDate = "29 October – 31 October 2026",
                startTime = "09:30 AM",
                endTime = "12:30 PM",
                location = "Assigned Examination Classrooms",
                description = "Second continuous internal assessment examinations for all Odd Semester degree students.",
                imageResName = "img_exam_notice_1786519500543",
                isPinned = true
            ),
            CollegeEvent(
                eventCode = "smdc-016",
                title = "Last Working Day of Odd Semester",
                category = EventCategory.ACADEMIC_ACTIVITY,
                startDate = "2026-11-04",
                endDate = "2026-11-04",
                date = "2026-11-04",
                displayDate = "04 November 2026 (Wednesday)",
                startTime = "09:30 AM",
                endTime = "04:30 PM",
                location = "SMDC Campus",
                description = "Official last working day and conclusion of class instruction for Odd Semester 2026-2027.",
                imageResName = "img_campus_banner_1786519479544"
            )
        )

        fun getDefaultNotices(): List<CollegeNotice> = listOf(
            CollegeNotice(
                title = "Odd Semester Academic Calendar 2026-2027 Published",
                category = "Circular",
                datePosted = "15 July 2026",
                summary = "Official calendar of events from July 2026 to November 2026 approved by VSK University.",
                content = "All students and faculty members of Shree Medha Degree College are hereby notified that the academic schedule for the Odd Semester 2026-2027 session is released. Please note the dates for IAT-1 (Sep 1-3) and IAT-2 (Oct 29-31).",
                isImportant = true,
                attachmentName = "SMDC_Academic_Calendar_2026_27.pdf"
            ),
            CollegeNotice(
                title = "Olympics 2026 Sports Meet Registration",
                category = "Sports",
                datePosted = "01 August 2026",
                summary = "Registrations open for intra-college athletic and team tournaments.",
                content = "Student team entries for Olympics 2026 (August 17-19) must be submitted to the Physical Education Director by August 10, 2026. Events include Cricket, Volleyball, Badminton, and 100m/200m track races.",
                isImportant = true,
                attachmentName = "Olympics_2026_Rulebook.pdf"
            ),
            CollegeNotice(
                title = "1st Internal Assessment Test (IAT) Guidelines",
                category = "Examinations",
                datePosted = "15 August 2026",
                summary = "Syllabus coverage and examination protocols for September IAT-1.",
                content = "IAT-1 exams will be conducted from September 1 to September 3, 2026. Minimum 75% attendance is required to be eligible for the tests. Seating plans will be displayed on notice boards.",
                isImportant = true,
                attachmentName = "IAT_1_Timetable_2026.pdf"
            ),
            CollegeNotice(
                title = "VIVWAAN 2026 Inter-Collegiate Mega Fest",
                category = "Cultural",
                datePosted = "20 August 2026",
                summary = "Join the organizing student committees for VIVWAAN Fest.",
                content = "VIVWAAN Fest 2026 will be held from September 17 to 19. Auditions and committee selections for hospitality, stage, sponsorship, and media teams will be held this week in Room 204.",
                isImportant = false,
                attachmentName = "Vivwaan_2026_Brochure.pdf"
            )
        )
    }
}
