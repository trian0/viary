package com.trian0.viary.ui.planday

import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.mvi.MviInterfaces
import com.trian0.viary.ui.plandetail.PlanDay

interface PlanDayContract {

    data class PlanDayUiState(
        val plan: PlanEntity? = null,
        val days: List<PlanDay> = emptyList(),
        val selectedDay: Int = 1,
        val isLoading: Boolean = true,
    ) : MviInterfaces.UiState {
        val day: PlanDay? get() = days.getOrNull(selectedDay - 1)
        val dayCost: Double get() = day?.activities?.sumOf { it.cost ?: 0.0 } ?: 0.0
    }

    sealed class PlanDayIntent : MviInterfaces.UiIntent {
        data class GoToDay(val number: Int) : PlanDayIntent()
        data class DeleteActivity(val id: String) : PlanDayIntent()
    }

    sealed class PlanDayEffect : MviInterfaces.UiEffect
}
