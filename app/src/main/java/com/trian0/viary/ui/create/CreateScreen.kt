package com.trian0.viary.ui.create

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.data.models.Viary
import com.trian0.viary.ui.components.ErrorDialog
import com.trian0.viary.ui.components.RequestLocationPermission
import com.trian0.viary.ui.components.ShimmerEffect
import com.trian0.viary.ui.components.SuccessDialog
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private val WeatherOptions = listOf(
    Viary.ViaryClimate.SUNNY to Icons.Outlined.WbSunny,
    Viary.ViaryClimate.CLOUDY to Icons.Outlined.Cloud,
    Viary.ViaryClimate.RAINY to Icons.Outlined.WaterDrop,
    Viary.ViaryClimate.CHILLY to Icons.Outlined.AcUnit,
)

private val ScreenPadding = 22.dp

@Composable
fun CreateScreen(
    mainViewModel: MainViewModel,
    viewModel: CreateViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val country by mainViewModel.country.collectAsStateWithLifecycle()

    if (country.loading) {
        CreateScreenSkeleton()
        return
    }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val initial = viewModel.currentState
    val viaryNameState = rememberTextFieldState(initialText = initial.viaryName)
    val locateState = rememberTextFieldState(initialText = initial.departureLocation)
    val budgetState = rememberTextFieldState(initialText = initial.currentBudget)

    var showPermissionDialog by remember { mutableStateOf(false) }

    if (showPermissionDialog) {
        RequestLocationPermission(
            onDismiss = { showPermissionDialog = false }
        )
    }

    // snapshotFlow keeps the text reads out of composition, so typing doesn't recompose the screen
    LaunchedEffect(viaryNameState, locateState, budgetState) {
        launch {
            snapshotFlow { viaryNameState.text.toString() }.collect {
                viewModel.onIntent(CreateContract.CreateIntent.OnViaryNameChanged(it))
            }
        }
        launch {
            snapshotFlow { locateState.text.toString() }.collect {
                viewModel.onIntent(CreateContract.CreateIntent.OnDepartureLocationChanged(it))
            }
        }
        launch {
            snapshotFlow { budgetState.text.toString() }.collect {
                viewModel.onIntent(CreateContract.CreateIntent.OnCurrentBudgetChanged(it))
            }
        }
    }

    val tripSuccessMessage = stringResource(R.string.create_screen_trip_started_message)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CreateContract.CreateEffect.TripCreatedSuccessfully -> {
                    Toast.makeText(context, tripSuccessMessage, Toast.LENGTH_SHORT)
                        .show()
                }

                is CreateContract.CreateEffect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }

                is CreateContract.CreateEffect.Prefill -> {
                    // the plan loads asynchronously, so never overwrite what the user already typed
                    if (viaryNameState.text.isEmpty()) viaryNameState.setTextAndPlaceCursorAtEnd(effect.name)
                    if (locateState.text.isEmpty()) locateState.setTextAndPlaceCursorAtEnd(effect.origin)
                    if (budgetState.text.isEmpty()) budgetState.setTextAndPlaceCursorAtEnd(effect.budgetDigits)
                }
            }
        }
    }

    if (uiState.showSuccessDialog) {
        SuccessDialog(
            labelTitle = stringResource(R.string.dialog_success_create_screen_title),
            labelSubtitle = stringResource(R.string.dialog_success_create_screen_subtitle),
            labelConfirm = stringResource(R.string.dialog_success_create_screen_button_message),
            onConfirm = onNavigateBack
        )
    }

    if (uiState.showErrorDialog) {
        ErrorDialog(
            labelSubtitle = R.string.dialog_error_create_screen_subtitle,
            onDismiss = {
                viewModel.onIntent(CreateContract.CreateIntent.OnDismissErrorDialog)
            }
        )
    }

    CreateScreenView(
        modifier = Modifier,
        viaryName = viaryNameState,
        viaryNameError = uiState.viaryNameError,
        locate = locateState,
        locateError = uiState.departureLocationError,
        budget = budgetState,
        budgetError = uiState.currentBudgetError,
        currentCoverImagePath = uiState.coverImagePath,
        onCoverImageSelected = { uri ->
            viewModel.onIntent(CreateContract.CreateIntent.OnCoverImageSelected(uri))
        },
        onStartTripClicked = {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                viewModel.onIntent(CreateContract.CreateIntent.OnStartTripClicked)
            } else {
                showPermissionDialog = true
            }
        },
        onNavigateBack = onNavigateBack,
        isLoading = uiState.isLoading,
        selectedClimate = uiState.climate,
        onClimateSelected = { climate ->
            viewModel.onIntent(CreateContract.CreateIntent.OnClimateChanged(climate.name))
        },
        symbol = country.symbol
    )
}

