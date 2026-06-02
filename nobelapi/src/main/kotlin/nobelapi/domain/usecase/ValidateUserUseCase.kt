package com.example.nobelapi.domain.usecase

import com.example.nobelapi.data.InMemoryDataStore

class ValidateUserUseCase(private val dataStore: InMemoryDataStore) {
    operator fun invoke(username: String, password: String): Boolean =
        dataStore.validUsers[username] == password
}