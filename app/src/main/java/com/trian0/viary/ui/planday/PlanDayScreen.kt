package com.trian0.viary.ui.planday

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.data.database.entities.PlanActivityEntity
import com.trian0.viary.ui.newactivity.NewActivitySheet
import com.trian0.viary.ui.newactivity.formatDuration
import com.trian0.viary.ui.plandetail.MoneyFormatter
import com.trian0.viary.ui.plandetail.badgeColors
import com.trian0.viary.ui.plandetail.formatTime
import com.trian0.viary.ui.plandetail.icon
import com.trian0.viary.ui.plandetail.labelRes
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat

private val DisabledIcon = Color(0xFF9AA8AD)
private val ConnectorColor = Color(0xFFB9C6CA)

@Composable
fun PlanDayScreen(
    planId: String,
    firstDay: Int,
    onBack: () -> Unit,
    viewModel: PlanDayViewModel = koinViewModel(key = planId) { parametersOf(planId, firstDay) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlanDayView(
        state = uiState,
        onBack = onBack,
        onGoToDay = { viewModel.onIntent(PlanDayContract.PlanDayIntent.GoToDay(it)) },
        onDeleteActivity = { viewModel.onIntent(PlanDayContract.PlanDayIntent.DeleteActivity(it)) },
    )
}

@Composable
fun PlanDayView(
    state: PlanDayContract.PlanDayUiState,
    onBack: () -> Unit = {},
    onGoToDay: (Int) -> Unit = {},
    onDeleteActivity: (String) -> Unit = {},
) {
    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEMMMd"), locale) }
    val money = remember(locale) { MoneyFormatter(locale) }
    var showNewActivity by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PlanActivityEntity?>(null) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val day = state.day
    val editing = day?.activities?.firstOrNull { it.id == editingId }
    val plan = state.plan

    Box(modifier = Modifier.fillMaxSize().background(Travel.Background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .softShadow(CircleShape)
                        .clip(CircleShape)
                        .background(Travel.Surface)
                        .clickable(onClick = onBack)
                        .testTag("plan_day_back"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.plan_detail_back),
                        tint = Travel.Ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (day != null) {
                    DayPager(
                        current = state.selectedDay,
                        total = state.days.size,
                        onPrevious = { onGoToDay(state.selectedDay - 1) },
                        onNext = { onGoToDay(state.selectedDay + 1) },
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                    .background(Travel.Surface)
                    .padding(start = 22.dp, end = 22.dp, top = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Travel.Handle),
                )
                if (day == null) {
                    if (!state.isLoading) {
                        Text(
                            stringResource(R.string.plan_detail_not_found),
                            style = TravelType.Subtitle,
                            color = Travel.Muted,
                            modifier = Modifier.padding(top = 24.dp),
                        )
                    }
                } else {
                    Text(
                        text = day.date?.let { dateFormat.format(it) } ?: stringResource(R.string.plan_detail_no_date),
                        style = TravelType.Meta,
                        color = Travel.Muted,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    Text(
                        text = stringResource(R.string.plan_detail_day_number, day.number),
                        style = TravelType.SheetTitle,
                        color = Travel.Ink,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                    if (state.dayCost > 0) {
                        CostChip(stringResource(R.string.plan_day_estimated, money.format(state.dayCost)))
                    }
                    Timeline(day.activities, money, onEdit = { editingId = it.id }, onDelete = { pendingDelete = it })
                }
            }
        }

        if (day != null && plan != null) {
            TravelPrimaryButton(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 22.dp, end = 22.dp, bottom = 28.dp)
                    .testTag("plan_day_add"),
                label = stringResource(R.string.plan_day_add),
                onClick = { showNewActivity = true },
            )
        }
    }

    if ((showNewActivity || editing != null) && day != null && plan != null) {
        val dayLabel = stringResource(R.string.plan_detail_day_number, day.number) +
            (day.date?.let { " · " + dateFormat.format(it) } ?: "")
        NewActivitySheet(
            planId = plan.id,
            dayNumber = day.number,
            dayLabel = dayLabel,
            activity = editing,
            onDismiss = {
                showNewActivity = false
                editingId = null
            },
        )
    }

    pendingDelete?.let { activity ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Travel.Surface,
            title = { Text(stringResource(R.string.plan_day_delete_title), style = TravelType.SectionTitle, color = Travel.Ink) },
            text = {
                Text(
                    stringResource(R.string.plan_day_delete_message, activity.place, activity.dayNumber),
                    style = TravelType.Subtitle,
                    color = Travel.Muted,
                )
            },
            confirmButton = {
                TextButton(onClick = { onDeleteActivity(activity.id); pendingDelete = null }) {
                    Text(stringResource(R.string.plan_action_delete), color = Travel.PeachText)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.plan_action_cancel), color = Travel.Muted)
                }
            },
        )
    }
}

