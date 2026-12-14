package com.trian0.viary.ui.plandetail

import android.text.format.DateFormat
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.ui.text.style.TextDecoration
import com.trian0.viary.ui.plans.components.DashedActionButton
import com.trian0.viary.ui.plans.components.TravelPrimaryButton
import androidx.compose.runtime.saveable.rememberSaveable
import com.trian0.viary.data.database.entities.PlanStayEntity
import com.trian0.viary.ui.newstay.NewStaySheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.ui.plans.components.PlanCalendarThumb
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun PlanDetailScreen(
    planId: String,
    onBack: () -> Unit,
    onOpenDay: (Int) -> Unit,
    canStartViary: Boolean,
    onStartViary: () -> Unit,
    viewModel: PlanDetailViewModel = koinViewModel(key = planId) { parametersOf(planId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PlanDetailContract.PlanDetailEffect.Deleted -> onBack()
            }
        }
    }

    PlanDetailView(
        state = uiState,
        onBack = onBack,
        onTabSelected = { viewModel.onIntent(PlanDetailContract.PlanDetailIntent.SelectTab(it)) },
        onDayToggled = { viewModel.onIntent(PlanDetailContract.PlanDetailIntent.ToggleDay(it)) },
        onOpenDay = onOpenDay,
        showStartViary = canStartViary,
        onStartViary = onStartViary,
        onAddDay = { viewModel.onIntent(PlanDetailContract.PlanDetailIntent.AddDay) },
        onDeletePlan = { viewModel.onIntent(PlanDetailContract.PlanDetailIntent.DeletePlan) },
        onDeleteStay = { viewModel.onIntent(PlanDetailContract.PlanDetailIntent.DeleteStay(it)) },
    )
}

@Composable
fun PlanDetailView(
    state: PlanDetailContract.PlanDetailUiState,
    onBack: () -> Unit = {},
    onTabSelected: (PlanDetailContract.Tab) -> Unit = {},
    onDayToggled: (Int) -> Unit = {},
    onOpenDay: (Int) -> Unit = {},
    showStartViary: Boolean = false,
    onStartViary: () -> Unit = {},
    onAddDay: () -> Unit = {},
    onDeletePlan: () -> Unit = {},
    onDeleteStay: (String) -> Unit = {},
) {
    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEMMMd"), locale) }
    val money = remember(locale) { MoneyFormatter(locale) }
    val plan = state.plan
    var confirmingDelete by remember { mutableStateOf(false) }
    val startButtonVisible = showStartViary && plan != null
    val listBottomPadding = if (startButtonVisible) 112.dp else 24.dp

    Box(modifier = Modifier.fillMaxSize().background(Travel.Background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(4.dp, CircleShape, ambientColor = Travel.Ink.copy(alpha = 0.07f), spotColor = Travel.Ink.copy(alpha = 0.07f))
                        .clip(CircleShape)
                        .background(Travel.Surface)
                        .clickable(onClick = onBack)
                        .testTag("plan_detail_back"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.plan_detail_back),
                        tint = Travel.Ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (plan != null) {
                        Text(
                            plan.name,
                            style = TravelType.DetailTitle,
                            color = Travel.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        datesText(plan.startDate, plan.endDate, dateFormat)?.let {
                            Text(it, style = TravelType.Meta, color = Travel.Muted, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
                if (plan != null) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(4.dp, CircleShape, ambientColor = Travel.Ink.copy(alpha = 0.07f), spotColor = Travel.Ink.copy(alpha = 0.07f))
                            .clip(CircleShape)
                            .background(Travel.Surface)
                            .clickable { confirmingDelete = true }
                            .testTag("plan_detail_delete"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.plan_detail_delete),
                            tint = Travel.Ink,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.size(46.dp))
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
                when {
                    plan == null && !state.isLoading -> Text(
                        stringResource(R.string.plan_detail_not_found),
                        style = TravelType.Subtitle,
                        color = Travel.Muted,
                        modifier = Modifier.padding(top = 24.dp),
                    )
                    plan != null -> {
                        Row(modifier = Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlanDetailContract.Tab.entries.forEach { tab ->
                                DetailTab(
                                    label = stringResource(tab.labelRes()),
                                    selected = state.tab == tab,
                                    onClick = { onTabSelected(tab) },
                                )
                            }
                        }
                        when (state.tab) {
                            PlanDetailContract.Tab.ITINERARY -> ItineraryTab(state, dateFormat, money, listBottomPadding, onDayToggled, onOpenDay, onAddDay)
                            PlanDetailContract.Tab.STAY -> StayTab(state, listBottomPadding, onDeleteStay)
                            PlanDetailContract.Tab.BUDGET -> BudgetTab(state, money, listBottomPadding)
                        }
                    }
                }
            }
        }
        if (startButtonVisible) {
            TravelPrimaryButton(
                label = stringResource(R.string.plan_detail_start_viary),
                onClick = onStartViary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 22.dp, end = 22.dp, bottom = 24.dp)
                    .testTag("plan_detail_start_viary"),
            )
        }
    }

    if (confirmingDelete && plan != null) {
        DeletePlanDialog(
            name = plan.name,
            onConfirm = { confirmingDelete = false; onDeletePlan() },
            onDismiss = { confirmingDelete = false },
        )
    }
}

@Composable
private fun DeletePlanDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Travel.Surface,
        title = { Text(stringResource(R.string.plan_detail_delete_title), style = TravelType.SectionTitle, color = Travel.Ink) },
        text = { Text(stringResource(R.string.plan_detail_delete_message, name), style = TravelType.Subtitle, color = Travel.Muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.plan_action_delete), color = Travel.PeachText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.plan_action_cancel), color = Travel.Muted) }
        },
    )
}

