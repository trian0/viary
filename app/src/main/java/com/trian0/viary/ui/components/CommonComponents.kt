package com.trian0.viary.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.trian0.viary.R
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.Neutral90
import com.trian0.viary.ui.theme.White

@Composable
fun SuccessDialog(
    icon: ImageVector = Icons.Filled.CheckCircle,
    labelTitle: String,
    labelSubtitle: String,
    labelConfirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit = {},
) {
    TravelDialog(
        icon = icon,
        title = labelTitle,
        subtitle = labelSubtitle,
        confirmLabel = labelConfirm,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Composable
fun ErrorDialog(
    icon: ImageVector = Icons.Outlined.LocationOff,
    labelTitle: Int = R.string.dialog_error_title,
    labelSubtitle: Int,
    labelConfirm: Int = R.string.dialog_error_button_label,
    onDismiss: () -> Unit = {},
) {
    TravelDialog(
        icon = icon,
        title = stringResource(labelTitle),
        subtitle = stringResource(labelSubtitle),
        confirmLabel = stringResource(labelConfirm),
        onConfirm = onDismiss,
        onDismiss = onDismiss,
    )
}

@Composable
private fun TravelDialog(
    icon: ImageVector,
    title: String,
    subtitle: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(34.dp))
                .background(White)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Travel.Peach),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Travel.PeachText,
                    modifier = Modifier.size(34.dp),
                )
            }
            Text(
                text = title,
                style = TravelType.SheetTitle,
                color = Travel.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                text = subtitle,
                style = TravelType.Subtitle,
                color = Travel.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
            TravelPrimaryButton(
                label = confirmLabel,
                onClick = onConfirm,
                icon = Icons.Rounded.Check,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}

@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerTranslate = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    // The animated value is only read while drawing, so the shimmer never recomposes.
    Box(
        modifier = modifier
            .clip(ShimmerShape)
            .drawWithCache {
                val brush = Brush.linearGradient(
                    colors = ShimmerColors,
                    start = Offset(-300f, 0f),
                    end = Offset.Zero
                )
                onDrawBehind {
                    val x = shimmerTranslate.value
                    translate(left = x) {
                        drawRect(brush, topLeft = Offset(-x, 0f), size = size)
                    }
                }
            }
    )
}

private val ShimmerColors = listOf(Neutral90, White, Neutral90)
private val ShimmerShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestLocationPermission(
    onDismiss: () -> Unit = {}
) {
    val permissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )

    val showPermissionDialog = !permissionState.status.isGranted

    if (showPermissionDialog) {
        SuccessDialog(
            icon = Icons.Filled.LocationOff,
            labelTitle = stringResource(R.string.dialog_location_title),
            labelSubtitle = stringResource(R.string.dialog_location_subtitle),
            labelConfirm = stringResource(R.string.dialog_location_confirm),
            onDismiss = onDismiss,
            onConfirm = {
                permissionState.launchPermissionRequest()
            }
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val locationState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)
    val notificationState = rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)

    LaunchedEffect(locationState.status.isGranted) {
        if (locationState.status.isGranted && !notificationState.status.isGranted) {
            notificationState.launchPermissionRequest()
        }
    }
}
