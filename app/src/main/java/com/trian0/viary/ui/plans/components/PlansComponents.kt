package com.trian0.viary.ui.plans.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.trian0.viary.BuildConfig
import com.trian0.viary.R
import com.trian0.viary.ads.AdsConsentManager
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.ui.plans.daysUntil
import com.trian0.viary.ui.plandetail.planBaseDays
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import java.text.SimpleDateFormat

@Composable
fun PlanFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(if (selected) Travel.Ink else Travel.Surface)
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = TravelType.Chip,
            color = if (selected) White else Travel.Ink,
            maxLines = 1,
        )
    }
}

@Composable
fun PlanFeaturedCard(
    plan: PlanEntity,
    dateFormat: SimpleDateFormat,
    plannedDays: Int,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .shadow(18.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.22f), spotColor = Travel.Ink.copy(alpha = 0.22f))
            .clip(shape)
            .clickable(onClick = onOpen)
            .testTag("plan_featured"),
    ) {
        PlanCover(
            image = plan.coverImage,
            placeholder = { PlanFeaturedPlaceholder(it) },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.25f to Color.Transparent,
                        0.6f to Travel.Ink.copy(alpha = 0.55f),
                        1f to Travel.Ink.copy(alpha = 0.9f),
                    )
                )
        )

        plan.startDate?.let { start ->
            val days = daysUntil(start)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(White)
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (days <= 0) stringResource(R.string.plans_today)
                    else pluralStringResource(R.plurals.plans_in_days, days, days),
                    style = TravelType.MetaStrong,
                    color = Travel.Ink,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, end = 18.dp, bottom = 84.dp)
        ) {
            Text(
                text = planRouteLine(plan, dateFormat),
                style = TravelType.Meta,
                color = White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = plan.name,
                style = TravelType.CardTitle,
                color = White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            PlanProgress(planned = plannedDays, total = planBaseDays(plan), modifier = Modifier.padding(top = 10.dp))
        }

        GlassButton(
            label = stringResource(R.string.plans_open),
            onClick = onOpen,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
        )
    }
}

@Composable
private fun PlanProgress(planned: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(CircleShape)
                .background(White.copy(alpha = 0.3f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(planned / total.toFloat())
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Travel.Accent),
            )
        }
        Text(
            text = stringResource(R.string.plans_days_planned, planned, total),
            style = TravelType.Meta,
            color = White,
            maxLines = 1,
        )
    }
}

@Composable
fun GlassButton(label: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(CircleShape)
            .background(Travel.Ink.copy(alpha = 0.45f))
            .border(BorderStroke(1.dp, White.copy(alpha = 0.35f)), CircleShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = TravelType.GlassButton, color = White)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .size(46.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun PlanRow(
    plan: PlanEntity,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Travel.Surface)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 14.dp)
            .testTag("plan_item"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlanCover(
            image = plan.coverImage,
            placeholder = { PlanCalendarThumb(it) },
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(20.dp)),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = plan.name,
                style = TravelType.RowTitle,
                color = Travel.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 2.dp),
                text = planMeta(plan, dateFormat),
                style = TravelType.Meta,
                color = Travel.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Travel.Ink, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun PlansAdStrip(modifier: Modifier = Modifier) {
    val canRequestAds by AdsConsentManager.canRequestAds.collectAsState()
    if (!canRequestAds) return

    var loaded by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (loaded) Modifier else Modifier.height(0.dp).clipToBounds())
            .clip(RoundedCornerShape(14.dp))
            .background(Travel.AdStrip)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    adUnitId = BuildConfig.BANNER_AD_UNIT_ID
                    setAdSize(AdSize.BANNER)
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            loaded = true
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            loaded = false
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            },
            onRelease = { it.destroy() },
        )
    }
}

@Composable
fun PlanCalendarThumb(modifier: Modifier = Modifier, iconSize: Dp = 38.dp) {
    Box(modifier = modifier.background(Travel.Info), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ic_plan_calendar),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun PlanCover(
    image: String?,
    placeholder: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (image != null) {
        AsyncImage(model = image, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        placeholder(modifier)
    }
}

@Composable
private fun PlanFeaturedPlaceholder(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_card_plan),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

private fun routeText(plan: PlanEntity): String? =
    listOf(plan.origin, plan.destination).filter { it.isNotBlank() }
        .takeIf { it.isNotEmpty() }
        ?.joinToString(" → ")

private fun datesText(plan: PlanEntity, dateFormat: SimpleDateFormat): String? {
    val start = plan.startDate ?: return null
    return plan.endDate?.let { "${dateFormat.format(start)} – ${dateFormat.format(it)}" } ?: dateFormat.format(start)
}

private fun planRouteLine(plan: PlanEntity, dateFormat: SimpleDateFormat): String =
    listOfNotNull(routeText(plan), datesText(plan, dateFormat)).joinToString(" · ")

@Composable
private fun planMeta(plan: PlanEntity, dateFormat: SimpleDateFormat): String =
    listOfNotNull(datesText(plan, dateFormat) ?: stringResource(R.string.plans_no_dates), routeText(plan))
        .joinToString(" · ")
