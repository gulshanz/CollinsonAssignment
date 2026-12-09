package com.gulshan.collinsonassignment.domain.repository

import com.gulshan.collinsonassignment.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    fun getRecentCities(): Flow<List<City>>
    suspend fun saveRecentCity(city: City)
}
