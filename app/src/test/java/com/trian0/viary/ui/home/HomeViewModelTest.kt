package com.trian0.viary.ui.home

import android.util.Log
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.database.entities.CheckpointEntity
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.models.ViaryWithCheckpoints
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.helpers.LocationHelper
import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ViaryRepository>(relaxed = true)
    private val locationHelper = mockk<LocationHelper>(relaxed = true)
    private lateinit var viewModel: HomeViewModel

    private val fakeViaryEntity = ViaryEntity(
        id = "viary-1",
        name = "Viagem Teste",
        origin = "São Paulo",
        departureTime = Date(),
        initialBudget = 1000.0,
        status = Viary.ViaryStatus.IN_PROGRESS,
        finalBudget = 0.0,
        kmEnd = 0f,
        selectedImage = null,
        climate = null,
        latitudeOrigin = -23.5,
        longitudeOrigin = -46.6,
        latitudeArrival = 0.0,
        longitudeArrival = 0.0,
    )

    @Before
    fun setup() {
        mockkStatic(Log::class)
        mockkStatic(FirebaseCrashlytics::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        every { FirebaseCrashlytics.getInstance() } returns mockk(relaxed = true)
        every { repository.viaryInProgressWithCheckpoints } returns flowOf(null)
        every { repository.allCompleted } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun createViewModel() {
        viewModel = HomeViewModel(
            repository,
            locationHelper,
            mainDispatcherRule.testDispatcher,
        )
    }

    private val state get() = viewModel.uiState.value

    private fun inProgress(entity: ViaryEntity = fakeViaryEntity, vararg stops: CheckpointEntity) =
        ViaryWithCheckpoints(entity, stops.toList())

    private fun completed(id: String, km: Float) =
        fakeViaryEntity.copy(id = id, kmEnd = km, status = Viary.ViaryStatus.COMPLETED)

    @Test
    fun `sem viary em andamento, deve definir isLoading como false`() = runTest {
        createViewModel()

        assertNull(state.viaryInProgress)
        assertFalse(state.isLoading)
    }

    @Test
    fun `com viary em andamento, deve carregar viary e checkpoints`() = runTest {
        val stop = CheckpointEntity(viaryId = "viary-1", placeName = "Parada 1")
        every { repository.viaryInProgressWithCheckpoints } returns flowOf(inProgress(stops = arrayOf(stop)))
        createViewModel()

        assertEquals("Viagem Teste", state.viaryInProgress?.name)
        assertEquals(1, state.checkpoints.size)
        assertFalse(state.isLoading)
    }

    @Test
    fun `total, maior distancia e ultima viagem derivam das listas`() = runTest {
        val checkpoint = Checkpoint(viaryId = "a", placeName = "Ubatuba")
        every { repository.viaryInProgressWithCheckpoints } returns flowOf(inProgress())
        every { repository.allCompleted } returns flowOf(listOf(completed("a", 10f), completed("b", 42f)))
        coEvery { repository.getCheckpointsByViaryId("a") } returns listOf(checkpoint)
        createViewModel()

        assertEquals(3, state.totalViary)
        assertEquals(42f, state.greaterDistance)
        assertEquals("a", state.lastCompletedViary?.id)
        assertEquals("Ubatuba", state.lastCompletedCheckpoint?.placeName)
    }

    @Test
    fun `distanceTraveled acompanha o kmEnd gravado pelo servico de rastreio`() = runTest {
        val viaryFlow = MutableStateFlow(inProgress())
        every { repository.viaryInProgressWithCheckpoints } returns viaryFlow
        createViewModel()

        viaryFlow.value = inProgress(fakeViaryEntity.copy(kmEnd = 1.5f))

        assertEquals(1.5f, state.distanceTraveled)
    }

    @Test
    fun `lista de concluidas repetida nao consulta o ultimo checkpoint de novo`() = runTest {
        val completedFlow = MutableSharedFlow<List<ViaryEntity>>(replay = 1)
        val trips = listOf(completed("a", 10f))
        completedFlow.tryEmit(trips)
        every { repository.allCompleted } returns completedFlow
        createViewModel()

        completedFlow.emit(trips.map { it.copy() })

        coVerify(exactly = 1) { repository.getCheckpointsByViaryId("a") }
    }

    @Test
    fun `erro na carga mostra o dialog e fechar recarrega`() = runTest {
        every { repository.viaryInProgressWithCheckpoints } throws RuntimeException("erro de banco")
        createViewModel()

        assertTrue(state.showInitErrorDialog)
        assertFalse(state.isLoading)

        every { repository.viaryInProgressWithCheckpoints } returns flowOf(inProgress())
        viewModel.onIntent(HomeContract.HomeIntent.OnDismissInitErrorDialog)

        assertFalse(state.showInitErrorDialog)
        assertEquals("Viagem Teste", state.viaryInProgress?.name)
    }

    @Test
    fun `OnFinishViary com sucesso deve encerrar o loading e refletir o banco`() = runTest {
        val viaryFlow = MutableStateFlow<ViaryWithCheckpoints?>(inProgress())
        every { repository.viaryInProgressWithCheckpoints } returns viaryFlow
        coEvery { repository.finishViary(any(), any(), any(), any(), any()) } answers { viaryFlow.value = null }
        createViewModel()

        viewModel.onIntent(HomeContract.HomeIntent.OnFinishViary)

        assertNull(state.viaryInProgress)
        assertFalse(state.isLoading)
    }

    @Test
    fun `OnFinishViary entrega o lote pendente antes de concluir a viagem`() = runTest {
        createViewModel()

        viewModel.onIntent(HomeContract.HomeIntent.OnFinishViary)

        coVerifyOrder {
            locationHelper.flushTracking()
            repository.finishViary(any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `OnFinishViary com falha deve mostrar o dialog e permitir fechar`() = runTest {
        coEvery { repository.finishViary(any(), any(), any(), any(), any()) } throws RuntimeException("falha")
        createViewModel()

        viewModel.onIntent(HomeContract.HomeIntent.OnFinishViary)

        assertTrue(state.showFinishErrorDialog)
        assertFalse(state.isLoading)

        viewModel.onIntent(HomeContract.HomeIntent.OnDismissFinishErrorDialog)

        assertFalse(state.showFinishErrorDialog)
    }
}
