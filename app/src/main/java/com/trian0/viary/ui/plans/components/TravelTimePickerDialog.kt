package com.trian0.viary.ui.plans.components

import android.text.format.DateFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.trian0.viary.R
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelTimePickerDialog(initialMinutes: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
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
