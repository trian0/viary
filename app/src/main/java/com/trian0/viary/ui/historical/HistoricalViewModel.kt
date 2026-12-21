package com.trian0.viary.ui.historical

import android.util.Log
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class HistoricalViewModel(
    private val repository: ViaryRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseViewModel<HistoricalContract.HistoricalIntent, HistoricalContract.HistoricalUiState, HistoricalContract.HistoricalEffect>() {

    companion object {
        private const val TAG = "HistoricalViewModel"
    }

    val completedPaged = repository.completedPaged().cachedIn(viewModelScope)

    init {
        observeLastCheckpoints()
    }

    override fun createInitialState(): HistoricalContract.HistoricalUiState =
        HistoricalContract.HistoricalUiState()

    override fun handleIntent(intent: HistoricalContract.HistoricalIntent) {
        Log.d(TAG, "handleIntent: $intent")
    }

    private fun observeLastCheckpoints() {
        viewModelScope.launch(ioDispatcher) {
            try {
                repository.allCompleted.distinctUntilChanged().collect { entities ->
                    val lastCheckpoints = repository.getLastCheckpointsOfCompleted()
                    val expenseTotals = repository.getExpenseTotalsOfCompleted()
                    val ids = entities.map { it.id }
                    setState {
                        copy(
                            lastCheckpoints = ids.associateWith { lastCheckpoints[it] },
                            totalSpent = ids.associateWith { expenseTotals[it] ?: 0.0 },
                        )
                    }
                }
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
            }
        }
    }
}
