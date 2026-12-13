package com.trian0.viary.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.trian0.viary.R
import com.trian0.viary.data.models.Viary
import com.trian0.viary.ui.components.ShimmerEffect
import com.trian0.viary.ui.plans.components.GlassButton
import com.trian0.viary.ui.splash.IntroIllustration
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White

private val StatValue = TravelType.Stat.copy(fontSize = 19.sp)
private val StatUnit = TravelType.Chip.copy(fontSize = 13.sp)

@Composable
fun HomeHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(stringResource(R.string.home_greeting), style = TravelType.ScreenTitle, color = Travel.Ink)
        Text(
            modifier = Modifier.padding(top = 2.dp),
            text = stringResource(R.string.home_welcome),
            style = TravelType.Subtitle,
            color = Travel.Muted,
        )
    }
}

@Composable
fun HomeStatCard(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Travel.Surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = TravelType.Meta, color = Travel.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                text = buildAnnotatedString {
                    append(value)
                    if (unit != null) {
                        append(" ")
                        withStyle(SpanStyle(fontSize = StatUnit.fontSize, fontWeight = StatUnit.fontWeight)) { append(unit) }
                    }
                },
                style = StatValue,
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun HomeStatsRow(
    totalViary: Int,
    greaterDistance: Float?,
    modifier: Modifier = Modifier,
) {
    val (distance, unit) = distanceParts(greaterDistance ?: 0f)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeStatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Luggage,
            iconBackground = Travel.Peach,
            iconTint = Travel.PeachText,
            label = stringResource(R.string.home_screen_total_viary_title),
            value = totalViary.toString(),
        )
        HomeStatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Route,
            iconBackground = Travel.Info,
            iconTint = Travel.Ink,
            label = stringResource(R.string.home_screen_greater_distance_title),
            value = distance,
            unit = unit,
        )
    }
}

@Composable
fun InProgressStatsRow(
    elapsed: String,
    distanceTraveled: Float?,
    modifier: Modifier = Modifier,
) {
    val (distance, unit) = distanceParts(distanceTraveled ?: 0f)
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeStatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Schedule,
            iconBackground = Travel.Peach,
            iconTint = Travel.PeachText,
            label = stringResource(R.string.home_screen_elapsed_time_title),
            value = elapsed,
        )
        HomeStatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Route,
            iconBackground = Travel.Info,
            iconTint = Travel.Ink,
            label = stringResource(R.string.home_screen_distance_traveled_title),
            value = distance,
            unit = unit,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = title, style = TravelType.SectionTitle.copy(fontSize = 20.sp), color = Travel.Ink)
        if (actionLabel != null) {
            Text(
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onAction)
                    .testTag("home_see_all"),
                text = actionLabel,
                style = TravelType.Link,
                color = Travel.Ink,
            )
        }
    }
}

@Composable
fun LastTripHero(
    viary: Viary,
    destination: String,
    dateLabel: String?,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(272.dp)
            .shadow(18.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.25f), spotColor = Travel.Ink.copy(alpha = 0.25f))
            .clip(shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag("home_last_trip"),
    ) {
        val fallbackCover = painterResource(R.drawable.ic_card_plan)
        if (viary.selectedImage.isNullOrBlank()) {
            Image(
                painter = fallbackCover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = viary.selectedImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                error = fallbackCover,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.25f to Color.Transparent,
                        0.55f to Travel.Ink.copy(alpha = 0.6f),
                        1f to Travel.Ink.copy(alpha = 0.92f),
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, end = 18.dp, bottom = 82.dp)
        ) {
            Text(
                text = "${viary.origin} → $destination",
                style = TravelType.Meta,
                color = White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = viary.name,
                style = TravelType.CardTitle,
                color = White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .border(BorderStroke(1.dp, White.copy(alpha = 0.55f)), CircleShape)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.home_screen_distance, viary.kmEnd),
                        style = TravelType.Meta,
                        color = White,
                        maxLines = 1,
                    )
                }
                dateLabel?.let {
                    Text(text = it, style = TravelType.Meta, color = White.copy(alpha = 0.9f), maxLines = 1)
                }
            }
        }

        GlassButton(
            label = stringResource(R.string.home_screen_see_viary_button),
            onClick = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
        )
    }
}

