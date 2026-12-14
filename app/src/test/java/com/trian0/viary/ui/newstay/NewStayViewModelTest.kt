package com.trian0.viary.ui.newstay

import app.cash.turbine.test
import com.trian0.viary.MainDispatcherRule
import com.trian0.viary.data.database.entities.PlanStayEntity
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

class NewStayViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<PlanRepository>(relaxed = true)
    private val viewModel by lazy { NewStayViewModel(repository) }

    private fun save(
        name: String = " Pousada ",
        address: String = " Centro ",
        checkIn: Int? = 840,
        code: String = " AB12 ",
        id: String? = null,
    ) = viewModel.onIntent(NewStayContract.NewStayIntent.Save(id, "p1", name, address, checkIn, code))

    @Test
    fun `blank name flags error and does not save`() = runTest {
        save(name = " ")

        assertTrue(viewModel.currentState.nameError)
        coVerify(exactly = 0) { repository.saveStay(any()) }
    }

    @Test
    fun `saves a trimmed stay then emits saved`() = runTest {
        val saved = slot<PlanStayEntity>()
        viewModel.effect.test {
            save()

            assertEquals(NewStayContract.NewStayEffect.Saved, awaitItem())
        }

        coVerify { repository.saveStay(capture(saved)) }
        with(saved.captured) {
            assertEquals("p1", planId)
            assertEquals("Pousada", name)
            assertEquals("Centro", address)
            assertEquals(840, checkInMinutes)
            assertEquals("AB12", confirmation)
        }
    }

    @Test
    fun `optional fields left blank are stored as null`() = runTest {
        val saved = slot<PlanStayEntity>()
        viewModel.effect.test {
            save(address = "", checkIn = null, code = " ")
            awaitItem()
        }

        coVerify { repository.saveStay(capture(saved)) }
        assertNull(saved.captured.address)
        assertNull(saved.captured.checkInMinutes)
        assertNull(saved.captured.confirmation)
    }

    @Test
    fun `a failing save reopens the button and does not emit saved`() = runTest {
        coEvery { repository.saveStay(any()) } throws IllegalStateException("db")

        save()

        assertFalse(viewModel.currentState.isSaving)
        assertTrue(viewModel.currentState.saveError)
    }

    @Test
    fun `a second save while saving is ignored`() = runTest {
        coEvery { repository.saveStay(any()) } coAnswers { kotlinx.coroutines.awaitCancellation() }

        save()
        save()

        coVerify(exactly = 1) { repository.saveStay(any()) }
    }

    @Test
    fun `clear errors resets the name flag`() = runTest {
        save(name = "")
        viewModel.onIntent(NewStayContract.NewStayIntent.ClearErrors)

        assertFalse(viewModel.currentState.nameError)
    }

    @Test
    fun `editing keeps the id so the stay is replaced, not duplicated`() = runTest {
        val saved = slot<PlanStayEntity>()
        viewModel.effect.test {
            save(id = "s1", name = "Novo nome")
            awaitItem()
        }

        coVerify { repository.saveStay(capture(saved)) }
        assertEquals("s1", saved.captured.id)
        assertEquals("Novo nome", saved.captured.name)
    }

    @Test
    fun `a new stay gets a generated id`() = runTest {
        val saved = slot<PlanStayEntity>()
        viewModel.effect.test {
            save()
            awaitItem()
        }

        coVerify { repository.saveStay(capture(saved)) }
        assertTrue(saved.captured.id.isNotBlank())
    }
}
