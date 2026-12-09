package com.gulshan.collinsonassignment.domain.scorer

import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.ActivityType
import com.gulshan.collinsonassignment.domain.model.DailyActivityScore
import com.gulshan.collinsonassignment.domain.model.DailyWeather
import com.gulshan.collinsonassignment.domain.model.SuitabilityLevel
import kotlin.math.roundToInt

interface ActivityScorer {
    val activityType: ActivityType
    fun calculateRecommendation(forecasts: List<DailyWeather>): ActivityRecommendation
}

class SkiingScorer : ActivityScorer {
    override val activityType: ActivityType = ActivityType.SKIING

    override fun calculateRecommendation(forecasts: List<DailyWeather>): ActivityRecommendation {
        if (forecasts.isEmpty()) return createEmptyRecommendation()

        val dailyScores = forecasts.map { forecast ->
            val tempScore = when {
                forecast.maxTemp <= 0.0 -> 100
                forecast.maxTemp <= 4.0 -> 80
                forecast.maxTemp <= 8.0 -> 40
                else -> 10
            }

            val snowScore = when {
                forecast.snowfall >= 5.0 -> 100
                forecast.snowfall >= 1.0 -> 80
                forecast.snowfall > 0.0 -> 50
                else -> 15
            }

            val weatherCodeScore = when (forecast.weatherCode) {
                71, 73, 75, 77, 85, 86 -> 100
                2, 3, 45, 48 -> 60
                61, 63, 65, 66, 67, 80, 81, 82 -> 0
                else -> 30
            }

            val windScore = when {
                forecast.windSpeed <= 30.0 -> 100
                forecast.windSpeed <= 50.0 -> 50
                else -> 0
            }

            var weighted = (tempScore * 0.35 + snowScore * 0.35 + weatherCodeScore * 0.15 + windScore * 0.15).roundToInt()

            if (forecast.weatherCode in listOf(61, 63, 65, 66, 67, 80, 81, 82) || forecast.maxTemp > 12.0) {
                weighted = weighted.coerceAtMost(25)
            }

            val reason = buildReason(forecast, weighted)
            DailyActivityScore(
                date = forecast.date,
                score = weighted,
                suitability = SuitabilityLevel.fromScore(weighted),
                reason = reason
            )
        }

        val overallScore = dailyScores.map { it.score }.average().roundToInt()
        val summaryReason = createSummaryReason(forecasts)

        return ActivityRecommendation(
            activityType = activityType,
            overallScore = overallScore,
            summaryReason = summaryReason,
            dailyScores = dailyScores,
            dailyForecasts = forecasts
        )
    }

    private fun buildReason(forecast: DailyWeather, score: Int): String {
        return when {
            score >= 80 -> "Excellent: ${forecast.maxTemp}°C max, ${forecast.snowfall}cm snow"
            score >= 60 -> "Good: Cold enough (${forecast.maxTemp}°C) with light snow"
            score >= 40 -> "Fair: ${forecast.maxTemp}°C max, marginal snow conditions"
            else -> "Poor: Warm (${forecast.maxTemp}°C) or lack of snow"
        }
    }

    private fun createSummaryReason(forecasts: List<DailyWeather>): String {
        val totalSnow = forecasts.sumOf { it.snowfall }
        val avgTemp = forecasts.map { it.maxTemp }.average()

        return if (totalSnow > 2.0 && avgTemp <= 3.0) {
            "Strong skiing conditions with ${totalSnow.roundToInt()}cm total snowfall and cold temps (avg ${avgTemp.roundToInt()}°C)."
        } else if (avgTemp <= 5.0) {
            "Sub-freezing to cold temperatures (avg ${avgTemp.roundToInt()}°C), but snow cover may vary."
        } else {
            "Unfavorable skiing weather due to warm temperatures (avg ${avgTemp.roundToInt()}°C)."
        }
    }

    private fun createEmptyRecommendation() = ActivityRecommendation(
        activityType = activityType,
        overallScore = 0,
        summaryReason = "No forecast data available.",
        dailyScores = emptyList(),
        dailyForecasts = emptyList()
    )
}

class SurfingScorer : ActivityScorer {
    override val activityType: ActivityType = ActivityType.SURFING

