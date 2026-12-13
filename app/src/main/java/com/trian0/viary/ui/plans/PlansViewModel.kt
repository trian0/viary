package com.trian0.viary.ui.plans

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.database.dao.PlannedDay
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import com.trian0.viary.ui.plandetail.planBaseDays
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import kotlin.math.roundToInt

class PlansViewModel(
    private val repository: PlanRepository,
) : BaseViewModel<PlansContract.PlansIntent, PlansContract.PlansUiState, PlansContract.PlansEffect>() {

    init {
        viewModelScope.launch {
            val upcomingFlow = startOfTodayEveryDay().flatMapLatest { repository.upcoming(it) }
            combine(upcomingFlow, repository.drafts, repository.plannedDays) { upcoming, drafts, planned ->
                Triple(upcoming, drafts, plannedDaysByPlan(upcoming, planned))
            }.collect { (upcoming, drafts, plannedDays) ->
                setState { copy(upcoming = upcoming, drafts = drafts, plannedDays = plannedDays, isLoading = false) }
            }
        }
    }

    override fun createInitialState() = PlansContract.PlansUiState()

    override fun handleIntent(intent: PlansContract.PlansIntent) {
        when (intent) {
            is PlansContract.PlansIntent.SelectFilter -> setState { copy(filter = intent.filter) }
        }
    }
}

private fun plannedDaysByPlan(plans: List<PlanEntity>, planned: List<PlannedDay>): Map<String, Int> =
    plans.associate { plan ->
        plan.id to planned.count { it.planId == plan.id && it.dayNumber <= planBaseDays(plan) }
    }

private fun startOfTodayEveryDay(): Flow<Date> = flow {
    while (true) {
        val now = Date()
        val today = now.startOfDay()
        emit(today)
        delay(today.nextDay().time - now.time)
    }
}

private fun Date.startOfDay(): Date = Calendar.getInstance().apply {
    time = this@startOfDay
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.time

private fun Date.nextDay(): Date = Calendar.getInstance().apply {
    time = this@nextDay
    add(Calendar.DAY_OF_YEAR, 1)
}.time

fun daysUntil(start: Date, now: Date = Date()): Int {
    val dayMillis = 24 * 60 * 60 * 1000L
    return Math.round((start.startOfDay().time - now.startOfDay().time).toDouble() / dayMillis).toInt()
}
