package com.trian0.viary.ui.plans.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trian0.viary.ui.theme.BudgetExceeded
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White

private const val FIELD_MAX_LENGTH = 60

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier.padding(start = 6.dp, bottom = 7.dp),
        text = text,
        style = TravelType.FieldLabel,
        color = Travel.Muted,
    )
}

@Composable
fun PillTextField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    PillContainer(modifier = modifier, isError = isError, horizontalPadding = 20.dp) {
        BasicTextField(
            state = state,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TravelType.FieldText.copy(color = Travel.Ink),
            cursorBrush = SolidColor(Travel.Ink),
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = InputTransformation.maxLength(FIELD_MAX_LENGTH),
            decorator = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.text.isEmpty()) {
                        Text(text = placeholder, style = TravelType.FieldText, color = Travel.Muted.copy(alpha = 0.7f))
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
fun PillDateField(
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    PillContainer(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        isError = isError,
        horizontalPadding = 18.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Travel.Muted, modifier = Modifier.size(18.dp))
            Text(
                text = value ?: placeholder,
                style = TravelType.FieldText,
                color = if (value != null) Travel.Ink else Travel.Muted.copy(alpha = 0.7f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PillContainer(
    modifier: Modifier,
    isError: Boolean,
    horizontalPadding: Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(Travel.Field)
            .then(if (isError) Modifier.border(1.5.dp, BudgetExceeded, CircleShape) else Modifier)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

@Composable
fun InfoNote(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Travel.Info)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(16.dp))
        Text(text = text, style = TravelType.Meta, color = Travel.Ink)
    }
}

@Composable
fun TravelPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = CircleShape
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .shadow(14.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.22f), spotColor = Travel.Ink.copy(alpha = 0.22f))
            .clip(shape)
            .background(Travel.Ink)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(start = 28.dp, end = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = TravelType.Button, color = White)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Travel.Accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
        }
    }
}
