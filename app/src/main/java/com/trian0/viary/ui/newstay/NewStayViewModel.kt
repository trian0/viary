package com.trian0.viary.ui.newstay

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

class NewStayViewModel(
    private val repository: PlanRepository,
) : BaseViewModel<NewStayContract.NewStayIntent, NewStayContract.NewStayUiState, NewStayContract.NewStayEffect>() {

    override fun createInitialState() = NewStayContract.NewStayUiState()

    override fun handleIntent(intent: NewStayContract.NewStayIntent) {
        when (intent) {
            is NewStayContract.NewStayIntent.Save -> save(intent)
            NewStayContract.NewStayIntent.ClearErrors -> setState { copy(nameError = false, saveError = false, isSaving = false) }
        }
    }

    private fun save(intent: NewStayContract.NewStayIntent.Save) {
        if (currentState.isSaving) return
        val nameError = intent.name.isBlank()
        setState { copy(nameError = nameError) }
        if (nameError) return

        val stay = PlanStayEntity(
            id = intent.id ?: UUID.randomUUID().toString(),
            planId = intent.planId,
            name = intent.name.trim(),
            address = intent.address.trim().ifEmpty { null },
            checkInMinutes = intent.checkInMinutes,
            confirmation = intent.confirmation.trim().ifEmpty { null },
        )
        setState { copy(isSaving = true, saveError = false) }
        viewModelScope.launch {
            try {
                repository.saveStay(stay)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setState { copy(isSaving = false, saveError = true) }
                return@launch
            }
            setState { copy(isSaving = false) }
            setEffect { NewStayContract.NewStayEffect.Saved }
        }
    }
}
