package com.gulshan.collinsonassignment.data.source.local

import com.gulshan.collinsonassignment.data.local.dao.CityDao
import com.gulshan.collinsonassignment.data.local.entity.CityEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CityLocalDataSourceImpl(
    private val cityDao: CityDao
) : CityLocalDataSource {
    override suspend fun saveCity(city: CityEntity) {
        withContext(Dispatchers.IO) {
            cityDao.upsertCity(city)
        }
    }

    override fun getRecentCities(): Flow<List<CityEntity>> {
        return cityDao.getRecentCities()
    }
}