    override fun calculateRecommendation(forecasts: List<DailyWeather>): ActivityRecommendation {
        if (forecasts.isEmpty()) return createEmptyRecommendation()

        val dailyScores = forecasts.map { forecast ->
            val tempScore = when {
                forecast.maxTemp in 20.0..30.0 -> 100
                forecast.maxTemp in 15.0..20.0 -> 75
                forecast.maxTemp in 10.0..15.0 -> 40
                else -> 10
            }

            val windScore = when {
                forecast.windSpeed in 12.0..35.0 -> 100
                forecast.windSpeed in 8.0..12.0 -> 70
                forecast.windSpeed < 8.0 -> 40
                forecast.windSpeed <= 55.0 -> 35
                else -> 10
            }

            val weatherScore = when (forecast.weatherCode) {
                0, 1 -> 100
                2 -> 90
                3 -> 75
                80, 81 -> 50
                else -> 20
            }

            var weighted = (tempScore * 0.40 + windScore * 0.40 + weatherScore * 0.20).roundToInt()

            if (forecast.snowfall > 0.0 || forecast.maxTemp < 8.0) {
                weighted = weighted.coerceAtMost(15)
            }

            val reason = buildReason(forecast, weighted)
            DailyActivityScore(
                date = forecast.date,
                score = weighted,
                suitability = SuitabilityLevel.fromScore(weighted),
                reason = reason
            )
        }

        val overallScore = dailyScores.map { it.score }.average().roundToInt()
        val summaryReason = createSummaryReason(forecasts)

        return ActivityRecommendation(
            activityType = activityType,
            overallScore = overallScore,
            summaryReason = summaryReason,
            dailyScores = dailyScores,
            dailyForecasts = forecasts
        )
    }

    private fun buildReason(forecast: DailyWeather, score: Int): String {
        return when {
            score >= 80 -> "Optimal: ${forecast.maxTemp}°C with ${forecast.windSpeed} km/h wind"
            score >= 60 -> "Good: Pleasant ${forecast.maxTemp}°C and moderate swell potential"
            score >= 40 -> "Fair: Mild weather (${forecast.maxTemp}°C) with ${forecast.windSpeed} km/h wind"
            else -> "Poor: Too cold (${forecast.maxTemp}°C) or stormy weather"
        }
    }

    private fun createSummaryReason(forecasts: List<DailyWeather>): String {
        val avgTemp = forecasts.map { it.maxTemp }.average()
        val avgWind = forecasts.map { it.windSpeed }.average()

        return if (avgTemp >= 18.0 && avgWind >= 12.0) {
            "Great surfing conditions with warm temperatures (avg ${avgTemp.roundToInt()}°C) and active ocean winds."
        } else if (avgTemp >= 14.0) {
            "Moderate conditions (avg ${avgTemp.roundToInt()}°C, ${avgWind.roundToInt()} km/h wind)."
        } else {
            "Cold or calm conditions reducing surfing appeal (avg ${avgTemp.roundToInt()}°C)."
        }
    }

    private fun createEmptyRecommendation() = ActivityRecommendation(
        activityType = activityType,
        overallScore = 0,
        summaryReason = "No forecast data available.",
        dailyScores = emptyList(),
        dailyForecasts = emptyList()
    )
}

class OutdoorSightseeingScorer : ActivityScorer {
    override val activityType: ActivityType = ActivityType.OUTDOOR_SIGHTSEEING

    override fun calculateRecommendation(forecasts: List<DailyWeather>): ActivityRecommendation {
        if (forecasts.isEmpty()) return createEmptyRecommendation()

        val dailyScores = forecasts.map { forecast ->
            val weatherCodeScore = when (forecast.weatherCode) {
                0, 1 -> 100
                2 -> 90
                3 -> 65
                45, 48 -> 40
                51, 53, 55 -> 30
                else -> 10
            }

            val tempScore = when {
                forecast.maxTemp in 18.0..26.0 -> 100
                forecast.maxTemp in 14.0..18.0 || forecast.maxTemp in 26.0..30.0 -> 75
                forecast.maxTemp in 8.0..14.0 || forecast.maxTemp in 30.0..35.0 -> 50
                else -> 20
            }

            val precipScore = when {
                forecast.precipitation == 0.0 -> 100
                forecast.precipitation <= 2.0 -> 60
                forecast.precipitation <= 5.0 -> 30
                else -> 0
            }

            val windScore = when {
                forecast.windSpeed <= 20.0 -> 100
                forecast.windSpeed <= 35.0 -> 70
                else -> 30
            }

            val weighted = (weatherCodeScore * 0.35 + tempScore * 0.35 + precipScore * 0.20 + windScore * 0.10).roundToInt()

            val reason = buildReason(forecast, weighted)
            DailyActivityScore(
                date = forecast.date,
                score = weighted,
                suitability = SuitabilityLevel.fromScore(weighted),
                reason = reason
            )
        }

        val overallScore = dailyScores.map { it.score }.average().roundToInt()
        val summaryReason = createSummaryReason(forecasts)

        return ActivityRecommendation(
            activityType = activityType,
            overallScore = overallScore,
            summaryReason = summaryReason,
            dailyScores = dailyScores,
            dailyForecasts = forecasts
        )
    }

