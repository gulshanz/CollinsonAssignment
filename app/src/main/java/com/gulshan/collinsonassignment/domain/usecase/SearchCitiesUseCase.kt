package com.gulshan.collinsonassignment.domain.usecase

import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.repository.CityRepository

class SearchCitiesUseCase(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        return cityRepository.searchCities(query)
    }
}
