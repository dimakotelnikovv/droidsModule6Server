package com.example.nobelapi.data.repository

import com.example.nobelapi.data.InMemoryDataStore
import com.example.nobelapi.domain.model.Laureate
import com.example.nobelapi.domain.model.NobelPrize
import com.example.nobelapi.domain.repository.NobelPrizeRepository

class NobelPrizeRepositoryImpl(private val dataStore: InMemoryDataStore) : NobelPrizeRepository {
    override fun getAllPrizes(): List<NobelPrize> = dataStore.prizes

    override fun findPrize(year: String, category: String): NobelPrize? {
        return dataStore.prizes.find { it.year == year && it.category.equals(category, ignoreCase = true) }
    }

    override fun getLaureates(prize: NobelPrize): List<Laureate> = prize.laureates
}