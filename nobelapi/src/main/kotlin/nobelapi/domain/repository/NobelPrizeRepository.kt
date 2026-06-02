package com.example.nobelapi.domain.repository

import com.example.nobelapi.domain.model.Laureate
import com.example.nobelapi.domain.model.NobelPrize

interface NobelPrizeRepository {
    fun getAllPrizes(): List<NobelPrize>
    fun findPrize(year: String, category: String): NobelPrize?
    fun getLaureates(prize: NobelPrize): List<Laureate>
}