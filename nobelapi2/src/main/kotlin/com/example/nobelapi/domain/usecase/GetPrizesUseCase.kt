package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.Prize
import com.example.nobelapi.domain.repository.PrizeRepository

class GetPrizesUseCase(private val prizeRepository: PrizeRepository) {
    suspend operator fun invoke(): List<Prize> {
        return prizeRepository.getAllPrizes()
    }
}

