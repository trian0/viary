package com.trian0.viary.ui.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.trian0.viary.data.utils.CurrencyOutputTransformation
import com.trian0.viary.ui.plans.components.PillTextField
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import java.io.File

private const val BUDGET_MAX_LENGTH = 15

@Composable
fun CoverPhotoButton(
    title: String,
    subtitle: String,
    selectedTitle: String,
    selectedSubtitle: String,
    currentImagePath: String?,
    onImageSelected: (Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            pickedUri = it
            onImageSelected(it)
        }
    }
    val image: Any? = pickedUri ?: currentImagePath?.let { File(it) }
    val shape = RoundedCornerShape(30.dp)
    val dashColor = Color(0xFFB9C6CA)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(shape)
            .background(White)
            .clickable(role = Role.Button) { launcher.launch("image/*") }
            .then(if (image == null) Modifier.dashedBorder(dashColor) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            AsyncImage(
                model = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Travel.Ink.copy(alpha = 0.6f)))),
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(selectedTitle, style = TravelType.RowTitle, color = White)
                Text(selectedSubtitle, style = TravelType.Meta, color = White.copy(alpha = 0.85f))
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFE3D6)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = null, tint = Color(0xFFAE3100), modifier = Modifier.size(22.dp))
                }
                Text(title, style = TravelType.RowTitle, color = Travel.Ink)
                Text(subtitle, style = TravelType.Meta, color = Travel.Muted)
            }
        }
    }
}

private fun Modifier.dashedBorder(color: Color): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(30.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
}

@Composable
fun ClimateChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = if (selected) White else Travel.Ink
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(if (selected) Travel.Ink else White)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        Text(label, style = TravelType.Chip, color = content, maxLines = 1)
    }
}

@Composable
fun BudgetField(
    state: TextFieldState,
    symbol: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    PillTextField(
        state = state,
        placeholder = remember(symbol) { "$symbol ${String.format("%,.2f", 0.0)}" },
        modifier = modifier,
        isError = isError,
        outlined = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        maxLength = BUDGET_MAX_LENGTH,
        outputTransformation = remember(symbol) { BudgetOutput(CurrencyOutputTransformation(symbol)) },
    )
}

private class BudgetOutput(private val currency: CurrencyOutputTransformation) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        if (length == 0) return
        with(currency) { transformOutput() }
    }
}
