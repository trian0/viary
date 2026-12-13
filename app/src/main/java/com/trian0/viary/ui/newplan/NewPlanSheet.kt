package com.trian0.viary.ui.newplan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.plans.components.InfoNote
import com.trian0.viary.ui.plans.components.PillDateField
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.BudgetExceeded
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlanSheet(
    onDismiss: () -> Unit,
    viewModel: NewPlanViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } }

    LaunchedEffect(Unit) {
        viewModel.onIntent(NewPlanContract.NewPlanIntent.ClearErrors)
        viewModel.effect.collect { effect ->
            when (effect) {
                NewPlanContract.NewPlanEffect.Saved -> close()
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
        NewPlanSheetContent(
            state = uiState,
            onSave = { viewModel.onIntent(it) },
            onClose = close,
        )
    }
}

@Composable
fun NewPlanSheetContent(
    state: NewPlanContract.NewPlanUiState,
    onSave: (NewPlanContract.NewPlanIntent.Save) -> Unit,
    onClose: () -> Unit,
) {
    val name = rememberTextFieldState()
    val origin = rememberTextFieldState()
    val destination = rememberTextFieldState()
    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var picking by remember { mutableStateOf<DateTarget?>(null) }

    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { SimpleDateFormat("MMM dd, yyyy", locale) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 12.dp)
            .testTag("new_plan_sheet"),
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
                Text(stringResource(R.string.new_plan_kicker), style = TravelType.Meta, color = Travel.Muted)
                Text(
                    modifier = Modifier.padding(top = 1.dp),
                    text = stringResource(R.string.new_plan_title),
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
                    contentDescription = stringResource(R.string.new_plan_close),
                    tint = Travel.Ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        FieldLabel(stringResource(R.string.new_plan_name), Modifier.padding(top = 14.dp))
        PillTextField(
            state = name,
            placeholder = stringResource(R.string.new_plan_name_hint),
            isError = state.nameError && name.text.isBlank(),
            modifier = Modifier.testTag("new_plan_name"),
        )

        FieldLabel(stringResource(R.string.new_plan_origin), Modifier.padding(top = 10.dp))
        PillTextField(state = origin, placeholder = stringResource(R.string.new_plan_origin_hint))

        FieldLabel(stringResource(R.string.new_plan_destination), Modifier.padding(top = 10.dp))
        PillTextField(state = destination, placeholder = stringResource(R.string.new_plan_destination_hint))

        Row(modifier = Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.new_plan_start))
                PillDateField(
                    value = startDate?.let(dateFormat::format),
                    placeholder = stringResource(R.string.new_plan_date_hint),
                    onClick = { picking = DateTarget.START },
                    isError = state.datesError,
                    modifier = Modifier.testTag("new_plan_start"),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.new_plan_end))
                PillDateField(
                    value = endDate?.let(dateFormat::format),
                    placeholder = stringResource(R.string.new_plan_date_hint),
                    onClick = { picking = DateTarget.END },
                    isError = state.datesError,
                    modifier = Modifier.testTag("new_plan_end"),
                )
            }
        }

        if (state.datesError) {
            Text(
                modifier = Modifier.padding(start = 6.dp, top = 8.dp),
                text = stringResource(R.string.new_plan_dates_error),
                style = TravelType.Meta,
                color = BudgetExceeded,
            )
        }

        if (state.saveError) {
            Text(
                modifier = Modifier.padding(start = 6.dp, top = 8.dp),
                text = stringResource(R.string.new_plan_save_error),
                style = TravelType.Meta,
                color = BudgetExceeded,
            )
        }

        InfoNote(stringResource(R.string.new_plan_draft_hint), Modifier.padding(top = 12.dp))

        TravelPrimaryButton(
            modifier = Modifier
                .padding(top = 20.dp, bottom = 28.dp)
                .navigationBarsPadding()
                .testTag("new_plan_save"),
            label = stringResource(R.string.new_plan_save),
            enabled = !state.isSaving,
            onClick = {
                onSave(
                    NewPlanContract.NewPlanIntent.Save(
                        name = name.text.toString(),
                        origin = origin.text.toString(),
                        destination = destination.text.toString(),
                        startDate = startDate,
                        endDate = endDate,
                    )
                )
            },
        )
    }

    picking?.let { target ->
        PlanDatePickerDialog(
            initial = if (target == DateTarget.START) startDate else endDate,
            onDismiss = { picking = null },
            onConfirm = { date ->
                if (target == DateTarget.START) startDate = date else endDate = date
                picking = null
            },
        )
    }
}

private enum class DateTarget { START, END }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanDatePickerDialog(initial: Date?, onDismiss: () -> Unit, onConfirm: (Date?) -> Unit) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial?.let(::localToUtcMidnight))
    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = White),
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.selectedDateMillis?.let(::utcMidnightToLocal)) }) {
                Text(stringResource(R.string.new_plan_date_ok), color = Travel.Ink)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.new_plan_date_cancel), color = Travel.Muted)
            }
        },
    ) {
        DatePicker(
            state = pickerState,
            colors = DatePickerDefaults.colors(
                containerColor = White,
                selectedDayContainerColor = Travel.Ink,
                selectedDayContentColor = White,
                todayDateBorderColor = Travel.Accent,
                todayContentColor = Travel.Accent,
            ),
        )
    }
}

private fun localToUtcMidnight(date: Date): Long {
    val local = Calendar.getInstance().apply { time = date }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local[Calendar.YEAR], local[Calendar.MONTH], local[Calendar.DAY_OF_MONTH])
    }.timeInMillis
}

private fun utcMidnightToLocal(utcMillis: Long): Date {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    return Calendar.getInstance().apply {
        clear()
        set(utc[Calendar.YEAR], utc[Calendar.MONTH], utc[Calendar.DAY_OF_MONTH])
    }.time
}
