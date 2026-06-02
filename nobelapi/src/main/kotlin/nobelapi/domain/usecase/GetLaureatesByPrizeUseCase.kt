package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.Laureate
import com.example.nobelapi.domain.repository.NobelPrizeRepository

class GetLaureatesByPrizeUseCase(private val repository: NobelPrizeRepository) {
    operator fun invoke(year: String, category: String): List<Laureate>? {
        val prize = repository.findPrize(year, category)
        return prize?.let { repository.getLaureates(it) }
    }
}