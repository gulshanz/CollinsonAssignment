package com.gulshan.collinsonassignment.domain.model

data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val region: String? = null
) {
    val displayLocation: String
        get() = buildString {
            append(name)
            if (!region.isNullOrBlank()) append(", $region")
            if (!country.isNullOrBlank()) append(", $country")
        }
}
