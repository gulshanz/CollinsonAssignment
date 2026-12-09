package com.gulshan.collinsonassignment.domain.model

data class ActivityRecommendation(
    val activityType: ActivityType,
    val overallScore: Int,
    val rank: Int = 0,
    val suitability: SuitabilityLevel = SuitabilityLevel.fromScore(overallScore),
    val summaryReason: String,
    val dailyScores: List<DailyActivityScore>,
    val dailyForecasts: List<DailyWeather>
)