@Composable
private fun DetailTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(if (selected) Travel.Ink else Travel.Field)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = TravelType.Chip, color = if (selected) Color.White else Travel.Ink)
    }
}

@Composable
private fun ItineraryTab(
    state: PlanDetailContract.PlanDetailUiState,
    dateFormat: SimpleDateFormat,
    money: MoneyFormatter,
    bottomPadding: Dp,
    onDayToggled: (Int) -> Unit,
    onOpenDay: (Int) -> Unit,
    onAddDay: () -> Unit,
) {
    val plan = state.plan ?: return
    val heading = listOf(plan.origin, plan.destination).filter { it.isNotBlank() }.joinToString(" → ").ifEmpty { plan.name }

    LazyColumn(
        modifier = Modifier.testTag("plan_detail_days"),
        contentPadding = PaddingValues(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(heading, style = TravelType.DetailTitle, color = Travel.Ink)
        }
        item {
            Row(modifier = Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryCard(stringResource(R.string.plan_detail_days), state.days.size.toString(), peach = false, modifier = Modifier.weight(1f))
                SummaryCard(stringResource(R.string.plan_detail_budget), money.format(state.totalCost), peach = true, modifier = Modifier.weight(1f))
                SummaryCard(stringResource(R.string.plan_detail_activities), state.activityCount.toString(), peach = false, modifier = Modifier.weight(1f))
            }
        }
        items(state.days, key = { it.number }) { day ->
            DayCard(
                day = day,
                dateFormat = dateFormat,
                expanded = state.expandedDay == day.number,
                onToggle = { onDayToggled(day.number) },
                onOpen = { onOpenDay(day.number) },
            )
        }
        if (plan.startDate == null) {
            item {
                DashedActionButton(
                    label = stringResource(R.string.plan_detail_add_day),
                    onClick = onAddDay,
                    modifier = Modifier.testTag("plan_detail_add_day"),
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, peach: Boolean, modifier: Modifier = Modifier) {
    val textColor = if (peach) Travel.PeachText else Travel.Ink
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (peach) Travel.Peach else Travel.Field)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(label, style = TravelType.Meta.copy(fontWeight = FontWeight.Medium), color = if (peach) textColor else Travel.Muted, maxLines = 1)
        Text(
            value,
            style = TravelType.Stat,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun DayCard(day: PlanDay, dateFormat: SimpleDateFormat, expanded: Boolean, onToggle: () -> Unit, onOpen: () -> Unit) {
    val kicker = day.date?.let { dateFormat.format(it) } ?: stringResource(R.string.plan_detail_no_date)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Travel.Field)
            .animateContentSize()
            .padding(start = 10.dp, top = 10.dp, end = 14.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle).testTag("plan_day_${day.number}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlanCalendarThumb(
                modifier = Modifier.size(width = 66.dp, height = 56.dp).clip(RoundedCornerShape(16.dp)),
                iconSize = 40.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(kicker, style = TravelType.Meta, color = Travel.Muted)
                Text(
                    stringResource(R.string.plan_detail_day_number, day.number),
                    style = TravelType.RowTitle,
                    color = Travel.Ink,
                    modifier = Modifier.padding(top = 1.dp),
                )
                when {
                    day.outsideDates -> DayBadge(stringResource(R.string.plan_detail_outside_dates))
                    day.activities.isEmpty() -> DayBadge(stringResource(R.string.plan_detail_not_planned))
                }
            }
            Icon(
                if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Travel.Ink,
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                day.activities.forEach { activity ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Text(
                            formatTime(activity.startMinutes),
                            style = TravelType.FieldLabel.copy(fontWeight = FontWeight.SemiBold),
                            color = Travel.Ink,
                            modifier = Modifier.width(44.dp),
                        )
                        Column {
                            Text(stringResource(dayPart(activity.startMinutes).labelRes()), style = TravelType.Meta, color = Travel.Muted)
                            Text(activity.place, style = TravelType.FieldText, color = Travel.Ink)
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.plan_detail_open_day),
                    style = TravelType.Link.copy(textDecoration = TextDecoration.Underline),
                    color = Travel.Ink,
                    modifier = Modifier.clickable(onClick = onOpen).padding(vertical = 4.dp).testTag("plan_day_open_${day.number}"),
                )
            }
        }
    }
}

@Composable
private fun DayBadge(text: String) {
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .height(22.dp)
            .clip(CircleShape)
            .background(Travel.Peach)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TravelType.Badge, color = Travel.PeachText)
    }
}

