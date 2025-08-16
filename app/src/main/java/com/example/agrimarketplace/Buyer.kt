package com.example.agrimarketplace

data class Buyer(
    val buyerId: String = "",
    val name: String = "",
    val shopName: String = "",
    val shopLocation: String = "",
    val price: Double = 0.0,
    val ratings: Float = 0f, // Ratings as Float
    val reviews: List<String> = listOf() // List of reviews
)
