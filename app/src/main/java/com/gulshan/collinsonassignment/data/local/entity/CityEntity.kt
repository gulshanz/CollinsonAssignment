package com.gulshan.collinsonassignment.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gulshan.collinsonassignment.domain.model.City

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val region: String? = null,
    val lastSearchedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): City = City(
        id = id,
        name = name,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region
    )

    companion object {
        fun fromDomain(city: City): CityEntity = CityEntity(
            id = city.id,
            name = city.name,
            latitude = city.latitude,
            longitude = city.longitude,
            country = city.country,
            region = city.region
        )
    }
}
