package com.gulshan.collinsonassignment.data.source.remote

import com.gulshan.collinsonassignment.data.remote.dto.WeatherResponseDto

interface WeatherRemoteDataSource {
    suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponseDto
}
