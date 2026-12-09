package com.gulshan.collinsonassignment.domain.model

enum class SuitabilityLevel(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor"),
    UNSUITABLE("Not Suitable");

    companion object {
        fun fromScore(score: Int): SuitabilityLevel = when {
            score >= 80 -> EXCELLENT
            score >= 60 -> GOOD
            score >= 40 -> FAIR
            score > 0 -> POOR
            else -> UNSUITABLE
        }
    }
}
