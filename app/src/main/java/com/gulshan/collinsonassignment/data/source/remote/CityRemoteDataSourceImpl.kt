package com.gulshan.collinsonassignment.data.source.remote

import com.gulshan.collinsonassignment.data.remote.api.GeocodingApi
import com.gulshan.collinsonassignment.data.remote.dto.GeocodingResponseDto

class CityRemoteDataSourceImpl(
    private val geocodingApi: GeocodingApi
) : CityRemoteDataSource {
    override suspend fun searchCities(query: String): GeocodingResponseDto {
        return geocodingApi.searchCities(name = query)
    }
}
