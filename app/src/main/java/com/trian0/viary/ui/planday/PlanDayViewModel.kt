package com.trian0.viary.ui.planday

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import com.trian0.viary.ui.plandetail.buildPlanDays
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PlanDayViewModel(
    planId: String,
    firstDay: Int,
    private val repository: PlanRepository,
) : BaseViewModel<PlanDayContract.PlanDayIntent, PlanDayContract.PlanDayUiState, PlanDayContract.PlanDayEffect>() {

    init {
        setState { copy(selectedDay = firstDay) }
        viewModelScope.launch {
            combine(repository.plan(planId), repository.activities(planId)) { plan, activities ->
                plan to plan?.let { buildPlanDays(it, activities) }.orEmpty()
            }.collect { (plan, days) ->
                setState { copy(plan = plan, days = days, isLoading = false) }
            }
        }
    }

    override fun createInitialState() = PlanDayContract.PlanDayUiState()

    override fun handleIntent(intent: PlanDayContract.PlanDayIntent) {
        when (intent) {
            is PlanDayContract.PlanDayIntent.GoToDay -> setState {
                copy(selectedDay = intent.number.coerceIn(1, days.size.coerceAtLeast(1)))
            }
            is PlanDayContract.PlanDayIntent.DeleteActivity ->
                viewModelScope.launch { repository.deleteActivity(intent.id) }
        }
    }
}
