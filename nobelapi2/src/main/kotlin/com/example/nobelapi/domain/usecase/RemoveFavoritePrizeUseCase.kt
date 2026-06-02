package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.repository.PrizeRepository
import com.example.nobelapi.domain.repository.UserRepository

class RemoveFavoritePrizeUseCase(
    private val prizeRepository: PrizeRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: Int, prizeId: Int): Boolean {
        userRepository.removeFavoritePrize(userId, prizeId)
        return true
    }
}

