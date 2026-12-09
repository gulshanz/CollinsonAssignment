package com.gulshan.collinsonassignment.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey
    val cityId: Long,
    val jsonPayload: String,
    val cachedAt: Long = System.currentTimeMillis()
)
