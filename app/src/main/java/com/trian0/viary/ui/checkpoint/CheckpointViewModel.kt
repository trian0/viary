package com.trian0.viary.ui.checkpoint

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import com.google.firebase.crashlytics.FirebaseCrashlytics
import androidx.lifecycle.viewModelScope
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.GeoPoint
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.data.repositories.toViary
import com.trian0.viary.helpers.LocationHelper
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CheckpointViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ViaryRepository,
    private val locationHelper: LocationHelper,
) : BaseViewModel<CheckpointContract.CheckpointIntent, CheckpointContract.CheckpointUiState, CheckpointContract.CheckpointEffect>() {

    companion object {
        private const val TAG = "CheckpointViewModel"
        private const val KEY_CHECKPOINT_NAME = "checkpointName"
        private const val KEY_CHECKPOINT_BUDGET = "checkpointBudget"
        private const val LOCATION_INTERVAL_MS = 3_000L
    }

    init {
        val restoredName: String = savedStateHandle[KEY_CHECKPOINT_NAME] ?: ""
        val restoredBudget: String = savedStateHandle[KEY_CHECKPOINT_BUDGET] ?: ""

        if (restoredName.isNotEmpty() || restoredBudget.isNotEmpty()) {
            setState {
                copy(
                    checkpointName = restoredName,
                    checkpointBudget = restoredBudget,
                )
            }
        }

        viewModelScope.launch {
            locationHelper.locationUpdates(LOCATION_INTERVAL_MS)
                .catch { Log.d(TAG, "Sem localizacao ao vivo", it) }
                .collect { location ->
                    setState { copy(currentLocation = GeoPoint(location.latitude, location.longitude)) }
                }
        }

        viewModelScope.launch {
            try {
                val viary = repository.viaryInProgress.first()?.toViary()
                val accumulated = repository.getCheckpointsByViaryId(viary?.id ?: "")
                    .sumOf { it.expense }
                val remaining = (viary?.initialBudget ?: 0.0) - accumulated

                setState {
                    copy(
                        viaryName = viary?.name ?: "",
                        viaryId = viary?.id ?: "",
                        initialBudget = viary?.initialBudget ?: 0.0,
                        accumulatedExpense = accumulated,
                        remainingBudget = remaining,
                        previewAccumulated = accumulated,
                        previewRemaining = remaining
                    )
                }
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
            }
        }
    }

    override fun createInitialState() = CheckpointContract.CheckpointUiState()

    override fun handleIntent(intent: CheckpointContract.CheckpointIntent) {
        Log.d(TAG, "handleIntent: $intent")

        when (intent) {
            is CheckpointContract.CheckpointIntent.OnCheckpointNameChanged -> {
                savedStateHandle[KEY_CHECKPOINT_NAME] = intent.name
                setState {
                    copy(checkpointName = intent.name, checkpointNameError = false)
                }
            }

            is CheckpointContract.CheckpointIntent.OnCheckpointBudgetChanged -> {
                savedStateHandle[KEY_CHECKPOINT_BUDGET] = intent.budget
                val expense = intent.budget
                    .filter { it.isDigit() }
                    .toLongOrNull() ?: 0L
                val expenseValue = expense / 100.0

                val newAccumulated = currentState.accumulatedExpense + expenseValue
                val newRemaining = currentState.initialBudget - newAccumulated

                setState {
                    copy(
                        checkpointBudget = intent.budget,
                        checkpointBudgetError = false,
                        currentExpense = expenseValue,
                        previewAccumulated = newAccumulated,
                        previewRemaining = newRemaining
                    )
                }
            }

            is CheckpointContract.CheckpointIntent.OnSaveCheckpointClicked -> {
                saveCheckpoint()
            }

            is CheckpointContract.CheckpointIntent.OnImageAdded -> {
                if (intent.uri in currentState.capturedImages) return
                setState {
                    copy(capturedImages = capturedImages + intent.uri)
                }
            }

            is CheckpointContract.CheckpointIntent.OnImageRemoved -> {
                setState {
                    copy(capturedImages = capturedImages - intent.uri)
                }
            }

            is CheckpointContract.CheckpointIntent.OnDismissErrorDialog -> {
                setState {
                    copy(showErrorDialog = false)
                }
            }
        }
    }

    private fun saveCheckpoint() {
        viewModelScope.launch {
            try {
                if (!validateFields()) {
                    return@launch
                }

                setState { copy(isLoading = true) }

                val state = currentState

                val expense = state.checkpointBudget
                    .filter { it.isDigit() }
                    .toLongOrNull() ?: 0L
                val expenseValue = expense / 100.0

                val newAccumulated = state.accumulatedExpense + expenseValue
                val newRemaining = state.initialBudget - newAccumulated

                val location = locationHelper.getCurrentLocation()
                val checkpoint = Checkpoint(
                    viaryId = state.viaryId,
                    placeName = state.checkpointName,
                    expense = expenseValue,
                    latitude = location?.latitude ?: 0.0,
                    longitude = location?.longitude ?: 0.0,
                )

                repository.saveCheckpoint(checkpoint, state.capturedImages)

                savedStateHandle.remove<String>(KEY_CHECKPOINT_NAME)
                savedStateHandle.remove<String>(KEY_CHECKPOINT_BUDGET)

                setState {
                    copy(
                        accumulatedExpense = newAccumulated,
                        remainingBudget = newRemaining,
                        isLoading = false,
                        showSuccessDialog = true,
                    )
                }

                setEffect { CheckpointContract.CheckpointEffect.CheckpointSavedSuccessfully }

                Log.d(TAG, "Checkpoint criado com sucesso: $checkpoint")
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
                Log.d(TAG, "Erro ao criar checkpoint", e)
                setState { copy(isLoading = false, showErrorDialog = true) }
                setEffect {
                    CheckpointContract.CheckpointEffect.ShowError(
                        e.message ?: "Erro ao criar checkpoint"
                    )
                }
            }
        }
    }

    private fun validateFields(): Boolean {
        val state = currentState
        var isValid = true

        if (state.checkpointName.isBlank()) {
            setState { copy(checkpointNameError = true) }
            isValid = false
        }

        if (state.checkpointBudget.isBlank()) {
            setState { copy(checkpointBudgetError = true) }
            isValid = false
        }

        return isValid
    }
}
