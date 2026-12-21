package com.trian0.viary

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.trian0.viary.data.models.Country
import com.trian0.viary.data.repositories.ViaryRepository
import com.trian0.viary.data.utils.currencySymbolFor
import com.trian0.viary.helpers.CountryStore
import com.trian0.viary.helpers.IntroStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Currency
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

sealed class SplashNavState {
    data object Loading : SplashNavState()
    data object NavigateToHome : SplashNavState()
}

class MainViewModel(
    private val repository: ViaryRepository,
    private val httpClient: OkHttpClient,
    private val introStore: IntroStore,
    private val countryStore: CountryStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _showIntro = MutableStateFlow(false)
    val showIntro: StateFlow<Boolean> = _showIntro.asStateFlow()
    private val _navState = MutableStateFlow<SplashNavState>(SplashNavState.Loading)
    val navState: StateFlow<SplashNavState> = _navState.asStateFlow()
    var hasViaryInProgress by mutableStateOf(false)
        private set
    var isViaryStateLoaded by mutableStateOf(false)
        private set
    private val _currencyData = MutableStateFlow(countryStore.load() ?: countryFromLocale())
    val country: StateFlow<Country> = _currencyData.asStateFlow()

    val keepSplashOn: StateFlow<Boolean> = _navState.map {
        it is SplashNavState.Loading
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true
    )

    init {
        viewModelScope.launch {
            checkInitialSetup()
            fetchCountry()
        }

        viewModelScope.launch {
            repository.viaryInProgress.collect { viary ->
                hasViaryInProgress = viary != null
                isViaryStateLoaded = true
            }
        }
    }

    fun onIntroFinished() {
        introStore.markIntroSeen()
        _showIntro.value = false
    }

    private suspend fun checkInitialSetup() {
        _showIntro.value = try {
            withContext(ioDispatcher) { shouldShowIntro() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            false
        }
        delay(50.milliseconds)
        _navState.value = SplashNavState.NavigateToHome
    }

    private suspend fun shouldShowIntro(): Boolean {
        if (introStore.hasSeenIntro()) return false
        if (repository.getTotalViary() > 0) {
            introStore.markIntroSeen()
            return false
        }
        return true
    }

    private fun fetchCountry() {
        viewModelScope.launch(ioDispatcher) {
            try {
                val request = Request.Builder()
                    .url("http://ip-api.com/json/?fields=countryCode,currency")
                    .build()
                val body = httpClient.newCall(request).execute().use { it.body?.string() }
                    ?: error("Resposta vazia do servico de moeda")
                val json = JSONObject(body)

                val currency = json.getString("currency")
                val countryCode = json.getString("countryCode")
                val country = Country(
                    currency = currency,
                    countryCode = countryCode,
                    symbol = currencySymbolFor(currency, countryCode),
                    loading = false
                )

                _currencyData.value = country
                countryStore.save(country)
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                e.printStackTrace()
            }
        }
    }
}

private fun countryFromLocale(locale: Locale = Locale.getDefault()): Country = runCatching {
    val currency = Currency.getInstance(locale).currencyCode
    Country(
        currency = currency,
        countryCode = locale.country,
        symbol = currencySymbolFor(currency, locale.country),
        loading = false,
    )
}.getOrDefault(Country(loading = false))
