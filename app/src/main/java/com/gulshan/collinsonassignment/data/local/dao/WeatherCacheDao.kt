package com.gulshan.collinsonassignment.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.gulshan.collinsonassignment.data.local.entity.WeatherCacheEntity

@Dao
interface WeatherCacheDao {
    @Upsert
    fun upsertWeatherCache(cache: WeatherCacheEntity)

    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId")
    fun getWeatherCache(cityId: Long): WeatherCacheEntity?
}
