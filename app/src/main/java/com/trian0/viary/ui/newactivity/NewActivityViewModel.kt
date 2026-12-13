package com.trian0.viary.ui.newactivity

import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID

class NewActivityViewModel(
    private val repository: PlanRepository,
) : BaseViewModel<NewActivityContract.NewActivityIntent, NewActivityContract.NewActivityUiState, NewActivityContract.NewActivityEffect>() {

    override fun createInitialState() = NewActivityContract.NewActivityUiState()

    override fun handleIntent(intent: NewActivityContract.NewActivityIntent) {
        when (intent) {
            is NewActivityContract.NewActivityIntent.Save -> save(intent)
            NewActivityContract.NewActivityIntent.ClearErrors ->
                setState { copy(placeError = false, durationError = false, costError = false, saveError = false, isSaving = false) }
        }
    }

    private fun save(intent: NewActivityContract.NewActivityIntent.Save) {
        if (currentState.isSaving) return
        val duration = parseDuration(intent.duration)
        val cost = parseCost(intent.cost)
        val placeError = intent.place.isBlank()
        val durationError = intent.duration.isNotBlank() && duration == null
        val costError = intent.cost.isNotBlank() && cost == null
        setState { copy(placeError = placeError, durationError = durationError, costError = costError) }
        if (placeError || durationError || costError) return

        val activity = PlanActivityEntity(
            id = intent.id ?: UUID.randomUUID().toString(),
            planId = intent.planId,
            dayNumber = intent.dayNumber,
            category = intent.category,
            place = intent.place.trim(),
            startMinutes = intent.startMinutes,
            durationMinutes = duration,
            cost = cost,
            notes = intent.notes.trim().ifEmpty { null },
        )
        setState { copy(isSaving = true, saveError = false) }
        viewModelScope.launch {
            try {
                repository.saveActivity(activity)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setState { copy(isSaving = false, saveError = true) }
                return@launch
            }
            setState { copy(isSaving = false) }
            setEffect { NewActivityContract.NewActivityEffect.Saved }
        }
    }
}
