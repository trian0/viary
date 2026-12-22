package com.trian0.viary.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.utils.elapsedTime
import com.trian0.viary.ui.components.checkpointTimeline
import com.trian0.viary.ui.components.ErrorDialog
import com.trian0.viary.ui.plans.components.DashedActionButton
import com.trian0.viary.ui.plans.components.PlansAdStrip
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    mainViewModel: MainViewModel,
    viewModel: HomeViewModel = koinViewModel(),
    onNavigateCheckpoint: () -> Unit = {},
    onNavigateCreate: () -> Unit = {},
    onNavigateHistorical: () -> Unit = {},
    onNavigateViaryDetails: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val country by mainViewModel.country.collectAsStateWithLifecycle()

    if (uiState.showFinishErrorDialog) {
        ErrorDialog(
            labelSubtitle = R.string.dialog_error_finish_home_screen_subtitle,
            onDismiss = {
                viewModel.onIntent(HomeContract.HomeIntent.OnDismissFinishErrorDialog)
            }
        )
    }

    if (uiState.showInitErrorDialog) {
        ErrorDialog(
            labelSubtitle = R.string.dialog_error_init_home_screen_subtitle,
            onDismiss = {
                viewModel.onIntent(HomeContract.HomeIntent.OnDismissInitErrorDialog)
            }
        )
    }

    HomeScreenView(
        modifier = Modifier.fillMaxSize(),
        viaryInProgress = uiState.viaryInProgress,
        totalViary = uiState.totalViary,
        isLoading = uiState.isLoading,
        distanceTraveled = uiState.distanceTraveled,
        greaterDistance = uiState.greaterDistance,
        checkpoints = uiState.checkpoints,
        symbol = country.symbol,
        lastCompletedViary = uiState.lastCompletedViary,
        lastCompletedCheckpoint = uiState.lastCompletedCheckpoint,
        onFinishViary = {
            viewModel.onIntent(HomeContract.HomeIntent.OnFinishViary)
        },
        onNavigateCheckpoint = onNavigateCheckpoint,
        onNavigateCreate = onNavigateCreate,
        onNavigateHistorical = onNavigateHistorical,
        onNavigateViaryDetails = onNavigateViaryDetails,
        bottomContent = { PlansAdStrip(modifier = Modifier.padding(top = 16.dp)) },
    )
}

@Composable
fun HomeScreenView(
    modifier: Modifier = Modifier,
    viaryInProgress: Viary?,
    totalViary: Int = 0,
    isLoading: Boolean = true,
    distanceTraveled: Float? = 0f,
    greaterDistance: Float? = 0f,
    checkpoints: List<Checkpoint> = emptyList(),
    symbol: String = "",
    lastCompletedViary: Viary? = null,
    lastCompletedCheckpoint: Checkpoint? = null,
    onFinishViary: () -> Unit = {},
    onNavigateCheckpoint: () -> Unit = {},
    onNavigateCreate: () -> Unit = {},
    onNavigateHistorical: () -> Unit = {},
    onNavigateViaryDetails: (String) -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_list"),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 16.dp),
    ) {
        if (isLoading) {
            item(contentType = "skeleton") { HomeScreenSkeleton() }
        } else if (viaryInProgress != null) {
            item(contentType = "in_progress") {
                Column {
                    InProgressViary(
                        viaryName = viaryInProgress.name,
                        viaryDepartureTime = viaryInProgress.departureTime,
                        distanceTraveled = distanceTraveled,
                        onFinishViary = onFinishViary,
                        onNavigateCheckpoint = onNavigateCheckpoint,
                    )
                }
            }
            if (checkpoints.isNotEmpty()) checkpointTimeline(checkpoints, symbol)
        } else {
            item(contentType = "overview") {
                Column {
                    HomeOverview(
                        totalViary = totalViary,
                        greaterDistance = greaterDistance,
                        lastCompletedViary = lastCompletedViary,
                        lastCompletedCheckpoint = lastCompletedCheckpoint,
                        onNavigateCreate = onNavigateCreate,
                        onNavigateHistorical = onNavigateHistorical,
                        onNavigateViaryDetails = onNavigateViaryDetails,
                    )
                }
            }
        }

        item(contentType = "bottom") { bottomContent() }
    }
}

