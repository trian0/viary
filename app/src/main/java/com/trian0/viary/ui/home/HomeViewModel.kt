package com.trian0.viary.ui.home

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.data.repositories.toViary
import com.trian0.viary.helpers.LocationHelper
import com.trian0.viary.mvi.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ViaryRepository,
    private val locationHelper: LocationHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseViewModel<HomeContract.HomeIntent, HomeContract.HomeUiState, HomeContract.HomeEffect>() {

    companion object {
        private const val TAG = "HomeViewModel"
    }

    private var observeJob: Job? = null

    init {
        observeTrips()
    }

    override fun createInitialState(): HomeContract.HomeUiState = HomeContract.HomeUiState()

    override fun handleIntent(intent: HomeContract.HomeIntent) {
        Log.d(TAG, "handleIntent: $intent")

        when (intent) {
            is HomeContract.HomeIntent.OnFinishViary -> {
                finishViary()
            }

            is HomeContract.HomeIntent.OnDismissFinishErrorDialog -> {
                setState { copy(showFinishErrorDialog = false) }
            }

            is HomeContract.HomeIntent.OnDismissInitErrorDialog -> {
                setState { copy(showInitErrorDialog = false, isLoading = true) }
                observeTrips()
            }
        }
    }

    private fun observeTrips() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch(ioDispatcher) {
            try {
                val completed = repository.allCompleted
                    .distinctUntilChanged()
                    .map { entities ->
                        val last = entities.firstOrNull()?.toViary()
                        CompletedTrips(
                            count = entities.size,
                            greaterDistance = entities.maxOfOrNull { it.kmEnd },
                            last = last,
                            lastCheckpoint = last?.let {
                                repository.getCheckpointsByViaryId(it.id).lastOrNull()
                            },
                        )
                    }

                combine(repository.viaryInProgressWithCheckpoints, completed, ::Pair)
                    .collectIndexed { index, (inProgress, trips) ->
                        val viary = inProgress?.toViary()
                        setState {
                            copy(
                                viaryInProgress = viary,
                                distanceTraveled = viary?.kmEnd ?: 0f,
                                checkpoints = viary?.checkpoints.orEmpty(),
                                totalViary = trips.count + if (viary != null) 1 else 0,
                                greaterDistance = trips.greaterDistance,
                                lastCompletedViary = trips.last,
                                lastCompletedCheckpoint = trips.lastCheckpoint,
                                isLoading = index != 0 && isLoading,
                            )
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
                setState { copy(isLoading = false, showInitErrorDialog = true) }
            }
        }
    }

    private fun finishViary() {
        Log.d(TAG, "finishViary:")
        setState { copy(isLoading = true) }

        viewModelScope.launch {
            try {
                val viaryId = currentState.viaryInProgress?.id ?: ""
                val currentLocation = locationHelper.getCurrentLocation()
                locationHelper.flushTracking()

                repository.finishViary(
                    viaryId = viaryId,
                    status = Viary.ViaryStatus.COMPLETED,
                    latitude = currentLocation?.latitude ?: 0.0,
                    longitude = currentLocation?.longitude ?: 0.0
                )

                setState { copy(isLoading = false) }
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
                setState { copy(isLoading = false, showFinishErrorDialog = true) }
            }
        }
    }

    private class CompletedTrips(
        val count: Int,
        val greaterDistance: Float?,
        val last: Viary?,
        val lastCheckpoint: Checkpoint?,
    )
}
