package com.gulshan.collinsonassignment.domain.usecase

import com.gulshan.collinsonassignment.domain.model.City
import com.gulshan.collinsonassignment.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class GetRecentCitiesUseCase(
    private val cityRepository: CityRepository
) {
    operator fun invoke(): Flow<List<City>> {
        return cityRepository.getRecentCities()
    }
}
