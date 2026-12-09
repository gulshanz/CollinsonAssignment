package com.gulshan.collinsonassignment.domain.scorer

import com.gulshan.collinsonassignment.domain.model.ActivityType
import com.gulshan.collinsonassignment.domain.model.DailyWeather
import com.gulshan.collinsonassignment.domain.model.SuitabilityLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityScorerTest {

    private val rankingEngine = ActivityRankingEngine()

    @Test
    fun `skiing scorer gives excellent suitability for sub-zero temperatures and fresh snowfall`() {
        val snowyForecasts = listOf(
            DailyWeather("2025-02-23", weatherCode = 73, maxTemp = -2.0, minTemp = -8.0, precipitation = 0.0, snowfall = 8.0, windSpeed = 15.0),
            DailyWeather("2025-02-24", weatherCode = 75, maxTemp = -1.0, minTemp = -6.0, precipitation = 0.0, snowfall = 10.0, windSpeed = 20.0),
            DailyWeather("2025-02-25", weatherCode = 71, maxTemp = 0.0, minTemp = -5.0, precipitation = 0.0, snowfall = 4.0, windSpeed = 10.0)
        )

        val skiingScorer = SkiingScorer()
        val recommendation = skiingScorer.calculateRecommendation(snowyForecasts)

        assertEquals(ActivityType.SKIING, recommendation.activityType)
        assertTrue("Expected score >= 80, but was ${recommendation.overallScore}", recommendation.overallScore >= 80)
        assertEquals(SuitabilityLevel.EXCELLENT, recommendation.suitability)
    }

    @Test
    fun `surfing scorer gives high suitability for warm temperatures and moderate wave winds`() {
        val surfingForecasts = listOf(
            DailyWeather("2025-02-23", weatherCode = 0, maxTemp = 25.0, minTemp = 18.0, precipitation = 0.0, snowfall = 0.0, windSpeed = 22.0),
            DailyWeather("2025-02-24", weatherCode = 1, maxTemp = 26.0, minTemp = 19.0, precipitation = 0.0, snowfall = 0.0, windSpeed = 25.0),
            DailyWeather("2025-02-25", weatherCode = 2, maxTemp = 24.0, minTemp = 17.0, precipitation = 0.0, snowfall = 0.0, windSpeed = 20.0)
        )

        val surfingScorer = SurfingScorer()
        val recommendation = surfingScorer.calculateRecommendation(surfingForecasts)

        assertEquals(ActivityType.SURFING, recommendation.activityType)
        assertTrue("Expected score >= 75, but was ${recommendation.overallScore}", recommendation.overallScore >= 75)
    }

    @Test
    fun `outdoor sightseeing score drops significantly during rainy weather`() {
        val rainyForecasts = listOf(
            DailyWeather("2025-02-23", weatherCode = 63, maxTemp = 14.0, minTemp = 9.0, precipitation = 12.0, snowfall = 0.0, windSpeed = 30.0),
            DailyWeather("2025-02-24", weatherCode = 65, maxTemp = 12.0, minTemp = 8.0, precipitation = 15.0, snowfall = 0.0, windSpeed = 35.0),
            DailyWeather("2025-02-25", weatherCode = 80, maxTemp = 13.0, minTemp = 9.0, precipitation = 8.0, snowfall = 0.0, windSpeed = 25.0)
        )

        val outdoorScorer = OutdoorSightseeingScorer()
        val recommendation = outdoorScorer.calculateRecommendation(rainyForecasts)

        assertEquals(ActivityType.OUTDOOR_SIGHTSEEING, recommendation.activityType)
        assertTrue("Expected low score < 40 for heavy rain, but was ${recommendation.overallScore}", recommendation.overallScore < 40)
    }

    @Test
    fun `indoor sightseeing score increases during poor outdoor weather`() {
        val stormyForecasts = listOf(
            DailyWeather("2025-02-23", weatherCode = 95, maxTemp = 10.0, minTemp = 5.0, precipitation = 18.0, snowfall = 0.0, windSpeed = 45.0),
            DailyWeather("2025-02-24", weatherCode = 63, maxTemp = 9.0, minTemp = 4.0, precipitation = 14.0, snowfall = 0.0, windSpeed = 40.0)
        )

        val indoorScorer = IndoorSightseeingScorer()
        val recommendation = indoorScorer.calculateRecommendation(stormyForecasts)

        assertEquals(ActivityType.INDOOR_SIGHTSEEING, recommendation.activityType)
        assertTrue("Expected indoor score >= 85 during storms, but was ${recommendation.overallScore}", recommendation.overallScore >= 85)
    }

    @Test
    fun `ranking engine correctly ranks skiing first for snowy mountain weather`() {
        val mountainForecasts = listOf(
            DailyWeather("2025-02-23", weatherCode = 75, maxTemp = -3.0, minTemp = -10.0, precipitation = 0.0, snowfall = 12.0, windSpeed = 15.0),
            DailyWeather("2025-02-24", weatherCode = 73, maxTemp = -2.0, minTemp = -9.0, precipitation = 0.0, snowfall = 8.0, windSpeed = 18.0)
        )

        val rankedList = rankingEngine.rankActivities(mountainForecasts)

        assertEquals(4, rankedList.size)
        assertEquals(ActivityType.SKIING, rankedList[0].activityType)
        assertEquals(1, rankedList[0].rank)
    }
}
