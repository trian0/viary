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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.trian0.viary.R
import com.trian0.viary.ui.theme.Neutral90
import com.trian0.viary.ui.theme.Primary100
import com.trian0.viary.ui.theme.Primary20
import com.trian0.viary.ui.theme.Primary50
import com.trian0.viary.ui.theme.Primary80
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
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = White,
        tonalElevation = 8.dp,
        icon = {
            val shadowColor = Primary80
            val shadowElevation = 12.dp

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .padding(shadowElevation)
                    .graphicsLayer {
                        this.shadowElevation = shadowElevation.toPx()
                        this.shape = CircleShape
                        this.ambientShadowColor = shadowColor
                        this.spotShadowColor = shadowColor
                    }
                    .clip(CircleShape)
                    .background(Primary100)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Primary50,
                    modifier = Modifier.size(40.dp)
                )
            }
        },

        title = {
            Text(
                textAlign = TextAlign.Center,
                text = labelTitle,
                style = MaterialTheme.typography.headlineMedium
            )
        },

        text = {
            Text(
                text = labelSubtitle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = Primary20
            )
        },

        confirmButton = {
            ViaryButton(modifier = Modifier, labelConfirm, onClicked = onConfirm)
        },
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
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = White,
        tonalElevation = 8.dp,
        icon = {
            val shadowColor = Primary80
            val shadowElevation = 12.dp

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .padding(shadowElevation)
                    .graphicsLayer {
                        this.shadowElevation = shadowElevation.toPx()
                        this.shape = CircleShape
                        this.ambientShadowColor = shadowColor
                        this.spotShadowColor = shadowColor
                    }
                    .clip(CircleShape)
                    .background(Primary100)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Primary50,
                    modifier = Modifier.size(32.dp)
                )
            }
        },

        title = {
            Text(
                textAlign = TextAlign.Center,
                text = stringResource(labelTitle),
                style = MaterialTheme.typography.headlineMedium
            )
        },

        text = {
            Text(
                text = stringResource(labelSubtitle),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = Primary20
            )
        },

        confirmButton = {
            ViaryButton(modifier = Modifier, stringResource(labelConfirm), onClicked = onDismiss)
        },
    )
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
