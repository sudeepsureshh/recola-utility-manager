package com.example.recolautilitymanager.data.models

data class Property(
    val imageUrl: String,
    val address: String,
    val tenantCount: Int,
    val location: String,
    val rent: Int,
    val utilities: List<String>
)
