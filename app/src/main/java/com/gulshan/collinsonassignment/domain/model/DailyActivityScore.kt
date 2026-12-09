package com.gulshan.collinsonassignment.domain.model

data class DailyActivityScore(
    val date: String,
    val score: Int,
    val suitability: SuitabilityLevel,
    val reason: String
)
