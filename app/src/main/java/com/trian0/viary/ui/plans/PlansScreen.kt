package com.trian0.viary.ui.plans

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trian0.viary.R
import com.trian0.viary.data.database.entities.PlanEntity
import com.trian0.viary.ui.newplan.NewPlanSheet
import com.trian0.viary.ui.plans.components.PlanFeaturedCard
import com.trian0.viary.ui.plans.components.PlanFilterChip
import com.trian0.viary.ui.plans.components.PlanRow
import com.trian0.viary.ui.plans.components.PlansAdStrip
import com.trian0.viary.ui.theme.Travel
import com.trian0.viary.ui.theme.TravelType
import com.trian0.viary.ui.theme.White
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date

private const val DRAFTS_PREVIEW_COUNT = 3

@Composable
fun PlansScreen(
    viewModel: PlansViewModel = koinViewModel(),
    onPlanClick: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showNewPlan by rememberSaveable { mutableStateOf(false) }

    PlansScreenView(
        state = uiState,
        onFilterSelected = { viewModel.onIntent(PlansContract.PlansIntent.SelectFilter(it)) },
        onNewPlan = { showNewPlan = true },
        onPlanClick = onPlanClick,
    )

    if (showNewPlan) {
        NewPlanSheet(onDismiss = { showNewPlan = false })
    }
}

@Composable
fun PlansScreenView(
    state: PlansContract.PlansUiState,
    onFilterSelected: (PlansContract.Filter) -> Unit = {},
    onPlanClick: (String) -> Unit = {},
    onNewPlan: () -> Unit = {},
) {
    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { SimpleDateFormat("MMM dd", locale) }
    val showingUpcoming = state.filter == PlansContract.Filter.UPCOMING
    val featured = state.upcoming.firstOrNull().takeIf { showingUpcoming }
    val upcomingRest = if (showingUpcoming) state.upcoming.drop(1) else emptyList()
    val draftsShown = if (showingUpcoming) state.drafts.take(DRAFTS_PREVIEW_COUNT) else state.drafts

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Travel.Background)
            .testTag("plans_list"),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 16.dp),
    ) {
        item(contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Column {
                        Text(stringResource(R.string.plans_title), style = TravelType.ScreenTitle, color = Travel.Ink)
                        Text(
                            modifier = Modifier.padding(top = 2.dp),
                            text = stringResource(R.string.plans_subtitle),
                            style = TravelType.Subtitle,
                            color = Travel.Muted,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Travel.Ink)
                        .clickable(onClick = onNewPlan)
                        .testTag("plans_new"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.plans_new), tint = White)
                }
            }
        }

        item(contentType = "filters") {
            Row(
                modifier = Modifier.padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlansContract.Filter.entries.forEach { filter ->
                    PlanFilterChip(
                        label = stringResource(filter.labelRes()),
                        selected = state.filter == filter,
                        onClick = { onFilterSelected(filter) },
                    )
                }
            }
        }

        if (!state.isLoading && featured == null && upcomingRest.isEmpty() && draftsShown.isEmpty()) {
            item(contentType = "empty") {
                Text(
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .testTag("plans_empty"),
                    text = stringResource(
                        if (showingUpcoming) R.string.plans_empty_upcoming else R.string.plans_empty_drafts
                    ),
                    style = TravelType.Subtitle,
                    color = Travel.Muted,
                )
            }
        }

        featured?.let { plan ->
            item(key = plan.id, contentType = "featured") {
                PlanFeaturedCard(
                    plan = plan,
                    dateFormat = dateFormat,
                    plannedDays = state.plannedDays[plan.id] ?: 0,
                    onOpen = { onPlanClick(plan.id) },
                    modifier = Modifier.padding(top = 18.dp),
                )
            }
        }

        items(upcomingRest, key = { it.id }, contentType = { "plan" }) { plan ->
            PlanRow(plan, dateFormat, onClick = { onPlanClick(plan.id) }, modifier = Modifier.padding(top = 12.dp))
        }

        if (showingUpcoming && draftsShown.isNotEmpty()) {
            item(contentType = "drafts_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.plans_drafts_section), style = TravelType.SectionTitle, color = Travel.Ink)
                    Text(
                        modifier = Modifier.clickable { onFilterSelected(PlansContract.Filter.DRAFTS) },
                        text = stringResource(R.string.plans_see_all),
                        style = TravelType.Link.copy(textDecoration = TextDecoration.Underline),
                        color = Travel.Ink,
                    )
                }
            }
        }

        items(draftsShown, key = { it.id }, contentType = { "plan" }) { plan ->
            PlanRow(plan, dateFormat, onClick = { onPlanClick(plan.id) }, modifier = Modifier.padding(top = 12.dp))
        }

        item(contentType = "ad") {
            PlansAdStrip(modifier = Modifier.padding(top = 12.dp))
        }
    }
}

private fun PlansContract.Filter.labelRes() = when (this) {
    PlansContract.Filter.UPCOMING -> R.string.plans_filter_upcoming
    PlansContract.Filter.DRAFTS -> R.string.plans_filter_drafts
}

@Preview(showBackground = true)
@Composable
private fun PlansScreenPreview() {
    val day = 24 * 60 * 60 * 1000L
    val now = Date()
    fun plan(name: String, destination: String, start: Long?, end: Long? = null) = PlanEntity(
        name = name, origin = "São Paulo", destination = destination,
        startDate = start?.let { Date(now.time + it * day) }, endDate = end?.let { Date(now.time + it * day) },
        coverImage = null, createdAt = now,
    )
    PlansScreenView(
        PlansContract.PlansUiState(
            isLoading = false,
            upcoming = listOf(plan("Paraty Weekend", "Paraty", 12, 14), plan("Chapada Diamantina", "Lençóis", 40, 46)),
            drafts = listOf(plan("Serra da Mantiqueira", "Monte Verde", null)),
        )
    )
}
