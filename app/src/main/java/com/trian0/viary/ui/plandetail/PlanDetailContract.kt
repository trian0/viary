package com.trian0.viary.ui.plandetail

import com.trian0.viary.data.database.dao.CategoryCost
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.mvi.MviInterfaces

interface PlanDetailContract {

    enum class Tab { ITINERARY, STAY, BUDGET }

    data class PlanDetailUiState(
        val plan: PlanEntity? = null,
        val days: List<PlanDay> = emptyList(),
        val costs: List<CategoryCost> = emptyList(),
        val stays: List<PlanStayEntity> = emptyList(),
        val tab: Tab = Tab.ITINERARY,
        val expandedDay: Int? = 1,
        val isLoading: Boolean = true,
    ) : MviInterfaces.UiState {
        val activityCount: Int get() = days.sumOf { it.activities.size }
        val totalCost: Double get() = costs.sumOf { it.total }
    }

    sealed class PlanDetailIntent : MviInterfaces.UiIntent {
        data class SelectTab(val tab: Tab) : PlanDetailIntent()
        data class ToggleDay(val number: Int) : PlanDetailIntent()
        data object AddDay : PlanDetailIntent()
        data object DeletePlan : PlanDetailIntent()
        data class DeleteStay(val id: String) : PlanDetailIntent()
    }

    sealed class PlanDetailEffect : MviInterfaces.UiEffect {
        data object Deleted : PlanDetailEffect()
    }
}
