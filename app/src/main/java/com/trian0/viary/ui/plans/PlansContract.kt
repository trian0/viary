package com.trian0.viary.ui.plans

import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.mvi.MviInterfaces

interface PlansContract {

    enum class Filter { UPCOMING, DRAFTS }

    data class PlansUiState(
        val filter: Filter = Filter.UPCOMING,
        val upcoming: List<PlanEntity> = emptyList(),
        val drafts: List<PlanEntity> = emptyList(),
        val plannedDays: Map<String, Int> = emptyMap(),
        val isLoading: Boolean = true,
    ) : MviInterfaces.UiState

    sealed class PlansIntent : MviInterfaces.UiIntent {
        data class SelectFilter(val filter: Filter) : PlansIntent()
    }

    sealed class PlansEffect : MviInterfaces.UiEffect
}
