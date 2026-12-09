package com.gulshan.collinsonassignment.domain.model

enum class ActivityType(
    val displayName: String,
    val subtitle: String
) {
    SKIING("Skiing", "Cold temperatures & snowy slopes"),
    SURFING("Surfing", "Warm weather & offshore breezes"),
    OUTDOOR_SIGHTSEEING("Outdoor Sightseeing", "Clear skies, mild temps & low rain"),
    INDOOR_SIGHTSEEING("Indoor Sightseeing", "Museums, art & indoor spots")
}
