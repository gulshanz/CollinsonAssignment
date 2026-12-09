package com.gulshan.collinsonassignment.data.source.local

import com.gulshan.collinsonassignment.data.local.dao.WeatherCacheDao
import com.gulshan.collinsonassignment.data.local.entity.WeatherCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherLocalDataSourceImpl(
    private val weatherCacheDao: WeatherCacheDao
) : WeatherLocalDataSource {
    override suspend fun getWeatherCache(cityId: Long): WeatherCacheEntity? {
        return withContext(Dispatchers.IO) {
            weatherCacheDao.getWeatherCache(cityId)
        }
    }

    override suspend fun saveWeatherCache(cache: WeatherCacheEntity) {
        withContext(Dispatchers.IO) {
            weatherCacheDao.upsertWeatherCache(cache)
        }
    }
}
