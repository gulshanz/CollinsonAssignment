package com.gulshan.collinsonassignment.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gulshan.collinsonassignment.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Upsert
    fun upsertCity(city: CityEntity)

    @Query("SELECT * FROM cities ORDER BY lastSearchedAt DESC LIMIT 10")
    fun getRecentCities(): Flow<List<CityEntity>>
}
