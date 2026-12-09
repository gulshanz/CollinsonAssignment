package com.gulshan.collinsonassignment.data.repository

import com.gulshan.collinsonassignment.data.local.entity.CityEntity
import com.gulshan.collinsonassignment.data.source.local.CityLocalDataSource
import com.gulshan.collinsonassignment.data.source.remote.CityRemoteDataSource
import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.repository.CityRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CityRepositoryImpl(
    private val remoteDataSource: CityRemoteDataSource,
    private val localDataSource: CityLocalDataSource
) : CityRepository {

    override suspend fun searchCities(query: String): Result<List<City>> {
        if (query.trim().length < 2) return Result.success(emptyList())

        return try {
            val response = remoteDataSource.searchCities(query.trim())
            val cities = response.results?.map { dto ->
                City(
                    id = dto.id,
                    name = dto.name,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                    country = dto.country,
                    region = dto.admin1
                )
            } ?: emptyList()
            Result.success(cities)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    override fun getRecentCities(): Flow<List<City>> {
        return localDataSource.getRecentCities().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveRecentCity(city: City) {
        localDataSource.saveCity(CityEntity.fromDomain(city))
    }
}
