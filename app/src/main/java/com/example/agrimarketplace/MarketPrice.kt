package com.example.agrimarketplace

data class MarketPrice(
    val productName: String = "Example Produc",
    val price: Double = 0.0,
    val buyerName: String = "",
    val shopName: String = "",
    val address: String = "",
    val buyerId: String = "",
    val averageRating: Double=0.0,
    val sellerId: String = ""
)
