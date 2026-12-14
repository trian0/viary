package com.trian0.viary

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.trian0.viary.data.database.dao.CategoryCost
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.repositories.PlanRepository
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.helpers.LocationHelper
import com.trian0.viary.ui.create.CreateContract
import com.trian0.viary.ui.create.CreateViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class CreateViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ViaryRepository>(relaxed = true)
    private val locationHelper = mockk<LocationHelper>(relaxed = true)
    private val planRepository = mockk<PlanRepository>(relaxed = true)
    private val savedStateHandle = SavedStateHandle()
    private lateinit var viewModel: CreateViewModel

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        viewModel = CreateViewModel(savedStateHandle, repository, locationHelper, planRepository)
    }

    @Test
    fun `quando todos os campos estao validos, deve criar a viagem com sucesso`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            viewModel.onIntent(CreateContract.CreateIntent.OnViaryNameChanged("Viagem de Férias"))
            assertEquals("Viagem de Férias", awaitItem().viaryName)

            viewModel.onIntent(CreateContract.CreateIntent.OnDepartureLocationChanged("São Paulo"))
            assertEquals("São Paulo", awaitItem().departureLocation)

            viewModel.onIntent(CreateContract.CreateIntent.OnCurrentBudgetChanged("100.5"))
            assertEquals("100.5", awaitItem().currentBudget)

            viewModel.onIntent(CreateContract.CreateIntent.OnStartTripClicked)

            val finalState = expectMostRecentItem()
            assert(finalState.showSuccessDialog)
        }
    }

    private fun plan() = PlanEntity(
        id = "p", name = "Paraty", origin = "São Paulo", destination = "Paraty",
        startDate = null, endDate = null, coverImage = null, createdAt = Date(), manualDays = 2,
    )

    private fun viewModelForPlan(handle: SavedStateHandle, costs: List<CategoryCost>): CreateViewModel {
        every { planRepository.plan("p") } returns flowOf(plan())
        every { planRepository.costByCategory("p") } returns flowOf(costs)
        return CreateViewModel(handle, repository, locationHelper, planRepository)
    }

    @Test
    fun `com plano, preenche nome, origem e orcamento estimado`() = runTest {
        val costs = listOf(CategoryCost(PlanActivityCategory.FOOD, 120.5), CategoryCost(PlanActivityCategory.DRIVE, 250.0))
        val planViewModel = viewModelForPlan(SavedStateHandle(mapOf("planId" to "p")), costs)

        planViewModel.effect.test {
            assertEquals(CreateContract.CreateEffect.Prefill("Paraty", "São Paulo", "37050"), awaitItem())
        }
    }

    @Test
    fun `com plano sem custos, orcamento vem vazio`() = runTest {
        val planViewModel = viewModelForPlan(SavedStateHandle(mapOf("planId" to "p")), emptyList())

        planViewModel.effect.test {
            assertEquals(CreateContract.CreateEffect.Prefill("Paraty", "São Paulo", ""), awaitItem())
        }
    }

    @Test
    fun `com estado restaurado, nao sobrescreve o que o usuario digitou`() = runTest {
        val handle = SavedStateHandle(mapOf("planId" to "p", "viaryName" to "Meu nome"))
        val planViewModel = viewModelForPlan(handle, emptyList())

        planViewModel.effect.test { expectNoEvents() }
        assertEquals("Meu nome", planViewModel.currentState.viaryName)
    }

    @Test
    fun `sem plano, nao emite preenchimento`() = runTest {
        viewModel.effect.test { expectNoEvents() }
    }

    @Test
    fun `clima padrao deve ser SUNNY`() {
        assertEquals(Viary.ViaryClimate.SUNNY.name, viewModel.currentState.climate)
    }

    @Test
    fun `quando o nome da viagem estiver vazio, deve retornar erro de validacao`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            viewModel.onIntent(CreateContract.CreateIntent.OnStartTripClicked)
            val stateWithError = awaitItem()

            assert(stateWithError.viaryNameError)
            expectNoEvents()
        }
    }

    @Test
    fun `quando a localização inicial estiver vazia, deve retornar erro de validacao`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            viewModel.onIntent(CreateContract.CreateIntent.OnStartTripClicked)
            val stateWithError = awaitItem()

            assert(stateWithError.departureLocationError)
            expectNoEvents()
        }
    }

    @Test
    fun `quando o orçamento inicial estiver vazio, deve retornar erro de validacao`() = runTest {
        viewModel.uiState.test {
            awaitItem()

            viewModel.onIntent(CreateContract.CreateIntent.OnStartTripClicked)
            val stateWithError = awaitItem()

            assert(stateWithError.currentBudgetError)
            expectNoEvents()
        }
    }
}