@Composable
private fun HomeOverview(
    totalViary: Int,
    greaterDistance: Float?,
    lastCompletedViary: Viary?,
    lastCompletedCheckpoint: Checkpoint?,
    onNavigateCreate: () -> Unit,
    onNavigateHistorical: () -> Unit,
    onNavigateViaryDetails: (String) -> Unit,
) {
    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }

    HomeHeader()

    if (totalViary == 0 && lastCompletedViary == null) {
        HomeEmptyState(onStart = onNavigateCreate, modifier = Modifier.padding(top = 20.dp))
        return
    }

    HomeStatsRow(
        totalViary = totalViary,
        greaterDistance = greaterDistance,
        modifier = Modifier.padding(top = 18.dp),
    )

    if (lastCompletedViary != null) {
        val destination = lastCompletedCheckpoint?.placeName?.takeIf { it.isNotBlank() }
            ?: lastCompletedViary.origin

        SectionHeader(
            title = stringResource(R.string.home_last_trip_section),
            actionLabel = stringResource(R.string.home_see_all),
            onAction = onNavigateHistorical,
            modifier = Modifier.padding(top = 20.dp),
        )
        LastTripHero(
            viary = lastCompletedViary,
            destination = destination,
            dateLabel = lastCompletedViary.departureTime?.let(dateFormat::format),
            onOpen = { onNavigateViaryDetails(lastCompletedViary.id) },
            modifier = Modifier.padding(top = 14.dp),
        )
    }

    NewViaryRow(
        onClick = onNavigateCreate,
        modifier = Modifier.padding(top = 14.dp),
    )
}

@Composable
fun InProgressViary(
    viaryName: String,
    viaryDepartureTime: Date?,
    distanceTraveled: Float? = 0f,
    onFinishViary: () -> Unit = {},
    onNavigateCheckpoint: () -> Unit = {},
) {
    HomeHeader()

    Text(
        modifier = Modifier.padding(top = 20.dp),
        text = stringResource(R.string.home_screen_viary_in_progress_title),
        style = TravelType.MetaStrong,
        color = Travel.Accent,
    )
    Text(
        modifier = Modifier.padding(top = 2.dp),
        text = viaryName,
        style = TravelType.CardTitle,
        color = Travel.Ink,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )

    LiveStatsRow(
        departureTime = viaryDepartureTime,
        distanceTraveled = distanceTraveled,
        modifier = Modifier.padding(top = 16.dp),
    )

    TravelPrimaryButton(
        label = stringResource(R.string.home_screen_add_checkpoint_button),
        onClick = onNavigateCheckpoint,
        modifier = Modifier.padding(top = 20.dp),
    )

    DashedActionButton(
        label = stringResource(R.string.home_screen_end_viary_button),
        onClick = onFinishViary,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun LiveStatsRow(departureTime: Date?, distanceTraveled: Float?, modifier: Modifier = Modifier) {
    val departure = remember(departureTime) { departureTime ?: Date() }
    var elapsed by remember(departure) { mutableStateOf(departure.elapsedTime()) }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(departure, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                elapsed = departure.elapsedTime()
                delay(1000L.milliseconds)
            }
        }
    }

    InProgressStatsRow(elapsed = elapsed, distanceTraveled = distanceTraveled, modifier = modifier)
}

@Preview(showBackground = true, locale = "pt")
@Preview(showBackground = true, locale = "es")
@Preview(showBackground = true, locale = "fr")
@Preview(showBackground = true)
@Composable
fun HomeScreenWithViaryPreview() {
    HomeScreenView(
        viaryInProgress = Viary(
            name = "Rota do Sol",
            origin = "Salvador",
            departureTime = Date(),
            initialBudget = 0.0,
            kmEnd = 0f,
            status = Viary.ViaryStatus.IN_PROGRESS,
            climate = "CLOUDY",
            selectedImage = null
        ),
        isLoading = false,
    )
}

@Preview(showBackground = true, locale = "pt")
@Preview(showBackground = true, locale = "es")
@Preview(showBackground = true, locale = "fr")
@Preview(showBackground = true)
@Composable
fun HomeScreenWithoutViaryPreview() {
    HomeScreenView(viaryInProgress = null, isLoading = false)
}

@Preview(showBackground = true, locale = "pt")
@Preview(showBackground = true, locale = "es")
@Preview(showBackground = true, locale = "fr")
@Preview(showBackground = true)
@Composable
fun HomeScreenWithLastTripPreview() {
    HomeScreenView(
        viaryInProgress = null,
        isLoading = false,
        totalViary = 1,
        greaterDistance = 547f,
        lastCompletedViary = Viary(
            name = "Rota da Costa Verde",
            origin = "São Paulo",
            departureTime = Date(),
            initialBudget = 0.0,
            kmEnd = 547f,
            status = Viary.ViaryStatus.COMPLETED,
            climate = "SUNNY",
            selectedImage = null
        ),
        lastCompletedCheckpoint = Checkpoint(placeName = "Ubatuba"),
    )
}
