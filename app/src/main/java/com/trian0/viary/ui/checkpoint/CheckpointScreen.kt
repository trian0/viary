package com.trian0.viary.ui.checkpoint

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.data.models.GeoPoint
import com.trian0.viary.data.utils.CurrencyOutputTransformation
import com.trian0.viary.data.utils.formatMoney
import com.trian0.viary.ui.components.CapturedMomentsRow
import com.trian0.viary.ui.components.ErrorDialog
import com.trian0.viary.ui.components.ShimmerEffect
import com.trian0.viary.ui.components.SuccessDialog
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.BudgetExceeded
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date

private const val BUDGET_MAX_LENGTH = 15
private val MapHeight = 250.dp
private val SheetTop = 214.dp
private val LiveBlue = Color(0xFF0095D0)

@Composable
fun CheckpointScreen(
    mainViewModel: MainViewModel,
    viewModel: CheckpointViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val country by mainViewModel.country.collectAsStateWithLifecycle()

    if (country.loading) {
        CheckpointScreenSkeleton()
        return
    }

    val uiState by viewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.followLocation() }
    }

    val initial = viewModel.currentState
    val checkpointName = rememberTextFieldState(initialText = initial.checkpointName)
    val checkpointBudget = rememberTextFieldState(initialText = initial.checkpointBudget)

    LaunchedEffect(checkpointName, checkpointBudget) {
        launch {
            snapshotFlow { checkpointName.text.toString() }.collect {
                viewModel.onIntent(CheckpointContract.CheckpointIntent.OnCheckpointNameChanged(it))
            }
        }
        launch {
            snapshotFlow { checkpointBudget.text.toString() }.collect {
                viewModel.onIntent(CheckpointContract.CheckpointIntent.OnCheckpointBudgetChanged(it))
            }
        }
    }

    if (uiState.showSuccessDialog) {
        SuccessDialog(
            labelTitle = stringResource(R.string.checkpoint_screen_checkpoint_success_dialog_title),
            labelSubtitle = stringResource(R.string.checkpoint_screen_checkpoint_success_dialog_message),
            labelConfirm = stringResource(R.string.checkpoint_screen_checkpoint_success_dialog_button),
            onConfirm = onNavigateBack
        )
    }

    if (uiState.showErrorDialog) {
        ErrorDialog(
            labelSubtitle = R.string.checkpoint_screen_checkpoint_error_dialog_message,
            onDismiss = {
                viewModel.onIntent(CheckpointContract.CheckpointIntent.OnDismissErrorDialog)
            }
        )
    }

    CheckpointScreenView(
        modifier = Modifier,
        onNavigateBack = onNavigateBack,
        viaryName = uiState.viaryName,
        currentLocation = uiState.currentLocation,
        checkpointName = checkpointName,
        checkpointNameError = uiState.checkpointNameError,
        symbol = country.symbol,
        currency = country.currency,
        checkpointBudget = checkpointBudget,
        checkpointBudgetError = uiState.checkpointBudgetError,
        initialBudget = uiState.initialBudget,
        previewAccumulated = uiState.previewAccumulated,
        previewRemaining = uiState.previewRemaining,
        capturedImages = uiState.capturedImages,
        onImageAdded = {
            viewModel.onIntent(CheckpointContract.CheckpointIntent.OnImageAdded(it))
        },
        onImageRemoved = {
            viewModel.onIntent(CheckpointContract.CheckpointIntent.OnImageRemoved(it))
        },
        onSaveCheckpointClicked = {
            viewModel.onIntent(CheckpointContract.CheckpointIntent.OnSaveCheckpointClicked)
        },
        isLoading = uiState.isLoading,
    )
}

