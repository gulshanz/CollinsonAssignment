package com.gulshan.collinsonassignment.presentation.mvi

import app.cash.turbine.test
import com.gulshan.collinsonassignment.data.util.NetworkMonitor
import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.ActivityType
import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.model.SuitabilityLevel
import com.gulshan.collinsonassignment.domain.model.WeatherForecast
import com.gulshan.collinsonassignment.domain.usecase.GetActivityRankingsUseCase
import com.gulshan.collinsonassignment.domain.usecase.GetRecentCitiesUseCase
import com.gulshan.collinsonassignment.domain.usecase.RankingResult
import com.gulshan.collinsonassignment.domain.usecase.SearchCitiesUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val searchCitiesUseCase: SearchCitiesUseCase = mockk()
    private val getRecentCitiesUseCase: GetRecentCitiesUseCase = mockk()
    private val getActivityRankingsUseCase: GetActivityRankingsUseCase = mockk()
    private val networkMonitor: NetworkMonitor = mockk()

    private val testDispatcher = StandardTestDispatcher()

    private val sampleCity = City(
        id = 100L,
        name = "Innsbruck",
        latitude = 47.26,
        longitude = 11.40,
        country = "Austria",
        region = "Tyrol"
    )

    private val sampleRecommendation = ActivityRecommendation(
        activityType = ActivityType.SKIING,
        overallScore = 90,
        rank = 1,
        suitability = SuitabilityLevel.EXCELLENT,
        summaryReason = "Great snow",
        dailyScores = emptyList(),
        dailyForecasts = emptyList()
    )

    private val sampleRankingResult = RankingResult(
        forecast = WeatherForecast(city = sampleCity, dailyForecasts = emptyList(), isCached = false),
        rankings = listOf(sampleRecommendation)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { getRecentCitiesUseCase() } returns flowOf(emptyList())
        every { networkMonitor.isOnline } returns flowOf(true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState starts empty with recent cities observed`() = runTest {
        val viewModel = WeatherViewModel(
            searchCitiesUseCase,
            getRecentCitiesUseCase,
            getActivityRankingsUseCase,
            networkMonitor
        )

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertNull(initialState.selectedCity)
            assertTrue(initialState.searchResults.isEmpty())
            assertFalse(initialState.isLoadingForecast)
        }
    }

    @Test
    fun `OnCitySelected fetches activity rankings and updates state`() = runTest {
        coEvery { getActivityRankingsUseCase(sampleCity, forceRefresh = false) } returns Result.success(sampleRankingResult)

        val viewModel = WeatherViewModel(
            searchCitiesUseCase,
            getRecentCitiesUseCase,
            getActivityRankingsUseCase,
            networkMonitor
        )

        viewModel.onIntent(WeatherIntent.OnCitySelected(sampleCity))

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            val loadedState = awaitItem()

            assertEquals(sampleCity, loadedState.selectedCity)
            assertEquals(1, loadedState.activityRankings.size)
            assertEquals(ActivityType.SKIING, loadedState.activityRankings.first().activityType)
            assertFalse(loadedState.isLoadingForecast)
            assertFalse(loadedState.isOfflineMode)
        }
    }

    @Test
    fun `OnCitySelected sets isOfflineMode true when network fails and falls back to cache`() = runTest {
        val cachedRankingResult = sampleRankingResult.copy(
            forecast = sampleRankingResult.forecast.copy(isCached = true, isOfflineFallback = true)
        )
        coEvery { getActivityRankingsUseCase(sampleCity, forceRefresh = false) } returns Result.success(cachedRankingResult)

        val viewModel = WeatherViewModel(
            searchCitiesUseCase,
            getRecentCitiesUseCase,
            getActivityRankingsUseCase,
            networkMonitor
        )

        viewModel.onIntent(WeatherIntent.OnCitySelected(sampleCity))

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            val loadedState = awaitItem()

            assertTrue(loadedState.isOfflineMode)
        }
    }

    @Test
    fun `OnRefresh triggers forceRefresh ranking fetch`() = runTest {
        coEvery { getActivityRankingsUseCase(sampleCity, forceRefresh = false) } returns Result.success(sampleRankingResult)
        coEvery { getActivityRankingsUseCase(sampleCity, forceRefresh = true) } returns Result.success(sampleRankingResult)

        val viewModel = WeatherViewModel(
            searchCitiesUseCase,
            getRecentCitiesUseCase,
            getActivityRankingsUseCase,
            networkMonitor
        )

        viewModel.onIntent(WeatherIntent.OnCitySelected(sampleCity))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onIntent(WeatherIntent.OnRefresh)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(sampleCity, state.selectedCity)
            assertFalse(state.isRefreshing)
        }
    }
}
