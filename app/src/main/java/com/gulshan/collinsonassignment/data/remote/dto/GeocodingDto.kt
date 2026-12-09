package com.gulshan.collinsonassignment.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GeocodingResponseDto(
    @SerializedName("results")
    val results: List<GeocodingLocationDto>? = null
)

data class GeocodingLocationDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("country")
    val country: String? = null,
    @SerializedName("admin1")
    val admin1: String? = null,
    @SerializedName("country_code")
    val countryCode: String? = null
)
