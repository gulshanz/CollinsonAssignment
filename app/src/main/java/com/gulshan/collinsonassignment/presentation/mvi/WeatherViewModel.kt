package com.gulshan.collinsonassignment.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gulshan.collinsonassignment.data.util.NetworkMonitor
import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.usecase.GetActivityRankingsUseCase
import com.gulshan.collinsonassignment.domain.usecase.GetRecentCitiesUseCase
import com.gulshan.collinsonassignment.domain.usecase.SearchCitiesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class WeatherViewModel(
    private val searchCitiesUseCase: SearchCitiesUseCase,
    private val getRecentCitiesUseCase: GetRecentCitiesUseCase,
    private val getActivityRankingsUseCase: GetActivityRankingsUseCase,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<WeatherUiEvent>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var searchJob: Job? = null

    init {
        observeRecentCities()
        observeNetworkStatus()
        setupSearchDebounce()
    }

    fun onIntent(intent: WeatherIntent) {
        when (intent) {
            is WeatherIntent.OnSearchQueryChanged -> handleSearchQueryChanged(intent.query)
            is WeatherIntent.OnCitySelected -> handleCitySelected(intent.city)
            is WeatherIntent.OnRefresh -> handleRefresh()
            is WeatherIntent.OnActivitySelected -> handleActivitySelected(intent.activity)
            is WeatherIntent.OnClearSearch -> handleClearSearch()
            is WeatherIntent.OnDismissError -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun observeRecentCities() {
        getRecentCitiesUseCase()
            .onEach { recents ->
                _uiState.update { it.copy(recentCities = recents) }
                if (_uiState.value.selectedCity == null && recents.isNotEmpty()) {
                    handleCitySelected(recents.first())
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeNetworkStatus() {
        networkMonitor.isOnline
            .onEach { isOnline ->
                if (!isOnline) {
                    _uiState.update { it.copy(isOfflineMode = true) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun setupSearchDebounce() {
        searchQueryFlow
            .debounce(300L)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.trim().length >= 2) {
                    performSearch(query)
                } else {
                    _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun handleSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, isSearching = query.trim().length >= 2) }
        searchQueryFlow.value = query
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchCitiesUseCase(query)
                .onSuccess { cities ->
                    _uiState.update { it.copy(searchResults = cities, isSearching = false) }
                }
                .onFailure { error ->
                    if (error is CancellationException) return@launch
                    _uiState.update { it.copy(isSearching = false) }
                    _eventChannel.send(WeatherUiEvent.ShowSnackbar("Search failed: ${error.localizedMessage ?: "Unknown error"}"))
                }
        }
    }

    private fun handleCitySelected(city: City) {
        _uiState.update {
            it.copy(
                selectedCity = city,
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false,
                isLoadingForecast = true,
                errorMessage = null
            )
        }
        fetchRankings(city, forceRefresh = false)
    }

    private fun handleRefresh() {
        val city = _uiState.value.selectedCity ?: return
        _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
        fetchRankings(city, forceRefresh = true)
    }

    private fun handleActivitySelected(activity: ActivityRecommendation) {
        _uiState.update {
            val nextSelected = if (it.selectedActivity?.activityType == activity.activityType) null else activity
            it.copy(selectedActivity = nextSelected)
        }
    }

    private fun handleClearSearch() {
        _uiState.update { it.copy(searchQuery = "", searchResults = emptyList(), isSearching = false) }
        searchQueryFlow.value = ""
    }

    private fun fetchRankings(city: City, forceRefresh: Boolean) {
        viewModelScope.launch {
            getActivityRankingsUseCase(city, forceRefresh)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            selectedCity = city,
                            activityRankings = result.rankings,
                            isLoadingForecast = false,
                            isRefreshing = false,
                            isOfflineMode = result.forecast.isOfflineFallback,
                            selectedActivity = result.rankings.firstOrNull(),
                            errorMessage = null
                        )
                    }
                    if (result.forecast.isOfflineFallback) {
                        _eventChannel.send(WeatherUiEvent.ShowSnackbar("Loaded cached forecast (Offline)"))
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingForecast = false,
                            isRefreshing = false,
                            errorMessage = error.localizedMessage ?: "Failed to load weather forecast"
                        )
                    }
                }
        }
    }
}
