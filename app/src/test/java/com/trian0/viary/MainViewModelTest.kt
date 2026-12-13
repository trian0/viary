package com.trian0.viary

import android.util.Log
import app.cash.turbine.test
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.trian0.viary.data.database.entities.ViaryEntity
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.helpers.IntroStore
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<ViaryRepository>(relaxed = true)
    private val httpClient = mockk<OkHttpClient>(relaxed = true)
    private val introStore = mockk<IntroStore>(relaxed = true)
    private lateinit var viewModel: MainViewModel

    private val fakeViaryEntity = ViaryEntity(
        id = "v1",
        name = "Em Andamento",
        origin = "Origem",
        departureTime = Date(),
        initialBudget = 0.0,
        status = Viary.ViaryStatus.IN_PROGRESS,
        finalBudget = 0.0,
        kmEnd = 0f,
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
        // fetchCountry cai no catch porque o httpClient é mock
        mockkStatic(FirebaseCrashlytics::class)
        every { FirebaseCrashlytics.getInstance() } returns mockk(relaxed = true)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        every { repository.viaryInProgress } returns flowOf(null)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `navState - inicializa como Loading`() = runTest {
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        assertEquals(SplashNavState.Loading, viewModel.navState.value)
    }

    @Test
    fun `navState - navega para Home apos o delay inicial`() = runTest {
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        viewModel.navState.test {
            awaitItem() // Loading
            val next = awaitItem()
            assertEquals(SplashNavState.NavigateToHome, next)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `keepSplashOn - inicia como true enquanto Loading`() = runTest {
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        assertTrue(viewModel.keepSplashOn.value)
    }

    @Test
    fun `hasViaryInProgress - false quando nao ha viary em andamento`() = runTest {
        every { repository.viaryInProgress } returns flowOf(null)
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        // aguarda o flow ser coletado
        viewModel.navState.test {
            awaitItem() // Loading
            awaitItem() // NavigateToHome
            cancelAndIgnoreRemainingEvents()
        }

        assertFalse(viewModel.hasViaryInProgress)
    }

    @Test
    fun `hasViaryInProgress - true quando ha viary em andamento`() = runTest {
        every { repository.viaryInProgress } returns flowOf(fakeViaryEntity)
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        viewModel.navState.test {
            awaitItem()
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(viewModel.hasViaryInProgress)
    }

    @Test
    fun `isViaryStateLoaded - fica true depois da primeira leitura do banco`() = runTest {
        every { repository.viaryInProgress } returns flowOf(null)
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        viewModel.navState.test {
            awaitItem()
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertTrue(viewModel.isViaryStateLoaded)
    }

    @Test
    fun `showIntro - true na primeira execucao sem dados`() = runTest {
        every { introStore.hasSeenIntro() } returns false
        coEvery { repository.getTotalViary() } returns 0
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        assertTrue(viewModel.showIntro.value)
    }

    @Test
    fun `navState - segue para Home mesmo se a consulta de viagens falhar`() = runTest {
        every { introStore.hasSeenIntro() } returns false
        coEvery { repository.getTotalViary() } throws IllegalStateException("db")
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        viewModel.navState.test {
            var next = awaitItem()
            if (next == SplashNavState.Loading) next = awaitItem()
            assertEquals(SplashNavState.NavigateToHome, next)
        }
        assertFalse(viewModel.showIntro.value)
    }

    @Test
    fun `showIntro - false quando a intro ja foi vista`() = runTest {
        every { introStore.hasSeenIntro() } returns true
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        assertFalse(viewModel.showIntro.value)
    }

    @Test
    fun `showIntro - false e marcada como vista para usuario que ja tem viagens`() = runTest {
        every { introStore.hasSeenIntro() } returns false
        coEvery { repository.getTotalViary() } returns 20
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        assertFalse(viewModel.showIntro.value)
        verify(exactly = 1) { introStore.markIntroSeen() }
    }

    @Test
    fun `onIntroFinished - grava que a intro foi vista e esconde a intro`() = runTest {
        every { introStore.hasSeenIntro() } returns false
        coEvery { repository.getTotalViary() } returns 0
        viewModel = MainViewModel(repository, httpClient, introStore, mainDispatcherRule.testDispatcher)

        viewModel.onIntroFinished()

        verify(exactly = 1) { introStore.markIntroSeen() }
        assertFalse(viewModel.showIntro.value)
    }
}
