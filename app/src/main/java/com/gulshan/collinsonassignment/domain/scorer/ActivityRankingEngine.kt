package com.gulshan.collinsonassignment.domain.scorer

import com.gulshan.collinsonassignment.domain.model.ActivityRecommendation
import com.gulshan.collinsonassignment.domain.model.DailyWeather

class ActivityRankingEngine(
    private val scorers: List<ActivityScorer> = listOf(
        SkiingScorer(),
        SurfingScorer(),
        OutdoorSightseeingScorer(),
        IndoorSightseeingScorer()
    )
) {
    fun rankActivities(forecasts: List<DailyWeather>): List<ActivityRecommendation> {
        if (forecasts.isEmpty()) return emptyList()

        val recommendations = scorers.map { scorer ->
            scorer.calculateRecommendation(forecasts)
        }

        val sorted = recommendations.sortedByDescending { it.overallScore }

        return sorted.mapIndexed { index, rec ->
            rec.copy(rank = index + 1)
        }
    }
}
