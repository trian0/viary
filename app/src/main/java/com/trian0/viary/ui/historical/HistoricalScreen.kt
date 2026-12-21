package com.trian0.viary.ui.historical

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.trian0.viary.MainViewModel
import com.trian0.viary.R
import com.trian0.viary.data.models.Checkpoint
import com.trian0.viary.data.models.Viary
import com.trian0.viary.data.utils.formatMoney
import com.trian0.viary.ui.components.ShimmerEffect
import com.trian0.viary.ui.plans.components.PlansAdStrip
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoricalScreen(
    mainViewModel: MainViewModel,
    viewModel: HistoricalViewModel = koinViewModel(),
    onViaryClick: (String) -> Unit = {},
    onNavigateCreate: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyViary = viewModel.completedPaged.collectAsLazyPagingItems()
    val country by mainViewModel.country.collectAsStateWithLifecycle()

    HistoricalScreenView(
        lazyViary = lazyViary,
        lastCheckpoints = uiState.lastCheckpoints,
        totalSpent = uiState.totalSpent,
        symbol = country.symbol,
        isCountryLoading = country.loading,
        onViaryClick = onViaryClick,
        onNavigateCreate = onNavigateCreate,
    )
}

@Composable
fun HistoricalScreenView(
    lazyViary: LazyPagingItems<Viary>,
    modifier: Modifier = Modifier,
    lastCheckpoints: Map<String, Checkpoint?> = emptyMap(),
    totalSpent: Map<String, Double> = emptyMap(),
    symbol: String = "",
    isCountryLoading: Boolean = false,
    onViaryClick: (String) -> Unit = {},
    onNavigateCreate: () -> Unit = {},
) {
    val loadState = lazyViary.loadState
    val isLoading = loadState.refresh is LoadState.Loading && lazyViary.itemCount == 0
    val isEmpty = lazyViary.itemCount == 0 && !isLoading
    val reachedEnd = loadState.append.endOfPaginationReached

    val locale = LocalLocale.current.platformLocale
    val dateFormat = remember(locale) { DateFormat.getDateInstance(DateFormat.MEDIUM, locale) }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("historical_list"),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(contentType = "header") {
            HistoricalHeader(modifier = Modifier.padding(bottom = 4.dp))
        }

        when {
            isLoading -> item(contentType = "skeleton") { HistoricalSkeleton() }

            isEmpty -> Unit

            else -> {
                items(
                    count = lazyViary.itemCount,
                    key = lazyViary.itemKey { it.id },
                    contentType = lazyViary.itemContentType { "viary" }
                ) { index ->
                    val viary = lazyViary[index] ?: return@items
                    HistoricalTripCard(
                        viary = viary,
                        destination = lastCheckpoints[viary.id]?.placeName.orEmpty(),
                        dateLabel = viary.departureTime?.let(dateFormat::format),
                        spentLabel = totalSpent[viary.id]
                            ?.takeUnless { isCountryLoading }
                            ?.let { formatMoney(it, symbol, locale) },
                        onClick = { onViaryClick(viary.id) },
                    )
                }

                if (loadState.append is LoadState.Loading) {
                    item(contentType = "loader") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .wrapContentSize(Alignment.Center)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }

        if (!isLoading && (isEmpty || reachedEnd)) {
            item(contentType = "next_journey") {
                NextJourneyRow(onClick = onNavigateCreate)
            }
        }

        item(contentType = "ad") { PlansAdStrip() }
    }
}

@Composable
private fun HistoricalSkeleton() {
    ShimmerEffect(modifier = Modifier.fillMaxWidth().height(340.dp))
}

@Preview(showBackground = true, locale = "pt")
@Preview(showBackground = true, locale = "es")
@Preview(showBackground = true, locale = "fr")
@Preview(showBackground = true)
@Composable
fun HistoricalScreenWithViaryPreview() {
    val viary = Viary(
        name = "Rota do Sol",
        origin = "Salvador",
        departureTime = Date(),
        initialBudget = 0.0,
        kmEnd = 120f,
        status = Viary.ViaryStatus.COMPLETED,
        climate = "SUNNY",
        selectedImage = null
    )
    val pagingData = flowOf(PagingData.from(listOf(viary))).collectAsLazyPagingItems()

    HistoricalScreenView(
        lazyViary = pagingData,
        lastCheckpoints = mapOf(viary.id to Checkpoint(viaryId = viary.id, placeName = "Praia do Forte")),
        totalSpent = mapOf(viary.id to 225.5),
        symbol = "R$",
    )
}

@Preview(showBackground = true, locale = "pt")
@Preview(showBackground = true, locale = "es")
@Preview(showBackground = true, locale = "fr")
@Preview(showBackground = true)
@Composable
fun HistoricalScreenEmptyPreview() {
    val pagingData = flowOf(PagingData.empty<Viary>()).collectAsLazyPagingItems()
    HistoricalScreenView(lazyViary = pagingData)
}
