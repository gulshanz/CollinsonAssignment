package com.gulshan.collinsonassignment.data.repository

import com.google.gson.Gson
import com.gulshan.collinsonassignment.data.local.entity.WeatherCacheEntity
import com.gulshan.collinsonassignment.data.source.local.WeatherLocalDataSource
import com.gulshan.collinsonassignment.data.source.remote.WeatherRemoteDataSource
import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.model.DailyWeather
import com.gulshan.collinsonassignment.domain.model.WeatherForecast
import com.gulshan.collinsonassignment.domain.repository.WeatherRepository

class WeatherRepositoryImpl(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val localDataSource: WeatherLocalDataSource,
    private val gson: Gson = Gson(),
) : WeatherRepository {

    override suspend fun getWeatherForecast(city: City, forceRefresh: Boolean): Result<WeatherForecast> {
        val cacheTtlMillis = 3 * 60 * 60 * 1000L // 3 Hours TTL

        val cachedEntity = localDataSource.getWeatherCache(city.id)

        if (cachedEntity != null && !forceRefresh) {
            val isCacheValid = (System.currentTimeMillis() - cachedEntity.cachedAt) < cacheTtlMillis
            if (isCacheValid) {
                val cachedForecast = parseJsonPayload(cachedEntity.jsonPayload)
                if (cachedForecast != null) {
                    return Result.success(cachedForecast.copy(isCached = true, isOfflineFallback = false))
                }
            }
        }

        return try {
            val response = remoteDataSource.getForecast(
                latitude = city.latitude,
                longitude = city.longitude
            )

            val dailyDto = response.daily ?: throw IllegalStateException("Forecast daily data empty")
            val times = dailyDto.time ?: emptyList()
            val codes = dailyDto.weatherCode ?: emptyList()
            val maxTemps = dailyDto.temperature2mMax ?: emptyList()
            val minTemps = dailyDto.temperature2mMin ?: emptyList()
            val precips = dailyDto.precipitationSum ?: emptyList()
            val snows = dailyDto.snowfallSum ?: emptyList()
            val winds = dailyDto.windSpeed10mMax ?: emptyList()

            val dailyWeatherList = times.indices.map { i ->
                DailyWeather(
                    date = times.getOrNull(i) ?: "",
                    weatherCode = codes.getOrNull(i) ?: 0,
                    maxTemp = maxTemps.getOrNull(i) ?: 0.0,
                    minTemp = minTemps.getOrNull(i) ?: 0.0,
                    precipitation = precips.getOrNull(i) ?: 0.0,
                    snowfall = snows.getOrNull(i) ?: 0.0,
                    windSpeed = winds.getOrNull(i) ?: 0.0
                )
            }

            val freshForecast = WeatherForecast(
                city = city,
                dailyForecasts = dailyWeatherList,
                isCached = false,
                isOfflineFallback = false,
                cachedAtTimestamp = System.currentTimeMillis()
            )

            val jsonPayload = gson.toJson(freshForecast)
            localDataSource.saveWeatherCache(
                WeatherCacheEntity(
                    cityId = city.id,
                    jsonPayload = jsonPayload,
                    cachedAt = System.currentTimeMillis()
                )
            )

            Result.success(freshForecast)
        } catch (e: Exception) {
            if (cachedEntity != null) {
                val fallbackForecast = parseJsonPayload(cachedEntity.jsonPayload)
                if (fallbackForecast != null) {
                    return Result.success(fallbackForecast.copy(isCached = true, isOfflineFallback = true))
                }
            }
            Result.failure(e)
        }
    }

    private fun parseJsonPayload(json: String): WeatherForecast? {
        return try {
            gson.fromJson(json, WeatherForecast::class.java)
        } catch (_: Exception) {
            null
        }
    }
}
