package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.NobelPrize
import com.example.nobelapi.domain.repository.NobelPrizeRepository

class GetAllPrizesUseCase(private val repository: NobelPrizeRepository) {
    operator fun invoke(): List<NobelPrize> = repository.getAllPrizes()
}