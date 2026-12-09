package com.gulshan.collinsonassignment.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gulshan.collinsonassignment.presentation.mvi.WeatherIntent
import com.gulshan.collinsonassignment.presentation.mvi.WeatherUiEvent
import com.gulshan.collinsonassignment.presentation.mvi.WeatherViewModel
import com.gulshan.collinsonassignment.presentation.ui.components.ActivityCard
import com.gulshan.collinsonassignment.presentation.ui.components.CitySearchBar
import com.gulshan.collinsonassignment.presentation.ui.components.EmptyStateCard
import com.gulshan.collinsonassignment.presentation.ui.components.ErrorCard
import com.gulshan.collinsonassignment.presentation.ui.components.OfflineCacheBanner
import com.gulshan.collinsonassignment.presentation.ui.components.SelectedCityCard

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                is WeatherUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Activity Forecast Ranker",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "7-Day weather suitability ranking for top activities",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                CitySearchBar(
                    query = uiState.searchQuery,
                    onQueryChanged = { viewModel.onIntent(WeatherIntent.OnSearchQueryChanged(it)) },
                    onClearQuery = { viewModel.onIntent(WeatherIntent.OnClearSearch) },
                    isSearching = uiState.isSearching,
                    searchResults = uiState.searchResults,
                    recentCities = uiState.recentCities,
                    onCitySelected = { viewModel.onIntent(WeatherIntent.OnCitySelected(it)) }
                )
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.onIntent(WeatherIntent.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isOfflineMode) {
                    item {
                        OfflineCacheBanner()
                    }
                }

                val selectedCity = uiState.selectedCity
                if (selectedCity != null) {
                    item {
                        SelectedCityCard(
                            city = selectedCity,
                            onRefreshClick = { viewModel.onIntent(WeatherIntent.OnRefresh) },
                            isRefreshing = uiState.isRefreshing
                        )
                    }
                }

                if (uiState.isLoadingForecast) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Analyzing 7-day weather forecast...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if ((uiState.errorMessage != null) && !uiState.isLoadingForecast) {
                    item {
                        ErrorCard(
                            message = uiState.errorMessage ?: "Failed to load weather",
                            onRetryClick = { viewModel.onIntent(WeatherIntent.OnRefresh) }
                        )
                    }
                }

                if (selectedCity == null && !uiState.isLoadingForecast && uiState.recentCities.isEmpty()) {
                    item {
                        EmptyStateCard()
                    }
                }

                if (!uiState.isLoadingForecast && uiState.activityRankings.isNotEmpty()) {
                    item {
                        Text(
                            text = "Ranked Activities (Next 7 Days)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(
                        items = uiState.activityRankings,
                        key = { it.activityType.name }
                    ) { recommendation ->
                        val isExpanded = uiState.selectedActivity?.activityType == recommendation.activityType
                        ActivityCard(
                            recommendation = recommendation,
                            isExpanded = isExpanded,
                            onCardClick = {
                                viewModel.onIntent(WeatherIntent.OnActivitySelected(recommendation))
                            }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
