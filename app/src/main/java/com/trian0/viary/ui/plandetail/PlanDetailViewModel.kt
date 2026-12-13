package com.trian0.viary.ui.plandetail

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PlanDetailViewModel(
    private val planId: String,
    private val repository: PlanRepository,
) : BaseViewModel<PlanDetailContract.PlanDetailIntent, PlanDetailContract.PlanDetailUiState, PlanDetailContract.PlanDetailEffect>() {

    private var deleted = false

    init {
        viewModelScope.launch {
            combine(
                repository.plan(planId),
                repository.activities(planId),
                repository.costByCategory(planId),
            ) { plan, activities, costs ->
                Triple(plan, plan?.let { buildPlanDays(it, activities) }.orEmpty(), costs)
            }.collect { (plan, days, costs) ->
                if (plan == null && deleted) return@collect
                setState { copy(plan = plan, days = days, costs = costs, isLoading = false) }
            }
        }
    }

    override fun createInitialState() = PlanDetailContract.PlanDetailUiState()

    override fun handleIntent(intent: PlanDetailContract.PlanDetailIntent) {
        when (intent) {
            is PlanDetailContract.PlanDetailIntent.SelectTab -> setState { copy(tab = intent.tab) }
            is PlanDetailContract.PlanDetailIntent.ToggleDay -> setState {
                copy(expandedDay = if (expandedDay == intent.number) null else intent.number)
            }
            PlanDetailContract.PlanDetailIntent.AddDay -> addDay()
            PlanDetailContract.PlanDetailIntent.DeletePlan -> deletePlan()
        }
    }

    private fun addDay() {
        val state = currentState
        val plan = state.plan ?: return
        if (plan.startDate != null) return
        viewModelScope.launch { repository.setManualDays(planId, state.days.size + 1) }
    }

    private fun deletePlan() {
        deleted = true
        viewModelScope.launch {
            repository.delete(planId)
            setEffect { PlanDetailContract.PlanDetailEffect.Deleted }
        }
    }
}
