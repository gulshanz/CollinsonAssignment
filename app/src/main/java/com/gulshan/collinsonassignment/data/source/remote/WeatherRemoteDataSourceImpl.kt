package com.gulshan.collinsonassignment.data.source.remote

import com.gulshan.collinsonassignment.data.remote.api.WeatherApi
import com.gulshan.collinsonassignment.data.remote.dto.WeatherResponseDto

class WeatherRemoteDataSourceImpl(
    private val weatherApi: WeatherApi
) : WeatherRemoteDataSource {
    override suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponseDto {
        return weatherApi.getForecast(latitude = latitude, longitude = longitude)
    }
}
