package com.trian0.viary.ui.newstay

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
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.ui.plandetail.formatTime
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.plans.components.PillDateField
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.plans.components.TravelTimePickerDialog
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private const val DEFAULT_CHECK_IN_MINUTES = 14 * 60

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewStaySheet(
    planId: String,
    onDismiss: () -> Unit,
    stay: PlanStayEntity? = null,
    viewModel: NewStayViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() } }

    LaunchedEffect(Unit) {
        viewModel.onIntent(NewStayContract.NewStayIntent.ClearErrors)
        viewModel.effect.collect { effect ->
            when (effect) {
                NewStayContract.NewStayEffect.Saved -> close()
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
        NewStaySheetContent(
            state = uiState,
            planId = planId,
            stay = stay,
            onSave = { viewModel.onIntent(it) },
            onClose = close,
        )
    }
}

@Composable
fun NewStaySheetContent(
    state: NewStayContract.NewStayUiState,
    planId: String,
    onSave: (NewStayContract.NewStayIntent.Save) -> Unit,
    onClose: () -> Unit,
    stay: PlanStayEntity? = null,
) {
    val name = rememberTextFieldState(stay?.name.orEmpty())
    val address = rememberTextFieldState(stay?.address.orEmpty())
    val confirmation = rememberTextFieldState(stay?.confirmation.orEmpty())
    var checkIn by rememberSaveable { mutableStateOf(stay?.checkInMinutes) }
    var pickingTime by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 12.dp)
            .testTag("new_stay_sheet"),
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
                Text(stringResource(R.string.plan_detail_tab_stay), style = TravelType.Meta, color = Travel.Muted)
                Text(
                    modifier = Modifier.padding(top = 1.dp),
                    text = stringResource(if (stay == null) R.string.new_stay_title else R.string.edit_stay_title),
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

        FieldLabel(stringResource(R.string.new_stay_name), Modifier.padding(top = 14.dp))
        PillTextField(
            state = name,
            placeholder = stringResource(R.string.new_stay_name_hint),
            isError = state.nameError && name.text.isBlank(),
            modifier = Modifier.testTag("new_stay_name"),
        )

        FieldLabel(stringResource(R.string.new_stay_address), Modifier.padding(top = 10.dp))
        PillTextField(state = address, placeholder = stringResource(R.string.new_stay_address_hint))

        Row(modifier = Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.plan_detail_stay_checkin))
                PillDateField(
                    value = checkIn?.let(::formatTime),
                    placeholder = stringResource(R.string.new_plan_date_hint),
                    icon = Icons.Outlined.AccessTime,
                    onClick = { pickingTime = true },
                    modifier = Modifier.testTag("new_stay_checkin"),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(stringResource(R.string.plan_detail_stay_confirmation))
                PillTextField(
                    state = confirmation,
                    placeholder = stringResource(R.string.new_stay_confirmation_hint),
                    modifier = Modifier.testTag("new_stay_confirmation"),
                )
            }
        }

        if (state.saveError) {
            Text(
                modifier = Modifier.padding(top = 12.dp),
                text = stringResource(R.string.new_stay_save_error),
                style = TravelType.Meta,
                color = Travel.PeachText,
            )
        }

        TravelPrimaryButton(
            modifier = Modifier
                .padding(top = 20.dp, bottom = 28.dp)
                .navigationBarsPadding()
                .testTag("new_stay_save"),
            label = stringResource(if (stay == null) R.string.new_stay_save else R.string.edit_save_changes),
            enabled = !state.isSaving,
            onClick = {
                onSave(
                    NewStayContract.NewStayIntent.Save(
                        id = stay?.id,
                        planId = planId,
                        name = name.text.toString(),
                        address = address.text.toString(),
                        checkInMinutes = checkIn,
                        confirmation = confirmation.text.toString(),
                    )
                )
            },
        )
    }

    if (pickingTime) {
        TravelTimePickerDialog(
            initialMinutes = checkIn ?: DEFAULT_CHECK_IN_MINUTES,
            onDismiss = { pickingTime = false },
            onConfirm = {
                checkIn = it
                pickingTime = false
            },
        )
    }
}
