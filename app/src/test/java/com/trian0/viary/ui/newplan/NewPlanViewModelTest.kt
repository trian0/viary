package com.trian0.viary.ui.newplan

import app.cash.turbine.test
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.data.repositories.PlanRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Date

class NewPlanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PlanRepository>(relaxed = true)
    private val viewModel by lazy { NewPlanViewModel(repository) }
    private val day = 24 * 60 * 60 * 1000L
    private val start = Date(1_800_000_000_000)

    private fun save(
        name: String = "Paraty",
        startDate: Date? = start,
        endDate: Date? = Date(start.time + 2 * day),
    ) = viewModel.onIntent(
        NewPlanContract.NewPlanIntent.Save(name, " SP ", " Paraty ", startDate, endDate)
    )

    @Test
    fun `blank name flags error and does not save`() = runTest {
        save(name = "  ")

        assertTrue(viewModel.currentState.nameError)
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `end before start flags dates error`() = runTest {
        save(endDate = Date(start.time - day))

        assertTrue(viewModel.currentState.datesError)
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `end date without start flags dates error`() = runTest {
        save(startDate = null)

        assertTrue(viewModel.currentState.datesError)
        coVerify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `clear errors resets validation flags`() = runTest {
        save(name = "")
        assertTrue(viewModel.currentState.nameError)

        viewModel.onIntent(NewPlanContract.NewPlanIntent.ClearErrors)

        assertFalse(viewModel.currentState.nameError)
        assertFalse(viewModel.currentState.datesError)
    }

    @Test
    fun `valid plan is trimmed saved and emits Saved`() = runTest {
        viewModel.effect.test {
            save()

            assertEquals(NewPlanContract.NewPlanEffect.Saved, awaitItem())
        }
        val saved = slot<PlanEntity>()
        coVerify { repository.save(capture(saved)) }
        assertEquals("SP", saved.captured.origin)
        assertEquals("Paraty", saved.captured.destination)
        assertFalse(viewModel.currentState.nameError)
    }

    @Test
    fun `failed save shows error, releases the button and does not emit Saved`() = runTest {
        coEvery { repository.save(any()) } throws IllegalStateException("db")

        viewModel.effect.test {
            save()

            expectNoEvents()
        }
        assertTrue(viewModel.currentState.saveError)
        assertFalse(viewModel.currentState.isSaving)
    }

    @Test
    fun `second save while one is running is ignored`() = runTest {
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        coEvery { repository.save(any()) } coAnswers { gate.await() }

        save()
        save()
        gate.complete(Unit)

        coVerify(exactly = 1) { repository.save(any()) }
    }

    @Test
    fun `plan without dates is saved as draft`() = runTest {
        viewModel.effect.test {
            save(startDate = null, endDate = null)
            awaitItem()
        }
        val saved = slot<PlanEntity>()
        coVerify { repository.save(capture(saved)) }
        assertNull(saved.captured.startDate)
    }
}
