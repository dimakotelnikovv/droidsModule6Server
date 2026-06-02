package com.example.nobelapi.domain.usecase

import com.example.nobelapi.domain.model.User
import com.example.nobelapi.domain.repository.UserRepository
import com.example.nobelapi.utils.PasswordHasher

class LoginUseCase(
    private val userRepository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend operator fun invoke(username: String, password: String): User? {
        val user = userRepository.findByUsername(username) ?: return null
        return if (passwordHasher.verify(password, user.passwordHash)) user else null
    }
}