package com.trian0.viary.ui.newplan

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.launch
import java.util.Date

class NewPlanViewModel(
    private val repository: PlanRepository,
) : BaseViewModel<NewPlanContract.NewPlanIntent, NewPlanContract.NewPlanUiState, NewPlanContract.NewPlanEffect>() {

    override fun createInitialState() = NewPlanContract.NewPlanUiState()

    override fun handleIntent(intent: NewPlanContract.NewPlanIntent) {
        when (intent) {
            is NewPlanContract.NewPlanIntent.Save -> save(intent)
            NewPlanContract.NewPlanIntent.ClearErrors -> setState { copy(nameError = false, datesError = false) }
        }
    }

    private fun save(intent: NewPlanContract.NewPlanIntent.Save) {
        val nameError = intent.name.isBlank()
        val datesError = intent.endDate != null &&
            (intent.startDate == null || intent.endDate.before(intent.startDate))
        setState { copy(nameError = nameError, datesError = datesError) }
        if (nameError || datesError) return

        setState { copy(isSaving = true) }
        viewModelScope.launch {
            repository.save(
                PlanEntity(
                    name = intent.name.trim(),
                    origin = intent.origin.trim(),
                    destination = intent.destination.trim(),
                    startDate = intent.startDate,
                    endDate = intent.endDate,
                    coverImage = null,
                    createdAt = Date(),
                )
            )
            setState { copy(isSaving = false) }
            setEffect { NewPlanContract.NewPlanEffect.Saved }
        }
    }
}
