package com.trian0.viary.ui.newactivity

import app.cash.turbine.test
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.data.models.PlanActivityCategory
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

class NewActivityViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PlanRepository>(relaxed = true)
    private val viewModel by lazy { NewActivityViewModel(repository) }

    private fun save(
        place: String = " Porto ",
        duration: String = "1h 30m",
        cost: String = "80,50",
        notes: String = "  reserva 123 ",
        id: String? = null,
    ) = viewModel.onIntent(
        NewActivityContract.NewActivityIntent.Save(
            id = id, planId = "p1", dayNumber = 2, category = PlanActivityCategory.FOOD,
            place = place, startMinutes = 750, duration = duration, cost = cost, notes = notes,
        )
    )

    @Test
    fun `blank place flags error and does not save`() = runTest {
        save(place = "  ")

        assertTrue(viewModel.currentState.placeError)
        coVerify(exactly = 0) { repository.saveActivity(any()) }
    }

    @Test
    fun `invalid duration or cost flag errors and do not save`() = runTest {
        save(duration = "abc", cost = "x")

        assertTrue(viewModel.currentState.durationError)
        assertTrue(viewModel.currentState.costError)
        coVerify(exactly = 0) { repository.saveActivity(any()) }
    }

    @Test
    fun `saves a trimmed activity with parsed duration and cost then emits saved`() = runTest {
        val saved = slot<PlanActivityEntity>()
        viewModel.effect.test {
            save()

            assertEquals(NewActivityContract.NewActivityEffect.Saved, awaitItem())
        }

        coVerify { repository.saveActivity(capture(saved)) }
        with(saved.captured) {
            assertEquals("p1", planId)
            assertEquals(2, dayNumber)
            assertEquals("Porto", place)
            assertEquals(90, durationMinutes)
            assertEquals(80.5, cost!!, 0.0)
            assertEquals("reserva 123", notes)
        }
    }

    @Test
    fun `optional fields left blank are stored as null`() = runTest {
        val saved = slot<PlanActivityEntity>()
        viewModel.effect.test {
            save(duration = "", cost = "", notes = " ")
            awaitItem()
        }

        coVerify { repository.saveActivity(capture(saved)) }
        assertNull(saved.captured.durationMinutes)
        assertNull(saved.captured.cost)
        assertNull(saved.captured.notes)
    }

    @Test
    fun `clear errors resets validation flags`() = runTest {
        save(place = "")
        assertTrue(viewModel.currentState.placeError)

        viewModel.onIntent(NewActivityContract.NewActivityIntent.ClearErrors)

        assertFalse(viewModel.currentState.placeError)
    }

    @Test
    fun `a failing save reopens the button and flags the error`() = runTest {
        coEvery { repository.saveActivity(any()) } throws IllegalStateException("db")

        save()

        assertFalse(viewModel.currentState.isSaving)
        assertTrue(viewModel.currentState.saveError)
    }

    @Test
    fun `a second save while saving is ignored`() = runTest {
        coEvery { repository.saveActivity(any()) } coAnswers { kotlinx.coroutines.awaitCancellation() }

        save()
        save()

        coVerify(exactly = 1) { repository.saveActivity(any()) }
    }

    @Test
    fun `editing keeps the id so the activity is replaced, not duplicated`() = runTest {
        val saved = slot<PlanActivityEntity>()
        viewModel.effect.test {
            save(id = "a1", place = "Outro lugar")
            awaitItem()
        }

        coVerify { repository.saveActivity(capture(saved)) }
        assertEquals("a1", saved.captured.id)
        assertEquals("Outro lugar", saved.captured.place)
        assertEquals(2, saved.captured.dayNumber)
    }
}
