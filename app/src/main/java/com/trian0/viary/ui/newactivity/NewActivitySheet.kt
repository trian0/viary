package com.trian0.viary.ui.newactivity

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.data.models.PlanActivityCategory
import com.trian0.viary.ui.plandetail.formatTime
import com.trian0.viary.ui.plandetail.icon
import com.trian0.viary.ui.plandetail.labelRes
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.plans.components.PillDateField
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.BudgetExceeded
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat

private const val DEFAULT_START_MINUTES = 9 * 60
private const val NOTES_MAX_LENGTH = 200

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewActivitySheet(
    planId: String,
    dayNumber: Int,
    dayLabel: String,
    onDismiss: () -> Unit,
    viewModel: NewActivityViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } }

    LaunchedEffect(Unit) {
        viewModel.onIntent(NewActivityContract.NewActivityIntent.ClearErrors)
        viewModel.effect.collect { effect ->
            when (effect) {
                NewActivityContract.NewActivityEffect.Saved -> close()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = White,
        scrimColor = Travel.Ink.copy(alpha = 0.5f),
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
        dragHandle = null,
    ) {
        NewActivitySheetContent(
            state = uiState,
            planId = planId,
            dayNumber = dayNumber,
            dayLabel = dayLabel,
            onSave = { viewModel.onIntent(it) },
            onClose = close,
        )
    }
}

@Composable
fun NewActivitySheetContent(
    state: NewActivityContract.NewActivityUiState,
    planId: String,
    dayNumber: Int,
    dayLabel: String,
    onSave: (NewActivityContract.NewActivityIntent.Save) -> Unit,
    onClose: () -> Unit,
) {
    var category by rememberSaveable { mutableStateOf(PlanActivityCategory.SIGHTSEEING) }
    var startMinutes by rememberSaveable { mutableIntStateOf(DEFAULT_START_MINUTES) }
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    val place = rememberTextFieldState()
    val duration = rememberTextFieldState()
    val cost = rememberTextFieldState()
    val notes = rememberTextFieldState()
    val locale = LocalLocale.current.platformLocale
    val currency = remember(locale) { NumberFormat.getCurrencyInstance(locale).currency?.symbol }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 12.dp)
            .testTag("new_activity_sheet"),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 14.dp)
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Travel.Handle)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(dayLabel, style = TravelType.Meta, color = Travel.Muted)
                Text(
                    modifier = Modifier.padding(top = 1.dp),
                    text = stringResource(R.string.new_activity_title),
                    style = TravelType.SheetTitle,
                    color = Travel.Ink,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Travel.Field)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.new_activity_close),
                    tint = Travel.Ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        FieldLabel(stringResource(R.string.new_activity_category), Modifier.padding(top = 14.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlanActivityCategory.entries.forEach { option ->
                CategoryChip(option, selected = option == category, onClick = { category = option })
            }
        }

        FieldLabel(stringResource(R.string.new_activity_place), Modifier.padding(top = 14.dp))
        PillTextField(
            state = place,
            placeholder = stringResource(R.string.new_activity_place_hint),
            isError = state.placeError && place.text.isEmpty(),
            modifier = Modifier.testTag("new_activity_place"),
        )

        Row(modifier = Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.new_activity_start))
                PillDateField(
                    value = formatTime(startMinutes),
                    placeholder = "",
                    icon = Icons.Outlined.AccessTime,
                    onClick = { pickingTime = true },
                    modifier = Modifier.testTag("new_activity_start"),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.new_activity_duration))
                PillTextField(
                    state = duration,
                    placeholder = stringResource(R.string.new_activity_duration_hint),
                    isError = state.durationError,
                    modifier = Modifier.testTag("new_activity_duration"),
                )
            }
        }
        if (state.durationError) FieldError(stringResource(R.string.new_activity_duration_error))

        FieldLabel(stringResource(R.string.new_activity_cost), Modifier.padding(top = 10.dp))
        PillTextField(
            state = cost,
            placeholder = stringResource(R.string.new_activity_cost_hint),
            isError = state.costError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = currency,
            modifier = Modifier.testTag("new_activity_cost"),
        )
        if (state.costError) FieldError(stringResource(R.string.new_activity_cost_error))

        FieldLabel(stringResource(R.string.new_activity_notes), Modifier.padding(top = 10.dp))
        PillTextField(
            state = notes,
            placeholder = stringResource(R.string.new_activity_notes_hint),
            maxLength = NOTES_MAX_LENGTH,
        )

        TravelPrimaryButton(
            modifier = Modifier
                .padding(top = 20.dp, bottom = 28.dp)
                .navigationBarsPadding()
                .testTag("new_activity_save"),
            label = stringResource(R.string.new_activity_add, dayNumber),
            enabled = !state.isSaving,
            onClick = {
                onSave(
                    NewActivityContract.NewActivityIntent.Save(
                        planId = planId,
                        dayNumber = dayNumber,
                        category = category,
                        place = place.text.toString(),
                        startMinutes = startMinutes,
                        duration = duration.text.toString(),
                        cost = cost.text.toString(),
                        notes = notes.text.toString(),
                    )
                )
            },
        )
    }

    if (pickingTime) {
        StartTimeDialog(
            initialMinutes = startMinutes,
            onDismiss = { pickingTime = false },
            onConfirm = {
                startMinutes = it
                pickingTime = false
            },
        )
    }
}

@Composable
private fun CategoryChip(category: PlanActivityCategory, selected: Boolean, onClick: () -> Unit) {
    val contentColor = if (selected) White else Travel.Ink
    Row(
        modifier = Modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(if (selected) Travel.Ink else Travel.Field)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag("category_${category.name}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(category.icon(), contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
        Text(stringResource(category.labelRes()), style = TravelType.Chip, color = contentColor, maxLines = 1)
    }
}

@Composable
private fun FieldError(text: String) {
    Text(
        modifier = Modifier.padding(start = 6.dp, top = 6.dp),
        text = text,
        style = TravelType.Meta,
        color = BudgetExceeded,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartTimeDialog(initialMinutes: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val context = LocalContext.current
    val pickerState = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = DateFormat.is24HourFormat(context),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.hour * 60 + pickerState.minute) }) {
                Text(stringResource(R.string.new_plan_date_ok), color = Travel.Ink)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.new_plan_date_cancel), color = Travel.Muted)
            }
        },
        text = {
            TimePicker(
                state = pickerState,
                colors = TimePickerDefaults.colors(
                    selectorColor = Travel.Ink,
                    clockDialSelectedContentColor = White,
                    timeSelectorSelectedContainerColor = Travel.Peach,
                    timeSelectorSelectedContentColor = Travel.PeachText,
                    timeSelectorUnselectedContainerColor = Travel.Field,
                    periodSelectorSelectedContainerColor = Travel.Peach,
                    periodSelectorSelectedContentColor = Travel.PeachText,
                ),
            )
        },
    )
}