    private fun buildReason(forecast: DailyWeather, score: Int): String {
        return when {
            score >= 80 -> "Ideal: ${forecast.weatherCondition}, ${forecast.maxTemp}°C & dry"
            score >= 60 -> "Good: ${forecast.weatherCondition}, ${forecast.maxTemp}°C"
            score >= 40 -> "Fair: ${forecast.weatherCondition} with light precipitation (${forecast.precipitation}mm)"
            else -> "Poor: ${forecast.weatherCondition} (${forecast.precipitation}mm rain/snow)"
        }
    }

    private fun createSummaryReason(forecasts: List<DailyWeather>): String {
        val sunnyDays = forecasts.count { it.weatherCode in listOf(0, 1, 2) }
        val rainyDays = forecasts.count { it.precipitation > 2.0 }
        val avgTemp = forecasts.map { it.maxTemp }.average().roundToInt()

        return if (sunnyDays >= 4 && rainyDays <= 1) {
            "Excellent outdoor sightseeing week with $sunnyDays clear/partly sunny days and pleasant temps (avg $avgTemp°C)."
        } else if (rainyDays >= 3) {
            "Frequent rainfall expected ($rainyDays days of rain), limiting outdoor activities."
        } else {
            "Mixed outdoor weather with an average max temperature of $avgTemp°C."
        }
    }

    private fun createEmptyRecommendation() = ActivityRecommendation(
        activityType = activityType,
        overallScore = 0,
        summaryReason = "No forecast data available.",
        dailyScores = emptyList(),
        dailyForecasts = emptyList()
    )
}

class IndoorSightseeingScorer : ActivityScorer {
    override val activityType: ActivityType = ActivityType.INDOOR_SIGHTSEEING

    override fun calculateRecommendation(forecasts: List<DailyWeather>): ActivityRecommendation {
        if (forecasts.isEmpty()) return createEmptyRecommendation()

        val dailyScores = forecasts.map { forecast ->
            var score = 75

            if (forecast.precipitation > 2.0) score += 15
            if (forecast.snowfall > 0.0) score += 15
            if (forecast.weatherCode in listOf(61, 63, 65, 80, 81, 82, 95, 96, 99)) score += 10
            if (forecast.maxTemp < 5.0 || forecast.maxTemp > 32.0) score += 10
            if (forecast.windSpeed > 35.0) score += 5

            if (forecast.weatherCode in listOf(0, 1) && forecast.precipitation == 0.0 && forecast.maxTemp in 18.0..25.0) {
                score -= 15
            }

            val finalScore = score.coerceIn(0, 100)
            val reason = buildReason(forecast, finalScore)

            DailyActivityScore(
                date = forecast.date,
                score = finalScore,
                suitability = SuitabilityLevel.fromScore(finalScore),
                reason = reason
            )
        }

        val overallScore = dailyScores.map { it.score }.average().roundToInt()
        val summaryReason = createSummaryReason(forecasts)

        return ActivityRecommendation(
            activityType = activityType,
            overallScore = overallScore,
            summaryReason = summaryReason,
            dailyScores = dailyScores,
            dailyForecasts = forecasts
        )
    }

    private fun buildReason(forecast: DailyWeather, score: Int): String {
        return when {
            score >= 85 -> "Highly Recommended: Great indoor escape from ${forecast.weatherCondition}"
            score >= 70 -> "Good: Comfortable indoor option for the day"
            else -> "Fair: Available, though outdoor weather is also pleasant"
        }
    }

    private fun createSummaryReason(forecasts: List<DailyWeather>): String {
        val poorOutdoorDays = forecasts.count { it.precipitation > 2.0 || it.weatherCode in listOf(61, 63, 65, 71, 73, 75, 95) }

        return if (poorOutdoorDays >= 3) {
            "Top choice for this week due to $poorOutdoorDays days of rain/snow making indoor venues ideal."
        } else {
            "Consistently great indoor backup for visiting museums, galleries, and cultural landmarks."
        }
    }

    private fun createEmptyRecommendation() = ActivityRecommendation(
        activityType = activityType,
        overallScore = 0,
        summaryReason = "No forecast data available.",
        dailyScores = emptyList(),
        dailyForecasts = emptyList()
    )
}
