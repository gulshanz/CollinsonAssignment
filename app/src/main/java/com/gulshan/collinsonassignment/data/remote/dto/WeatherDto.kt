package com.gulshan.collinsonassignment.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    @SerializedName("elevation")
    val elevation: Double? = null,
    @SerializedName("daily")
    val daily: DailyWeatherDto? = null
)

data class DailyWeatherDto(
    @SerializedName("time")
    val time: List<String>? = null,
    @SerializedName("weather_code")
    val weatherCode: List<Int>? = null,
    @SerializedName("temperature_2m_max")
    val temperature2mMax: List<Double>? = null,
    @SerializedName("temperature_2m_min")
    val temperature2mMin: List<Double>? = null,
    @SerializedName("precipitation_sum")
    val precipitationSum: List<Double>? = null,
    @SerializedName("snowfall_sum")
    val snowfallSum: List<Double>? = null,
    @SerializedName("wind_speed_10m_max")
    val windSpeed10mMax: List<Double>? = null
)
