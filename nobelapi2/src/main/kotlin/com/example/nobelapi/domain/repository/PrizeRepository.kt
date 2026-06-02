package com.example.nobelapi.domain.repository

import com.example.nobelapi.domain.model.Prize

interface PrizeRepository {
    suspend fun getAllPrizes(): List<Prize>
    suspend fun getPrizeById(id: Int): Prize?
    suspend fun savePrizes(prizes: List<Prize>)
    suspend fun isTableEmpty(): Boolean
}