@Composable
private fun StayTab(state: PlanDetailContract.PlanDetailUiState, bottomPadding: Dp, onDeleteStay: (String) -> Unit) {
    var showNewStay by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PlanStayEntity?>(null) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val editing = state.stays.firstOrNull { it.id == editingId }

    LazyColumn(
        modifier = Modifier.testTag("plan_detail_stays"),
        contentPadding = PaddingValues(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text(stringResource(R.string.plan_detail_stay_title), style = TravelType.DetailTitle, color = Travel.Ink) }
        if (state.stays.isEmpty()) {
            item {
                Text(stringResource(R.string.plan_detail_stay_empty), style = TravelType.Subtitle, color = Travel.Muted)
            }
        }
        items(state.stays, key = { it.id }) { stay ->
            StayCard(stay, onEdit = { editingId = stay.id }, onDelete = { pendingDelete = stay })
        }
        item {
            DashedActionButton(
                label = stringResource(R.string.plan_detail_add_stay),
                onClick = { showNewStay = true },
                modifier = Modifier.testTag("plan_detail_add_stay"),
            )
        }
    }

    val planId = state.plan?.id
    if ((showNewStay || editing != null) && planId != null) {
        NewStaySheet(
            planId = planId,
            stay = editing,
            onDismiss = {
                showNewStay = false
                editingId = null
            },
        )
    }

    pendingDelete?.let { stay ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Travel.Surface,
            title = { Text(stringResource(R.string.plan_stay_delete_title), style = TravelType.SectionTitle, color = Travel.Ink) },
            text = { Text(stringResource(R.string.plan_stay_delete_message, stay.name), style = TravelType.Subtitle, color = Travel.Muted) },
            confirmButton = {
                TextButton(onClick = { onDeleteStay(stay.id); pendingDelete = null }) {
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
private fun StayCard(stay: PlanStayEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Travel.Field)
            .clickable(onClickLabel = stringResource(R.string.edit_stay_title), onClick = onEdit)
            .padding(16.dp)
            .testTag("plan_stay"),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stay.name, style = TravelType.Button, color = Travel.Ink)
                stay.address?.let {
                    Text(it, style = TravelType.Subtitle, color = Travel.Muted, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onDelete).testTag("plan_stay_delete"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.plan_action_delete), tint = Travel.Muted, modifier = Modifier.size(20.dp))
            }
        }
        if (stay.checkInMinutes != null || stay.confirmation != null) {
            Row(modifier = Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StayInfo(stringResource(R.string.plan_detail_stay_checkin), stay.checkInMinutes?.let(::formatTime), Modifier.weight(1f))
                StayInfo(stringResource(R.string.plan_detail_stay_confirmation), stay.confirmation, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StayInfo(label: String, value: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = TravelType.Meta, color = Travel.Muted)
        Text(value ?: stringResource(R.string.plan_detail_stay_empty_value), style = TravelType.FieldText, color = Travel.Ink)
    }
}

@Composable
private fun BudgetTab(state: PlanDetailContract.PlanDetailUiState, money: MoneyFormatter, bottomPadding: Dp) {
    val costs = state.costs.sortedBy { it.category.ordinal }

    LazyColumn(
        modifier = Modifier.testTag("plan_detail_budget"),
        contentPadding = PaddingValues(top = 16.dp, bottom = bottomPadding),
    ) {
        item {
            Text(stringResource(R.string.plan_detail_budget_title), style = TravelType.SectionTitle, color = Travel.Ink)
        }
        item {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Travel.Peach)
                    .padding(16.dp),
            ) {
                Text(stringResource(R.string.plan_detail_estimated_total), style = TravelType.Meta.copy(fontWeight = FontWeight.Medium), color = Travel.PeachText)
                Text(
                    money.format(state.totalCost),
                    style = TravelType.ScreenTitle,
                    color = Travel.PeachText,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (costs.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.plan_detail_budget_empty),
                    style = TravelType.Subtitle,
                    color = Travel.Muted,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
        items(costs, key = { it.category }) { cost ->
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(cost.category.labelRes()), style = TravelType.FieldText.copy(fontWeight = FontWeight.Normal), color = Travel.Ink)
                    Text(money.format(cost.total), style = TravelType.FieldText.copy(fontWeight = FontWeight.SemiBold), color = Travel.Ink)
                }
                HorizontalDivider(color = Travel.Divider)
            }
        }
    }
}

private fun datesText(start: Date?, end: Date?, format: SimpleDateFormat): String? {
    if (start == null) return null
    return end?.let { "${format.format(start)} – ${format.format(it)}" } ?: format.format(start)
}

private fun PlanDetailContract.Tab.labelRes() = when (this) {
    PlanDetailContract.Tab.ITINERARY -> R.string.plan_detail_tab_itinerary
    PlanDetailContract.Tab.STAY -> R.string.plan_detail_tab_stay
    PlanDetailContract.Tab.BUDGET -> R.string.plan_detail_tab_budget
}

private fun DayPart.labelRes() = when (this) {
    DayPart.MORNING -> R.string.plan_detail_morning
    DayPart.AFTERNOON -> R.string.plan_detail_afternoon
    DayPart.EVENING -> R.string.plan_detail_evening
}
