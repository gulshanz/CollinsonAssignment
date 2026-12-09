package com.gulshan.collinsonassignment.data.source.local

import com.gulshan.collinsonassignment.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

interface CityLocalDataSource {
    suspend fun saveCity(city: CityEntity)
    fun getRecentCities(): Flow<List<CityEntity>>
}
