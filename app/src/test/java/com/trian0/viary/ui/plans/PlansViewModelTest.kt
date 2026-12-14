package com.trian0.viary.ui.plans

import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.dao.PlannedDay
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.repositories.PlanRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Calendar
import java.util.Date

class PlansViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val upcomingFlow = MutableStateFlow<List<PlanEntity>>(emptyList())
    private val draftsFlow = MutableStateFlow<List<PlanEntity>>(emptyList())
    private val plannedDaysFlow = MutableStateFlow<List<PlannedDay>>(emptyList())
    private val repository = mockk<PlanRepository> {
        every { upcoming(any()) } returns upcomingFlow
        every { drafts } returns draftsFlow
        every { plannedDays } returns plannedDaysFlow
    }

    private fun plan(name: String, start: Date? = Date()) = PlanEntity(
        name = name, origin = "A", destination = "B",
        startDate = start, endDate = null, coverImage = null, createdAt = Date(),
    )

    @Test
    fun `stops loading after first emission`() {
        val viewModel = PlansViewModel(repository)
        assertFalse(viewModel.currentState.isLoading)
        assertTrue(viewModel.currentState.upcoming.isEmpty())
    }

    @Test
    fun `exposes upcoming and drafts from repository`() {
        val viewModel = PlansViewModel(repository)
        upcomingFlow.value = listOf(plan("Paraty"))
        draftsFlow.value = listOf(plan("Rascunho", start = null))

        assertEquals(listOf("Paraty"), viewModel.currentState.upcoming.map { it.name })
        assertEquals(listOf("Rascunho"), viewModel.currentState.drafts.map { it.name })
    }

    @Test
    fun `counts planned days only inside the plan period`() {
        val viewModel = PlansViewModel(repository)
        val start = Date()
        val featured = plan("Paraty", start).copy(id = "p1", endDate = start)
        upcomingFlow.value = listOf(featured)
        plannedDaysFlow.value = listOf(PlannedDay("p1", 1), PlannedDay("p1", 4), PlannedDay("other", 1))

        assertEquals(mapOf("p1" to 1), viewModel.currentState.plannedDays)
    }

    @Test
    fun `select filter updates current filter`() {
        val viewModel = PlansViewModel(repository)
        upcomingFlow.value = listOf(plan("Paraty"))
        draftsFlow.value = listOf(plan("Rascunho", start = null))

        viewModel.onIntent(PlansContract.PlansIntent.SelectFilter(PlansContract.Filter.DRAFTS))

        assertEquals(PlansContract.Filter.DRAFTS, viewModel.currentState.filter)
    }

    @Test
    fun `daysUntil counts calendar days ignoring time of day`() {
        val now = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 12, 23, 30) }.time
        val start = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24, 6, 0) }.time

        assertEquals(12, daysUntil(start, now))
        assertEquals(0, daysUntil(now, now))
        assertEquals(-1, daysUntil(Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 11, 9, 0) }.time, now))
    }
}
