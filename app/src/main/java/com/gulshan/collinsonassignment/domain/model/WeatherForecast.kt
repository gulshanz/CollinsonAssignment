package com.gulshan.collinsonassignment.domain.model

data class WeatherForecast(
    val city: City,
    val dailyForecasts: List<DailyWeather>,
    val isCached: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val cachedAtTimestamp: Long = System.currentTimeMillis()
)
