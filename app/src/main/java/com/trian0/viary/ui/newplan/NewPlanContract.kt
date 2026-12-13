package com.trian0.viary.ui.newplan

import com.trian0.viary.mvi.MviInterfaces
import java.util.Date

interface NewPlanContract {

    data class NewPlanUiState(
        val nameError: Boolean = false,
        val datesError: Boolean = false,
        val isSaving: Boolean = false,
        val saveError: Boolean = false,
    ) : MviInterfaces.UiState

    sealed class NewPlanIntent : MviInterfaces.UiIntent {
        data class Save(
            val name: String,
            val origin: String,
            val destination: String,
            val startDate: Date?,
            val endDate: Date?,
        ) : NewPlanIntent()

        data object ClearErrors : NewPlanIntent()
    }

    sealed class NewPlanEffect : MviInterfaces.UiEffect {
        data object Saved : NewPlanEffect()
    }
}
