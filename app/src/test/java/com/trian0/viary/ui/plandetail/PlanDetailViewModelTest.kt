package com.trian0.viary.ui.plandetail

import app.cash.turbine.test
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.dao.CategoryCost
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.data.repositories.PlanRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.util.Date

class PlanDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val planFlow = MutableStateFlow<PlanEntity?>(null)
    private val activitiesFlow = MutableStateFlow<List<PlanActivityEntity>>(emptyList())
    private val costsFlow = MutableStateFlow<List<CategoryCost>>(emptyList())
    private val staysFlow = MutableStateFlow<List<PlanStayEntity>>(emptyList())
    private val repository = mockk<PlanRepository>(relaxed = true) {
        every { plan("p") } returns planFlow
        every { activities("p") } returns activitiesFlow
        every { costByCategory("p") } returns costsFlow
        every { stays("p") } returns staysFlow
    }

    private fun plan() = PlanEntity(
        id = "p", name = "Paraty", origin = "SP", destination = "Paraty",
        startDate = null, endDate = null, coverImage = null, createdAt = Date(), manualDays = 2,
    )

    @Test
    fun `builds days, count and total from the repository`() {
        val viewModel = PlanDetailViewModel("p", repository)
        planFlow.value = plan()
        activitiesFlow.value = listOf(
            PlanActivityEntity(
                planId = "p", dayNumber = 1, category = PlanActivityCategory.FOOD,
                place = "Porto", startMinutes = 720, durationMinutes = null, cost = 80.0, notes = null,
            )
        )
        costsFlow.value = listOf(CategoryCost(PlanActivityCategory.FOOD, 80.0), CategoryCost(PlanActivityCategory.FUEL, 20.0))

        val state = viewModel.currentState
        assertFalse(state.isLoading)
        assertEquals(2, state.days.size)
        assertEquals(1, state.activityCount)
        assertEquals(100.0, state.totalCost, 0.0)
    }

    @Test
    fun `missing plan stays null after loading`() {
        val viewModel = PlanDetailViewModel("p", repository)

        assertFalse(viewModel.currentState.isLoading)
        assertNull(viewModel.currentState.plan)
    }

    @Test
    fun `toggling the open day collapses it and a new tap opens another`() {
        val viewModel = PlanDetailViewModel("p", repository)

        viewModel.onIntent(PlanDetailContract.PlanDetailIntent.ToggleDay(1))
        assertNull(viewModel.currentState.expandedDay)

        viewModel.onIntent(PlanDetailContract.PlanDetailIntent.ToggleDay(2))
        assertEquals(2, viewModel.currentState.expandedDay)
    }

    @Test
    fun `select tab updates the current tab`() {
        val viewModel = PlanDetailViewModel("p", repository)

        viewModel.onIntent(PlanDetailContract.PlanDetailIntent.SelectTab(PlanDetailContract.Tab.BUDGET))

        assertEquals(PlanDetailContract.Tab.BUDGET, viewModel.currentState.tab)
    }

    @Test
    fun `add day grows the manual days of a plan without dates`() {
        val viewModel = PlanDetailViewModel("p", repository)
        planFlow.value = plan()

        viewModel.onIntent(PlanDetailContract.PlanDetailIntent.AddDay)

        coVerify { repository.setManualDays("p", 3) }
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `delete plan removes it and emits deleted`() = runTest {
        val viewModel = PlanDetailViewModel("p", repository)
        planFlow.value = plan()

        viewModel.effect.test {
            viewModel.onIntent(PlanDetailContract.PlanDetailIntent.DeletePlan)

            assertEquals(PlanDetailContract.PlanDetailEffect.Deleted, awaitItem())
        }
        coVerify { repository.delete("p") }
    }

    @Test
    fun `exposes stays and deletes one through the repository`() {
        val viewModel = PlanDetailViewModel("p", repository)
        planFlow.value = plan()
        staysFlow.value = listOf(PlanStayEntity(id = "s1", planId = "p", name = "Pousada", address = null, checkInMinutes = null, confirmation = null))

        assertEquals(listOf("s1"), viewModel.currentState.stays.map { it.id })

        viewModel.onIntent(PlanDetailContract.PlanDetailIntent.DeleteStay("s1"))

        coVerify { repository.deleteStay("s1") }
    }
}