@Composable
fun NewViaryRow(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(CircleShape)
            .background(Travel.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 10.dp, end = 18.dp)
            .testTag("home_new_viary"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Travel.Accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_screen_cta_subtitle),
                style = TravelType.RowTitle.copy(fontSize = 14.5.sp),
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 1.dp),
                text = stringResource(R.string.home_screen_cta_button),
                style = TravelType.Meta,
                color = Travel.Muted,
                maxLines = 1,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun HomeEmptyState(onStart: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = stringResource(R.string.home_empty_title))
        EmptyTripHero(onStart = onStart, modifier = Modifier.padding(top = 14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HomeTip(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.Route,
                iconBackground = Travel.Info,
                iconTint = Travel.Ink,
                label = stringResource(R.string.home_empty_tip_km),
            )
            HomeTip(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.Payments,
                iconBackground = Travel.Peach,
                iconTint = Travel.PeachText,
                label = stringResource(R.string.home_empty_tip_spend),
            )
            HomeTip(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                icon = Icons.Outlined.PhotoCamera,
                iconBackground = Travel.Info,
                iconTint = Travel.Ink,
                label = stringResource(R.string.home_empty_tip_photos),
            )
        }
    }
}

@Composable
private fun EmptyTripHero(onStart: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(330.dp)
            .shadow(18.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.22f), spotColor = Travel.Ink.copy(alpha = 0.22f))
            .clip(shape)
            .background(Travel.Ink)
            .testTag("home_empty_hero"),
    ) {
        IntroIllustration(background = Travel.Ink)

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .height(32.dp)
                .clip(CircleShape)
                .background(Travel.Ink.copy(alpha = 0.35f))
                .border(BorderStroke(1.dp, White.copy(alpha = 0.35f)), CircleShape)
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Travel.Accent)
            )
            Text(text = stringResource(R.string.home_empty_badge), style = TravelType.MetaStrong, color = White)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, end = 18.dp, bottom = 84.dp)
        ) {
            Text(
                text = stringResource(R.string.home_empty_headline),
                style = TravelType.CardTitle.copy(fontSize = 25.sp),
                color = White,
            )
            Text(
                modifier = Modifier.padding(top = 8.dp),
                text = stringResource(R.string.home_empty_body),
                style = TravelType.Subtitle.copy(fontSize = 14.sp),
                color = White.copy(alpha = 0.88f),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .fillMaxWidth()
                .height(60.dp)
                .clip(CircleShape)
                .background(Travel.Ink.copy(alpha = 0.5f))
                .border(BorderStroke(1.dp, White.copy(alpha = 0.35f)), CircleShape)
                .clickable(role = Role.Button, onClick = onStart)
                .testTag("home_empty_start"),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.home_screen_cta_button), style = TravelType.Button, color = White)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Travel.Accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun HomeTip(
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Travel.Surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
        }
        Text(text = label, style = TravelType.MetaStrong, color = Travel.Ink)
    }
}

@Composable
fun HomeScreenSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        ShimmerEffect(modifier = Modifier.width(180.dp).height(30.dp))
        ShimmerEffect(modifier = Modifier.padding(top = 8.dp).width(130.dp).height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ShimmerEffect(modifier = Modifier.weight(1f).height(64.dp))
            ShimmerEffect(modifier = Modifier.weight(1f).height(64.dp))
        }
        ShimmerEffect(modifier = Modifier.padding(top = 28.dp).fillMaxWidth().height(272.dp))
        ShimmerEffect(modifier = Modifier.padding(top = 14.dp).fillMaxWidth().height(66.dp))
    }
}

@Composable
private fun distanceParts(km: Float): Pair<String, String> {
    return stringResource(R.string.home_screen_distance_value, km) to stringResource(R.string.home_screen_distance_unit)
}
