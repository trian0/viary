package com.trian0.viary.ui.plandetail

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.database.dao.CategoryCost
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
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
                repository.stays(planId),
            ) { plan, activities, costs, stays ->
                Snapshot(plan, plan?.let { buildPlanDays(it, activities) }.orEmpty(), costs, stays)
            }.collect { snapshot ->
                if (snapshot.plan == null && deleted) return@collect
                setState {
                    copy(plan = snapshot.plan, days = snapshot.days, costs = snapshot.costs, stays = snapshot.stays, isLoading = false)
                }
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
            is PlanDetailContract.PlanDetailIntent.DeleteStay ->
                viewModelScope.launch { repository.deleteStay(intent.id) }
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

    private class Snapshot(
        val plan: PlanEntity?,
        val days: List<PlanDay>,
        val costs: List<CategoryCost>,
        val stays: List<PlanStayEntity>,
    )
}
