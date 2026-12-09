package com.gulshan.collinsonassignment.presentation.mvi

import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.City

data class WeatherUiState(
    val searchQuery: String = "",
    val searchResults: List<City> = emptyList(),
    val isSearching: Boolean = false,
    val recentCities: List<City> = emptyList(),
    val selectedCity: City? = null,
    val activityRankings: List<ActivityRecommendation> = emptyList(),
    val isLoadingForecast: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOfflineMode: Boolean = false,
    val selectedActivity: ActivityRecommendation? = null,
    val errorMessage: String? = null
)

sealed interface WeatherIntent {
    data class OnSearchQueryChanged(val query: String) : WeatherIntent
    data class OnCitySelected(val city: City) : WeatherIntent
    data object OnRefresh : WeatherIntent
    data class OnActivitySelected(val activity: ActivityRecommendation) : WeatherIntent
    data object OnClearSearch : WeatherIntent
    data object OnDismissError : WeatherIntent
}

sealed interface WeatherUiEvent {
    data class ShowSnackbar(val message: String) : WeatherUiEvent
}
