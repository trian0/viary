package com.trian0.viary.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.trian0.viary.R
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.ui.theme.Primary10
import com.trian0.viary.ui.theme.Primary30
import com.trian0.viary.ui.theme.Secondary90
import com.trian0.viary.ui.plans.components.FieldLabel
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import java.text.DateFormat

@Composable
fun CapturedMomentsRow(
    images: List<Uri>,
    onAddImage: (Uri) -> Unit,
    onRemoveImage: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onAddImage(it) }
    }

    val dashColor = Color(0xFFB9C6CA)

    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = stringResource(R.string.checkpoint_moment_label))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            item(key = "add", contentType = "add") {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .clickable(role = Role.Button) { launcher.launch("image/*") }
                        .drawBehind {
                            drawRoundRect(
                                color = dashColor,
                                cornerRadius = CornerRadius(22.dp.toPx()),
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                                ),
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddAPhoto,
                        contentDescription = stringResource(R.string.checkpoint_add_photo),
                        tint = Travel.Ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            items(images, key = { it.toString() }, contentType = { "photo" }) { uri ->
                Box(modifier = Modifier.size(70.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable(role = Role.Button) { onRemoveImage(uri) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckpointTimeline(
    checkpoints: List<Checkpoint>,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = stringResource(R.string.home_screen_checkpoints),
                style = TravelType.SectionTitle,
                color = Travel.Ink
            )
            Text(
                text = pluralStringResource(R.plurals.home_screen_stops, checkpoints.size, checkpoints.size),
                style = TravelType.Meta,
                color = Travel.Muted
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        checkpoints.forEachIndexed { index, checkpoint ->
            val isFirst = index == 0
            val isLast = index == checkpoints.lastIndex
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(
                    modifier = Modifier.width(16.dp).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFirst) {
                        Spacer(modifier = Modifier.height(25.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(25.dp)
                                .background(Travel.Handle)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (isLast) Travel.Accent else Travel.Surface)
                            .border(2.5.dp, Travel.Accent, CircleShape)
                    )
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .weight(1f)
                                .background(Travel.Handle)
                        )
                    }
                }

                CheckpointItem(
                    checkpoint = checkpoint,
                    symbol = symbol,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, bottom = 10.dp)
                )
            }
        }
    }
}

@Composable
fun CheckpointItem(
    checkpoint: Checkpoint,
    symbol: String,
    modifier: Modifier = Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val timeFormat = remember(locale) { DateFormat.getTimeInstance(DateFormat.SHORT, locale) }
    val photoCount = checkpoint.images.size

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Travel.Surface)
            .padding(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val thumbModifier = Modifier
            .size(width = 66.dp, height = 56.dp)
            .clip(RoundedCornerShape(16.dp))
        if (checkpoint.imageUri != null) {
            AsyncImage(
                model = checkpoint.imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = thumbModifier
            )
        } else {
            Box(
                modifier = thumbModifier.background(Travel.Info),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = Travel.Ink,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = timeFormat.format(checkpoint.time),
                style = TravelType.Meta,
                color = Travel.Muted
            )
            Text(
                modifier = Modifier.padding(top = 1.dp),
                text = checkpoint.placeName,
                style = TravelType.RowTitle,
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (photoCount > 0 || checkpoint.expense > 0.0) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (photoCount > 0) {
                        MetaTag(
                            icon = Icons.Outlined.CameraAlt,
                            label = pluralStringResource(R.plurals.home_screen_photos, photoCount, photoCount)
                        )
                    }

                    if (checkpoint.expense > 0.0) {
                        MetaTag(
                            icon = Icons.Outlined.Payments,
                            label = "$symbol ${String.format(locale, "%.2f", checkpoint.expense)}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetaTag(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Travel.Muted,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = TravelType.Meta,
            color = Travel.Muted,
            maxLines = 1,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
