package com.trian0.viary.ui.historical

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trian0.viary.R
import com.trian0.viary.data.models.Viary
import com.trian0.viary.ui.components.TripCover
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White

@Composable
fun HistoricalHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.historical_header_title),
            style = TravelType.ScreenTitle,
            color = Travel.Ink,
        )
        Text(
            modifier = Modifier.padding(top = 2.dp),
            text = stringResource(R.string.historical_header_subtitle),
            style = TravelType.Subtitle,
            color = Travel.Muted,
        )
    }
}

@Composable
fun HistoricalTripCard(
    viary: Viary,
    destination: String,
    dateLabel: String?,
    spentLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val route = if (destination.isBlank()) viary.origin else "${viary.origin} → $destination"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Travel.Surface)
            .clickable(
                onClickLabel = stringResource(R.string.home_screen_see_viary_button),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(10.dp)
            .testTag("historical_item"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp)
                .clip(RoundedCornerShape(24.dp)),
        ) {
            TripCover(image = viary.selectedImage, modifier = Modifier.fillMaxSize())

            dateLabel?.let {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .height(30.dp)
                        .clip(CircleShape)
                        .background(Travel.Ink.copy(alpha = 0.4f))
                        .border(BorderStroke(1.dp, White.copy(alpha = 0.35f)), CircleShape)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = it, style = TravelType.Meta, color = White, maxLines = 1)
                }
            }
        }

        Column(modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Text(
                text = viary.name,
                style = TravelType.SectionTitle.copy(fontSize = 19.sp),
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 3.dp),
                text = "$route • ${stringResource(R.string.home_screen_distance, viary.kmEnd)}",
                style = TravelType.Meta.copy(fontSize = 13.sp),
                color = Travel.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .height(30.dp)
                            .border(BorderStroke(1.dp, Travel.Outline), CircleShape)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Travel.Ink,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.historical_completed),
                            style = TravelType.FieldLabel.copy(fontSize = 13.sp),
                            color = Travel.Ink,
                            maxLines = 1,
                        )
                    }
                    spentLabel?.let {
                        Text(
                            text = stringResource(R.string.historical_spent, it),
                            style = TravelType.Meta.copy(fontSize = 13.sp),
                            color = Travel.Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Travel.Ink),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun NextJourneyRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                drawRoundRect(
                    color = Travel.Dash,
                    cornerRadius = CornerRadius(28.dp.toPx()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    ),
                )
            }
            .padding(horizontal = 16.dp)
            .testTag("historical_next_journey"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(
                text = stringResource(R.string.historical_next_title),
                style = TravelType.RowTitle.copy(fontSize = 14.5.sp),
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.historical_next_subtitle),
                style = TravelType.Meta,
                color = Travel.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
