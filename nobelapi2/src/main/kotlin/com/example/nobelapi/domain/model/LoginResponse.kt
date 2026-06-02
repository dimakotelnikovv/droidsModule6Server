package com.example.nobelapi.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String
)