@Composable
fun CreateScreenView(
    modifier: Modifier,
    viaryName: TextFieldState = rememberTextFieldState(),
    viaryNameError: Boolean = false,
    locate: TextFieldState = rememberTextFieldState(),
    locateError: Boolean = false,
    budget: TextFieldState = rememberTextFieldState(),
    budgetError: Boolean = false,
    currentCoverImagePath: String? = null,
    onCoverImageSelected: (Uri) -> Unit = {},
    onStartTripClicked: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    isLoading: Boolean = false,
    selectedClimate: String = Viary.ViaryClimate.SUNNY.name,
    onClimateSelected: (Viary.ViaryClimate) -> Unit = {},
    symbol: String = "",
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        CreateHeader(onClose = onNavigateBack)

        CoverPhotoButton(
            title = stringResource(R.string.create_screen_image_picker_title),
            subtitle = stringResource(R.string.create_screen_image_picker_subtitle),
            selectedTitle = stringResource(R.string.create_screen_image_picker_selected_title),
            selectedSubtitle = stringResource(R.string.create_screen_image_picker_selected_subtitle),
            currentImagePath = currentCoverImagePath,
            onImageSelected = onCoverImageSelected,
            modifier = Modifier
                .padding(horizontal = ScreenPadding)
                .padding(top = 18.dp),
        )

        Column(
            modifier = Modifier
                .padding(horizontal = ScreenPadding)
                .padding(top = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                FieldLabel(stringResource(R.string.create_screen_name_label))
                PillTextField(
                    state = viaryName,
                    placeholder = stringResource(R.string.create_screen_name_placeholder),
                    isError = viaryNameError,
                    outlined = true,
                )
            }
            Column {
                FieldLabel(stringResource(R.string.create_screen_origin_name_label))
                PillTextField(
                    state = locate,
                    placeholder = stringResource(R.string.create_screen_origin_name_placeholder),
                    isError = locateError,
                    outlined = true,
                    leadingIcon = Icons.Outlined.LocationOn,
                )
            }
            Column {
                FieldLabel(stringResource(R.string.create_screen_budget_label))
                BudgetField(state = budget, symbol = symbol, isError = budgetError)
            }
        }

        FieldLabel(
            text = stringResource(R.string.create_screen_climate_title),
            modifier = Modifier.padding(start = ScreenPadding, top = 18.dp),
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WeatherOptions.forEach { (climate, icon) ->
                ClimateChip(
                    label = stringResource(climate.labelRes),
                    icon = icon,
                    selected = selectedClimate == climate.name,
                    onClick = { onClimateSelected(climate) },
                )
            }
        }

        TravelPrimaryButton(
            label = stringResource(R.string.create_screen_start_viary_button),
            onClick = onStartTripClicked,
            isLoading = isLoading,
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 28.dp),
        )
    }
}

@Composable
private fun CreateHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = ScreenPadding, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(6.dp, CircleShape, ambientColor = Travel.Ink.copy(alpha = 0.07f), spotColor = Travel.Ink.copy(alpha = 0.07f))
                .clip(CircleShape)
                .background(White)
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = stringResource(R.string.create_screen_close),
                tint = Travel.Ink,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.create_screen_title),
                style = TravelType.DetailTitle,
                color = Travel.Ink,
            )
            Text(
                text = stringResource(R.string.create_screen_subtitle),
                style = TravelType.Meta,
                color = Travel.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(46.dp))
    }
}

@Composable
fun CreateScreenSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = ScreenPadding, vertical = 8.dp)) {
        ShimmerEffect(modifier = Modifier.size(46.dp))
        Spacer(Modifier.height(18.dp))
        ShimmerEffect(modifier = Modifier.fillMaxWidth().height(150.dp))
        repeat(3) {
            Spacer(Modifier.height(18.dp))
            ShimmerEffect(modifier = Modifier.fillMaxWidth().height(54.dp))
        }
        Spacer(Modifier.height(18.dp))
        ShimmerEffect(modifier = Modifier.fillMaxWidth().height(42.dp))
    }
}

@Preview(showBackground = true, name = "Português", locale = "pt")
@Preview(showBackground = true, name = "Español", locale = "es")
@Preview(showBackground = true, name = "Français", locale = "fr")
@Preview(showBackground = true)
@Composable
fun CreateScreenPreview() {
    CreateScreenView(modifier = Modifier.background(Travel.Background), isLoading = false, symbol = "R$")
}
