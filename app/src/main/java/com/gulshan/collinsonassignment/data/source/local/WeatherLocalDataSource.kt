package com.gulshan.collinsonassignment.data.source.local

import com.gulshan.collinsonassignment.data.local.entity.WeatherCacheEntity

interface WeatherLocalDataSource {
    suspend fun getWeatherCache(cityId: Long): WeatherCacheEntity?
    suspend fun saveWeatherCache(cache: WeatherCacheEntity)
}
