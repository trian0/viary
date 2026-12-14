package com.trian0.viary.ui.plandetail

import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.ui.plans.daysUntil
import java.util.Calendar
import java.util.Date

data class PlanDay(
    val number: Int,
    val date: Date?,
    val activities: List<PlanActivityEntity>,
    val outsideDates: Boolean,
)

enum class DayPart { MORNING, AFTERNOON, EVENING }

fun dayPart(startMinutes: Int): DayPart = when {
    startMinutes < 12 * 60 -> DayPart.MORNING
    startMinutes < 18 * 60 -> DayPart.AFTERNOON
    else -> DayPart.EVENING
}

fun formatTime(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

fun planBaseDays(plan: PlanEntity): Int {
    val start = plan.startDate
    val end = plan.endDate
    return when {
        start == null -> plan.manualDays
        end == null -> 1
        else -> daysUntil(end, start) + 1
    }.coerceAtLeast(1)
}

fun buildPlanDays(plan: PlanEntity, activities: List<PlanActivityEntity>): List<PlanDay> {
    val start = plan.startDate
    val baseDays = planBaseDays(plan)
    val total = maxOf(baseDays, activities.maxOfOrNull { it.dayNumber } ?: 0)
    val byDay = activities.groupBy { it.dayNumber }

    return (1..total).map { number ->
        PlanDay(
            number = number,
            date = start?.let { dayDate(it, number) },
            activities = byDay[number].orEmpty().sortedBy { it.startMinutes },
            outsideDates = number > baseDays,
        )
    }
}

private fun dayDate(start: Date, number: Int): Date = Calendar.getInstance().apply {
    time = start
    add(Calendar.DAY_OF_YEAR, number - 1)
}.time
