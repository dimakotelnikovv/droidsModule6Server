package com.example.nobelapi.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Prize(
    val id: Int,
    val awardYear: String,
    val category: String,
    val fullName: String,
    val motivation: String,
    val detailLink: String
)

