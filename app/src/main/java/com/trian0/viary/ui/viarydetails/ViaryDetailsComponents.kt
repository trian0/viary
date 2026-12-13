package com.trian0.viary.ui.viarydetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.trian0.viary.R
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White

data class DetailsLogStop(
    val kicker: String,
    val title: String,
    val time: String?,
    val spent: String?,
    val image: String?,
)

fun detailsImageModel(path: String): Any =
    if (path.startsWith("http://") || path.startsWith("https://")) path else java.io.File(path)

@Composable
fun DetailsRoundButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(46.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(White)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Travel.Ink,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun DetailsHeader(
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = name,
                style = TravelType.SheetTitle.copy(fontSize = 24.sp),
                color = Travel.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Travel.Peach),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Travel.PeachText,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                    Text(
                        text = subtitle,
                        style = TravelType.Subtitle,
                        color = Travel.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .height(30.dp)
                .border(BorderStroke(1.dp, Travel.Outline), CircleShape)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = Travel.Ink,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = stringResource(R.string.historical_completed),
                style = TravelType.FieldLabel,
                color = Travel.Ink,
            )
        }
    }
}

@Composable
fun DetailsStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val container = if (highlighted) Travel.Peach else Travel.Field
    val labelColor = if (highlighted) Travel.PeachText else Travel.Muted
    val valueColor = if (highlighted) Travel.PeachText else Travel.Ink
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .background(container)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Text(text = label, style = TravelType.FieldLabel.copy(fontSize = 12.sp), color = labelColor)
        Text(
            text = value,
            style = TravelType.Stat.copy(fontSize = 17.sp),
            color = valueColor,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
fun DetailsLogCard(
    stop: DetailsLogStop,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val expandable = stop.time != null || stop.spent != null
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Travel.Field)
            .padding(start = 10.dp, top = 10.dp, end = 14.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = expandable, role = Role.Button, onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val thumbModifier = Modifier
                .size(width = 66.dp, height = 56.dp)
                .clip(RoundedCornerShape(16.dp))
            if (stop.image.isNullOrBlank()) {
                Image(
                    painter = painterResource(R.drawable.ic_card_plan),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = thumbModifier,
                )
            } else {
                AsyncImage(
                    model = detailsImageModel(stop.image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    error = painterResource(R.drawable.ic_card_plan),
                    modifier = thumbModifier,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                if (stop.kicker.isNotEmpty()) {
                    Text(text = stop.kicker, style = TravelType.Meta.copy(fontSize = 12.sp), color = Travel.Muted)
                }
                Text(
                    text = stop.title,
                    style = TravelType.RowTitle,
                    color = Travel.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (expandable) {
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = Travel.Ink,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (expanded && expandable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, top = 12.dp, end = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DetailsFact(
                    label = stringResource(R.string.viary_details_time),
                    value = stop.time ?: "--",
                    modifier = Modifier.weight(1f),
                )
                DetailsFact(
                    label = stringResource(R.string.viary_details_spent_here),
                    value = stop.spent ?: "--",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DetailsFact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = TravelType.Meta.copy(fontSize = 12.sp), color = Travel.Muted)
        Text(text = value, style = TravelType.FieldText.copy(fontSize = 14.5.sp), color = Travel.Ink)
    }
}

@Composable
fun DetailsPhotoStrip(photos: List<String>, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(photos.take(PHOTO_STRIP_LIMIT)) { photo ->
            AsyncImage(
                model = detailsImageModel(photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                error = painterResource(R.drawable.ic_card_plan),
                modifier = Modifier
                    .size(width = 120.dp, height = 140.dp)
                    .clip(RoundedCornerShape(22.dp)),
            )
        }
    }
}

private const val PHOTO_STRIP_LIMIT = 10
