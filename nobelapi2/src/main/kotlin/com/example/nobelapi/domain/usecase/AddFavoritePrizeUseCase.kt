package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.repository.PrizeRepository
import com.example.nobelapi.domain.repository.UserRepository

class AddFavoritePrizeUseCase(
    private val prizeRepository: PrizeRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: Int, prizeId: Int): Boolean {
        val prize = prizeRepository.getPrizeById(prizeId) ?: return false
        userRepository.addFavoritePrize(userId, prizeId)
        return true
    }
}

