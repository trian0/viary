package com.trian0.viary.ui.historical

import android.util.Log
import app.cash.turbine.test
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.repositories.ViaryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class HistoricalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ViaryRepository>(relaxed = true)
    private lateinit var viewModel: HistoricalViewModel

    private fun makeEntity(id: String) = ViaryEntity(
        id = id,
        name = "Viagem $id",
        origin = "Origem",
        departureTime = Date(),
        initialBudget = 500.0,
        status = Viary.ViaryStatus.COMPLETED,
        finalBudget = 400.0,
        kmEnd = 120f,
        selectedImage = null,
        climate = null,
        latitudeOrigin = 0.0,
        longitudeOrigin = 0.0,
        latitudeArrival = 0.0,
        longitudeArrival = 0.0,
    )

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
    }

    private fun stubCheckpoints(
        last: Map<String, Checkpoint> = emptyMap(),
        totals: Map<String, Double> = emptyMap(),
    ) {
        coEvery { repository.getLastCheckpointsOfCompleted() } returns last
        coEvery { repository.getExpenseTotalsOfCompleted() } returns totals
    }

    @Test
    fun `lista repetida nao refaz as consultas`() = runTest {
        val completed = MutableSharedFlow<List<ViaryEntity>>(replay = 1)
        val trips = listOf(makeEntity("v1"))
        completed.tryEmit(trips)
        every { repository.allCompleted } returns completed
        stubCheckpoints()
        viewModel = HistoricalViewModel(repository, mainDispatcherRule.testDispatcher)

        completed.emit(trips.map { it.copy() })

        coVerify(exactly = 1) { repository.getExpenseTotalsOfCompleted() }
    }

    @Test
    fun `ao criar - lista vazia, deve definir lastCheckpoints como vazio`() = runTest {
        every { repository.allCompleted } returns flowOf(emptyList())
        stubCheckpoints()
        viewModel = HistoricalViewModel(repository, mainDispatcherRule.testDispatcher)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.lastCheckpoints.isEmpty())
            assertTrue(state.totalSpent.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ao criar - viagem sem checkpoints, deve ter ultimo nulo e gasto zero`() = runTest {
        every { repository.allCompleted } returns flowOf(listOf(makeEntity("v1"), makeEntity("v2")))
        stubCheckpoints()
        viewModel = HistoricalViewModel(repository, mainDispatcherRule.testDispatcher)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(2, state.lastCheckpoints.size)
            assertNull(state.lastCheckpoints["v1"])
            assertEquals(0.0, state.totalSpent["v1"] ?: -1.0, 0.001)
            assertEquals(0.0, state.totalSpent["v2"] ?: -1.0, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ao criar - deve montar ultimo checkpoint e gasto total por viary`() = runTest {
        every { repository.allCompleted } returns flowOf(listOf(makeEntity("v1"), makeEntity("v2")))
        stubCheckpoints(
            last = mapOf("v1" to Checkpoint(viaryId = "v1", placeName = "Parada 2")),
            totals = mapOf("v1" to 225.5),
        )
        viewModel = HistoricalViewModel(repository, mainDispatcherRule.testDispatcher)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("Parada 2", state.lastCheckpoints["v1"]?.placeName)
            assertNull(state.lastCheckpoints["v2"])
            assertEquals(225.5, state.totalSpent["v1"] ?: -1.0, 0.001)
            assertEquals(0.0, state.totalSpent["v2"] ?: -1.0, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
