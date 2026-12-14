package com.trian0.viary.ui.plandetail

import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.models.PlanActivityCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Date

class PlanDaysTest {

    private fun date(day: Int) = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, day)
    }.time

    private fun plan(start: Date? = null, end: Date? = null, manualDays: Int = 1) = PlanEntity(
        name = "Paraty", origin = "SP", destination = "Paraty",
        startDate = start, endDate = end, coverImage = null, createdAt = Date(), manualDays = manualDays,
    )

    private fun activity(day: Int, start: Int = 480, place: String = "x") = PlanActivityEntity(
        planId = "p", dayNumber = day, category = PlanActivityCategory.SIGHTSEEING,
        place = place, startMinutes = start, durationMinutes = null, cost = null, notes = null,
    )

    @Test
    fun `dates define the number of days and each day date`() {
        val days = buildPlanDays(plan(start = date(19), end = date(21)), emptyList())

        assertEquals(listOf(1, 2, 3), days.map { it.number })
        assertEquals(date(20), days[1].date)
        assertTrue(days.none { it.outsideDates })
    }

    @Test
    fun `single date plan has one day`() {
        assertEquals(1, buildPlanDays(plan(start = date(19)), emptyList()).size)
    }

    @Test
    fun `plan without dates uses manual days and has no day dates`() {
        val days = buildPlanDays(plan(manualDays = 3), emptyList())

        assertEquals(3, days.size)
        assertNull(days[0].date)
    }

    @Test
    fun `activities beyond the dates keep their day and are flagged`() {
        val days = buildPlanDays(plan(start = date(19), end = date(20)), listOf(activity(day = 4)))

        assertEquals(4, days.size)
        assertFalse(days[1].outsideDates)
        assertTrue(days[2].outsideDates)
        assertEquals(1, days[3].activities.size)
    }

    @Test
    fun `activities inside a day are sorted by start time`() {
        val days = buildPlanDays(
            plan(manualDays = 1),
            listOf(activity(1, start = 900, place = "late"), activity(1, start = 420, place = "early")),
        )

        assertEquals(listOf("early", "late"), days[0].activities.map { it.place })
    }

    @Test
    fun `day part follows the start time`() {
        assertEquals(DayPart.MORNING, dayPart(7 * 60))
        assertEquals(DayPart.AFTERNOON, dayPart(12 * 60))
        assertEquals(DayPart.EVENING, dayPart(18 * 60))
        assertEquals("07:05", formatTime(7 * 60 + 5))
    }
}
