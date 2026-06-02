package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.NobelPrize
import com.example.nobelapi.domain.repository.NobelPrizeRepository

class GetPrizeDetailsUseCase(private val repository: NobelPrizeRepository) {
    operator fun invoke(year: String, category: String): NobelPrize? =
        repository.findPrize(year, category)
}