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
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
    outlined: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLength: Int = FIELD_MAX_LENGTH,
    prefix: String? = null,
    leadingIcon: ImageVector? = null,
    outputTransformation: OutputTransformation? = null,
) {
    PillContainer(modifier = modifier, isError = isError, outlined = outlined, horizontalPadding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            leadingIcon?.let {
                Icon(it, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(19.dp))
            }
            prefix?.let {
                Text(it, style = TravelType.FieldText.copy(fontWeight = FontWeight.SemiBold), color = Travel.Ink)
            }
            BasicTextField(
                state = state,
                modifier = Modifier.weight(1f),
                keyboardOptions = keyboardOptions,
                textStyle = TravelType.FieldText.copy(color = Travel.Ink),
                cursorBrush = SolidColor(Travel.Ink),
                lineLimits = TextFieldLineLimits.SingleLine,
                inputTransformation = InputTransformation.maxLength(maxLength),
                outputTransformation = outputTransformation,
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
}

@Composable
fun PillDateField(
    value: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    icon: ImageVector = Icons.Outlined.CalendarMonth,
) {
    PillContainer(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        isError = isError,
        horizontalPadding = 18.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Travel.Muted, modifier = Modifier.size(18.dp))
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
    outlined: Boolean = false,
    content: @Composable () -> Unit,
) {
    val border = when {
        isError -> Modifier.border(1.5.dp, BudgetExceeded, CircleShape)
        outlined -> Modifier.border(1.dp, Travel.Divider, CircleShape)
        else -> Modifier
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (outlined) 54.dp else 52.dp)
            .clip(CircleShape)
            .background(if (outlined) White else Travel.Field)
            .then(border)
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
    isLoading: Boolean = false,
    icon: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward,
) {
    val shape = CircleShape
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .shadow(14.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.22f), spotColor = Travel.Ink.copy(alpha = 0.22f))
            .clip(shape)
            .background(Travel.Ink)
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick)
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
            if (isLoading) {
                CircularProgressIndicator(color = White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
            } else {
                Icon(icon, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun DashedActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = Color(0xFFB9C6CA)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(White)
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(size.height / 2),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = TravelType.FieldText, color = Travel.Ink)
    }
}