@Composable
fun CheckpointScreenView(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viaryName: String,
    currentLocation: GeoPoint? = null,
    checkpointName: TextFieldState = rememberTextFieldState(),
    checkpointNameError: Boolean = false,
    symbol: String = "",
    currency: String = "",
    checkpointBudget: TextFieldState = rememberTextFieldState(),
    checkpointBudgetError: Boolean = false,
    initialBudget: Double = 0.0,
    previewAccumulated: Double = 0.0,
    previewRemaining: Double = 0.0,
    capturedImages: List<Uri> = emptyList(),
    onImageAdded: (Uri) -> Unit = {},
    onImageRemoved: (Uri) -> Unit = {},
    onSaveCheckpointClicked: () -> Unit = {},
    isLoading: Boolean = false,
) {
    val moneySymbol = symbol.ifEmpty { "R$" }
    val locale = LocalLocale.current.platformLocale

    Box(modifier = modifier.fillMaxSize().background(Travel.Background)) {
        CheckpointMap(
            location = currentLocation,
            bottomInset = MapHeight - SheetTop,
            modifier = Modifier
                .fillMaxWidth()
                .height(MapHeight)
                .align(Alignment.TopCenter),
        )

        CheckpointTopBar(
            onNavigateBack = onNavigateBack,
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 8.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = SheetTop)
                .imePadding()
                .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                .background(White),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Travel.Handle),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp),
            ) {
                CheckpointHeader(viaryName = viaryName)

                FieldLabel(
                    text = stringResource(R.string.checkpoint_place_label),
                    modifier = Modifier.padding(top = 16.dp),
                )
                PillTextField(
                    state = checkpointName,
                    placeholder = stringResource(R.string.checkpoint_screen_checkpoint_name_placeholder),
                    isError = checkpointNameError,
                    leadingIcon = Icons.Outlined.LocationOn,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BalanceCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.checkpoint_accumulated_label),
                        value = formatMoney(previewAccumulated, moneySymbol, locale),
                        background = Travel.Background,
                        contentColor = Travel.Ink,
                    )
                    BalanceCard(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.checkpoint_remaining_label),
                        value = formatMoney(previewRemaining, moneySymbol, locale),
                        background = Travel.Peach,
                        contentColor = if (previewRemaining < 0) BudgetExceeded else Travel.PeachText,
                    )
                }

                FieldLabel(
                    text = stringResource(
                        R.string.checkpoint_spending_label,
                        formatMoney(initialBudget, moneySymbol, locale),
                    ),
                    modifier = Modifier.padding(top = 14.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillTextField(
                        modifier = Modifier.weight(1f),
                        state = checkpointBudget,
                        placeholder = "",
                        isError = checkpointBudgetError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        maxLength = BUDGET_MAX_LENGTH,
                        outputTransformation = remember(moneySymbol) { CurrencyOutputTransformation(moneySymbol) },
                    )
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(Travel.Ink)
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = currency, style = TravelType.Chip, color = White, maxLines = 1)
                    }
                }

                CapturedMomentsRow(
                    modifier = Modifier.padding(top = 14.dp, bottom = 16.dp),
                    images = capturedImages,
                    onAddImage = onImageAdded,
                    onRemoveImage = onImageRemoved,
                )
            }

            TravelPrimaryButton(
                label = stringResource(R.string.checkpoint_screen_checkpoint_save_checkpoint_button),
                onClick = onSaveCheckpointClicked,
                isLoading = isLoading,
                icon = Icons.Rounded.Check,
                modifier = Modifier
                    .padding(horizontal = 22.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
            )
        }
    }
}

@Composable
private fun CheckpointTopBar(onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(White)
                .clickable(role = Role.Button, onClick = onNavigateBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.checkpoint_back),
                tint = Travel.Ink,
                modifier = Modifier.size(20.dp),
            )
        }

        Row(
            modifier = Modifier
                .height(46.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(White)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(LiveBlue)
            )
            Text(text = stringResource(R.string.checkpoint_gps_live), style = TravelType.Chip, color = Travel.Ink)
        }
    }
}

@Composable
private fun CheckpointHeader(viaryName: String) {
    val locale = LocalLocale.current.platformLocale
    val timeFormat = remember(locale) { DateFormat.getTimeInstance(DateFormat.SHORT, locale) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.checkpoint_title), style = TravelType.CardTitle, color = Travel.Ink)
            Row(
                modifier = Modifier.padding(top = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Travel.Peach),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Travel.PeachText,
                        modifier = Modifier.size(12.dp),
                    )
                }
                Text(
                    text = viaryName,
                    style = TravelType.Subtitle,
                    color = Travel.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            modifier = Modifier
                .padding(start = 12.dp)
                .height(30.dp)
                .border(BorderStroke(1.dp, Travel.Outline), CircleShape)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = null,
                tint = Travel.Ink,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = remember(timeFormat) { timeFormat.format(Date()) },
                style = TravelType.FieldLabel,
                color = Travel.Ink,
            )
        }
    }
}

@Composable
private fun BalanceCard(
    label: String,
    value: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Text(
            text = label,
            style = TravelType.Meta.copy(fontSize = 12.sp),
            color = if (contentColor == Travel.Ink) Travel.Muted else contentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = value,
            style = TravelType.SectionTitle,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CheckpointScreenSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Travel.Background)
            .statusBarsPadding()
            .padding(top = 8.dp, start = 22.dp, end = 22.dp, bottom = 32.dp)
    ) {
        ShimmerEffect(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        ShimmerEffect(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShimmerEffect(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
            ShimmerEffect(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckpointScreenPreview() {
    CheckpointScreenView(viaryName = "Vumbora", symbol = "R$", currency = "BRL", initialBudget = 500.0, previewRemaining = 500.0)
}
