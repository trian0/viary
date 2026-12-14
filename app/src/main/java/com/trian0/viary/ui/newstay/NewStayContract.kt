package com.trian0.viary.ui.newstay

import com.trian0.viary.mvi.MviInterfaces

interface NewStayContract {

    data class NewStayUiState(
        val nameError: Boolean = false,
        val isSaving: Boolean = false,
        val saveError: Boolean = false,
    ) : MviInterfaces.UiState

    sealed class NewStayIntent : MviInterfaces.UiIntent {
        data class Save(
            val id: String?,
            val planId: String,
            val name: String,
            val address: String,
            val checkInMinutes: Int?,
            val confirmation: String,
        ) : NewStayIntent()

        data object ClearErrors : NewStayIntent()
    }

    sealed class NewStayEffect : MviInterfaces.UiEffect {
        data object Saved : NewStayEffect()
    }
}