@Composable
private fun DayPager(current: Int, total: Int, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.softShadow(CircleShape).clip(CircleShape).background(Travel.Surface).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PagerButton(Icons.Rounded.ChevronLeft, stringResource(R.string.plan_day_previous), current > 1, onPrevious)
        Text(
            stringResource(R.string.plan_day_pager, current, total),
            style = TravelType.FieldLabel.copy(fontWeight = FontWeight.SemiBold),
            color = Travel.Ink,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        PagerButton(Icons.Rounded.ChevronRight, stringResource(R.string.plan_day_next), current < total, onNext)
    }
}

@Composable
private fun PagerButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (enabled) Travel.Ink else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = if (enabled) Color.White else DisabledIcon, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun CostChip(text: String) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(Travel.Peach)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TravelType.MetaStrong, color = Travel.PeachText)
    }
}

@Composable
private fun Timeline(
    activities: List<PlanActivityEntity>,
    money: MoneyFormatter,
    onEdit: (PlanActivityEntity) -> Unit,
    onDelete: (PlanActivityEntity) -> Unit,
) {
    if (activities.isEmpty()) {
        Text(
            stringResource(R.string.plan_day_empty),
            style = TravelType.Subtitle,
            color = Travel.Muted,
            modifier = Modifier.padding(top = 20.dp).testTag("plan_day_empty"),
        )
        return
    }
    LazyColumn(
        modifier = Modifier.testTag("plan_day_timeline"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
    ) {
        items(activities, key = { it.id }) { activity ->
            if (activity !== activities.first()) Connector()
            ActivityRow(activity, money, onEdit = { onEdit(activity) }, onDelete = { onDelete(activity) })
        }
    }
}

@Composable
private fun ActivityRow(activity: PlanActivityEntity, money: MoneyFormatter, onEdit: () -> Unit, onDelete: () -> Unit) {
    val (badgeBackground, badgeTint) = activity.category.badgeColors()
    val subtitle = listOfNotNull(
        stringResource(activity.category.labelRes()),
        activity.durationMinutes?.let(::formatDuration),
        activity.cost?.let(money::format),
    ).joinToString(" · ")

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            formatTime(activity.startMinutes),
            style = TravelType.FieldLabel.copy(fontWeight = FontWeight.SemiBold),
            color = Travel.Ink,
            modifier = Modifier.width(42.dp),
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Travel.Field)
                .clickable(onClickLabel = stringResource(R.string.edit_activity_title), onClick = onEdit)
                .padding(start = 9.dp, top = 9.dp, end = 4.dp, bottom = 9.dp)
                .testTag("plan_activity"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(badgeBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(activity.category.icon(), contentDescription = null, tint = badgeTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(activity.place, style = TravelType.RowTitle, color = Travel.Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = TravelType.Meta, color = Travel.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                activity.notes?.let {
                    Text(it, style = TravelType.Meta, color = Travel.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onDelete).testTag("plan_activity_delete"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.plan_action_delete), tint = Travel.Muted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun Connector() {
    Row(modifier = Modifier.height(22.dp)) {
        Spacer(Modifier.width(42.dp + 10.dp + 18.dp))
        Canvas(modifier = Modifier.width(2.dp).fillMaxSize()) {
            drawLine(
                color = ConnectorColor,
                start = Offset(size.width / 2, 0f),
                end = Offset(size.width / 2, size.height),
                strokeWidth = size.width,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
            )
        }
    }
}

private fun Modifier.softShadow(shape: Shape) =
    shadow(4.dp, shape, ambientColor = Travel.Ink.copy(alpha = 0.07f), spotColor = Travel.Ink.copy(alpha = 0.07f))
