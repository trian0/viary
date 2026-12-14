package com.trian0.viary.ui.planday

import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.data.repositories.PlanRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.util.Date

class PlanDayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val planFlow = MutableStateFlow<PlanEntity?>(
        PlanEntity(
            id = "p", name = "Paraty", origin = "SP", destination = "Paraty",
            startDate = null, endDate = null, coverImage = null, createdAt = Date(), manualDays = 3,
        )
    )
    private val activitiesFlow = MutableStateFlow<List<PlanActivityEntity>>(emptyList())
    private val repository = mockk<PlanRepository>(relaxed = true) {
        every { plan("p") } returns planFlow
        every { activities("p") } returns activitiesFlow
    }

    private fun activity(day: Int, cost: Double?) = PlanActivityEntity(
        planId = "p", dayNumber = day, category = PlanActivityCategory.FOOD,
        place = "x", startMinutes = 600, durationMinutes = null, cost = cost, notes = null,
    )

    @Test
    fun `starts on the requested day and sums its costs`() {
        val viewModel = PlanDayViewModel("p", 2, repository)
        activitiesFlow.value = listOf(activity(2, 80.0), activity(2, null), activity(1, 500.0))

        assertEquals(2, viewModel.currentState.selectedDay)
        assertEquals(80.0, viewModel.currentState.dayCost, 0.0)
        assertEquals(2, viewModel.currentState.day?.activities?.size)
    }

    @Test
    fun `go to day stays inside the plan days`() {
        val viewModel = PlanDayViewModel("p", 1, repository)

        viewModel.onIntent(PlanDayContract.PlanDayIntent.GoToDay(9))
        assertEquals(3, viewModel.currentState.selectedDay)

        viewModel.onIntent(PlanDayContract.PlanDayIntent.GoToDay(0))
        assertEquals(1, viewModel.currentState.selectedDay)
    }

    @Test
    fun `delete activity goes to the repository`() {
        val viewModel = PlanDayViewModel("p", 1, repository)

        viewModel.onIntent(PlanDayContract.PlanDayIntent.DeleteActivity("a1"))

        coVerify { repository.deleteActivity("a1") }
    }

    @Test
    fun `missing plan has no current day`() {
        planFlow.value = null
        val viewModel = PlanDayViewModel("p", 1, repository)

        assertNull(viewModel.currentState.day)
    }
}
