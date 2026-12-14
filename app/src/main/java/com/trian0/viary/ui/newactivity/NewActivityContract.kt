package com.trian0.viary.ui.newactivity

import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.mvi.MviInterfaces

interface NewActivityContract {

    data class NewActivityUiState(
        val placeError: Boolean = false,
        val durationError: Boolean = false,
        val costError: Boolean = false,
        val isSaving: Boolean = false,
        val saveError: Boolean = false,
    ) : MviInterfaces.UiState

    sealed class NewActivityIntent : MviInterfaces.UiIntent {
        data class Save(
            val id: String?,
            val planId: String,
            val dayNumber: Int,
            val category: PlanActivityCategory,
            val place: String,
            val startMinutes: Int,
            val duration: String,
            val cost: String,
            val notes: String,
        ) : NewActivityIntent()

        data object ClearErrors : NewActivityIntent()
    }

    sealed class NewActivityEffect : MviInterfaces.UiEffect {
        data object Saved : NewActivityEffect()
    }
}
