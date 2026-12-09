package com.gulshan.collinsonassignment.domain.usecase

import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.model.WeatherForecast
import com.gulshan.collinsonassignment.domain.repository.CityRepository
import com.gulshan.collinsonassignment.domain.repository.WeatherRepository
import com.gulshan.collinsonassignment.domain.scorer.ActivityRankingEngine

data class RankingResult(
    val forecast: WeatherForecast,
    val rankings: List<ActivityRecommendation>
)

class GetActivityRankingsUseCase(
    private val weatherRepository: WeatherRepository,
    private val cityRepository: CityRepository,
    private val rankingEngine: ActivityRankingEngine = ActivityRankingEngine()
) {
    suspend operator fun invoke(city: City, forceRefresh: Boolean = false): Result<RankingResult> {
        cityRepository.saveRecentCity(city)

        return weatherRepository.getWeatherForecast(city, forceRefresh).map { forecast ->
            val ranked = rankingEngine.rankActivities(forecast.dailyForecasts)
            RankingResult(
                forecast = forecast,
                rankings = ranked
            )
        }
    }
}
