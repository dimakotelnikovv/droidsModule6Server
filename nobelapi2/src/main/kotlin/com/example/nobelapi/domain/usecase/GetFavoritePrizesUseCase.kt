package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.Prize
import com.example.nobelapi.domain.repository.PrizeRepository
import com.example.nobelapi.domain.repository.UserRepository

class GetFavoritePrizesUseCase(
    private val prizeRepository: PrizeRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: Int): List<Prize> {
        val favoriteIds = userRepository.getFavoritePrizeIds(userId)
        return favoriteIds.mapNotNull { prizeRepository.getPrizeById(it) }
    }
}

