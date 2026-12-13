package com.trian0.viary.ui.viarydetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.utils.formatDistanceKm
import com.trian0.viary.data.utils.formatMoney
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import com.trian0.viary.ui.viarydetails.share.ShareViaryDialog
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.text.SimpleDateFormat

private val MapHeight = 330.dp
private val SheetOverlap = 34.dp
private val TopBarHeight = 62.dp

@Composable
fun ViaryDetailsScreen(
    viaryId: String,
    mainViewModel: MainViewModel,
    viewModel: ViaryDetailsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val country by mainViewModel.country.collectAsStateWithLifecycle()
    var showShare by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viaryId) {
        viewModel.onIntent(ViaryDetailsContract.ViaryDetailsIntent.Load(viaryId))
    }

    val viary = uiState.viary

    Box(modifier = Modifier.fillMaxSize().background(Travel.Background)) {
        when {
            uiState.isLoading -> CircularProgressIndicator(
                color = Travel.Accent,
                modifier = Modifier.align(Alignment.Center),
            )

            viary != null -> ViaryDetailsContent(
                viary = viary,
                state = uiState,
                currencySymbol = country.symbol,
            )

            else -> Text(
                text = stringResource(R.string.viary_details_screen_not_found),
                style = TravelType.SectionTitle,
                color = Travel.Muted,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            DetailsRoundButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.viary_details_screen_back_button),
                onClick = onNavigateBack,
            )
            if (viary?.status == Viary.ViaryStatus.COMPLETED) {
                DetailsRoundButton(
                    icon = Icons.Default.Share,
                    contentDescription = stringResource(R.string.share_dialog_title),
                    onClick = { showShare = true },
                    modifier = Modifier.testTag("share_viary"),
                )
            }
        }
    }

    if (showShare && viary != null) {
        ShareViaryDialog(
            viary = viary,
            checkpoints = uiState.checkpoints,
            durationFormatted = uiState.durationFormatted,
            route = uiState.route,
            currencySymbol = country.symbol,
            cover = (viary.selectedImage
                ?: uiState.allPhotos.firstOrNull())?.let(::detailsImageModel),
            onDismiss = { showShare = false },
        )
    }
}

@Composable
private fun ViaryDetailsContent(
    viary: Viary,
    state: ViaryDetailsContract.ViaryDetailsUiState,
    currencySymbol: String,
) {
    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { SimpleDateFormat("MMM dd", locale) }
    val context = LocalContext.current
    val resources = LocalResources.current
    val timeFormat = remember(context) { android.text.format.DateFormat.getTimeFormat(context) }
    val departurePoint = stringResource(R.string.viary_details_screen_departure_point)
    val destination = stringResource(R.string.viary_details_screen_destination_default)
    var expandedIndex by rememberSaveable { mutableIntStateOf(0) }

    val stops = remember(viary, state.checkpoints, timeFormat, currencySymbol, locale, departurePoint, destination, resources) {
        buildLogStops(
            viary = viary,
            checkpoints = state.checkpoints,
            timeFormat = timeFormat,
            departurePoint = departurePoint,
            destination = destination,
            kickerFor = { resources.getString(R.string.viary_details_checkpoint_kicker, it) },
            format = { formatMoney(it, currencySymbol, locale) },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val sheetMinHeight = maxHeight - (MapHeight - SheetOverlap)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .testTag("viary_details"),
        ) {
            ViaryMap(
                viary = viary,
                checkpoints = state.checkpoints,
                route = state.route,
                modifier = Modifier.fillMaxWidth().height(MapHeight),
                topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + TopBarHeight,
                bottomInset = SheetOverlap,
            )

            Column(
                modifier = Modifier
                    .pullUp(SheetOverlap)
                    .fillMaxWidth()
                    .heightIn(min = sheetMinHeight)
                    .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                    .background(White)
                    .padding(horizontal = 22.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
            ) {
                SheetHandle()

                DetailsHeader(
                    name = viary.name,
                    subtitle = headerSubtitle(viary, state.checkpoints, dateFormat),
                )

                Row(
                    modifier = Modifier.padding(top = 16.dp).height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DetailsStatTile(
                        label = stringResource(R.string.viary_details_stat_distance),
                        value = formatDistanceKm(viary.kmEnd, locale),
                        modifier = Modifier.weight(1f),
                    )
                    DetailsStatTile(
                        label = stringResource(R.string.viary_details_stat_spent),
                        value = formatMoney(state.checkpoints.sumOf { it.expense }, currencySymbol, locale),
                        highlighted = true,
                        modifier = Modifier.weight(1f),
                    )
                    DetailsStatTile(
                        label = stringResource(R.string.viary_details_stat_duration),
                        value = state.durationFormatted,
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(
                    text = stringResource(R.string.viary_details_screen_checkpoints_log),
                    style = TravelType.SectionTitle.copy(fontSize = 19.sp),
                    color = Travel.Ink,
                    modifier = Modifier.padding(top = 20.dp),
                )
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    stops.forEachIndexed { index, stop ->
                        DetailsLogCard(
                            stop = stop,
                            expanded = index == expandedIndex,
                            onToggle = { expandedIndex = if (index == expandedIndex) -1 else index },
                        )
                    }
                }

                if (state.allPhotos.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.viary_details_screen_gallery_title),
                        style = TravelType.SectionTitle.copy(fontSize = 19.sp),
                        color = Travel.Ink,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                    DetailsPhotoStrip(
                        photos = state.allPhotos,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 16.dp)
            .size(width = 40.dp, height = 4.dp)
            .clip(CircleShape)
            .background(Travel.Handle),
    )
}

@Composable
private fun headerSubtitle(
    viary: Viary,
    checkpoints: List<Checkpoint>,
    dateFormat: SimpleDateFormat,
): String {
    val departure = viary.departureTime?.let { dateFormat.format(it) }.orEmpty()
    val arrival = checkpoints.lastOrNull()?.time?.let { dateFormat.format(it) }.orEmpty()
    val dateRange = when {
        departure.isNotEmpty() && arrival.isNotEmpty() && departure != arrival -> "$departure - $arrival"
        else -> departure
    }
    val origin = if (viary.origin.isNotEmpty()) {
        stringResource(R.string.viary_details_screen_origin_prefix, viary.origin)
    } else {
        ""
    }
    return listOf(origin, dateRange).filter { it.isNotEmpty() }.joinToString(" • ")
}

private fun buildLogStops(
    viary: Viary,
    checkpoints: List<Checkpoint>,
    timeFormat: DateFormat,
    departurePoint: String,
    destination: String,
    kickerFor: (Int) -> String,
    format: (Double) -> String,
): List<DetailsLogStop> {
    val hasArrival = viary.latitudeArrival != 0.0 || viary.longitudeArrival != 0.0

    return buildList {
        add(
            DetailsLogStop(
                kicker = departurePoint,
                title = viary.origin.ifEmpty { departurePoint },
                time = viary.departureTime?.let { timeFormat.format(it) },
                spent = null,
                image = null,
            )
        )
        checkpoints.forEachIndexed { index, cp ->
            add(
                DetailsLogStop(
                    kicker = kickerFor(index + 1),
                    title = cp.placeName,
                    time = timeFormat.format(cp.time),
                    spent = format(cp.expense),
                    image = cp.imageUri ?: cp.images.firstOrNull(),
                )
            )
        }
        if (hasArrival) {
            add(DetailsLogStop(kicker = "", title = destination, time = null, spent = null, image = null))
        }
    }
}

private fun Modifier.pullUp(amount: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = amount.roundToPx()
    layout(placeable.width, placeable.height - pull) { placeable.place(0, -pull) }
}
