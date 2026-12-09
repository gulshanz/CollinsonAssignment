package com.gulshan.collinsonassignment.domain.repository

import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.model.WeatherForecast

interface WeatherRepository {
    suspend fun getWeatherForecast(city: City, forceRefresh: Boolean = false): Result<WeatherForecast>
}
