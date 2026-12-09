package com.gulshan.collinsonassignment.data.source.remote

import com.gulshan.collinsonassignment.data.remote.dto.GeocodingResponseDto

interface CityRemoteDataSource {
    suspend fun searchCities(query: String): GeocodingResponseDto
}
