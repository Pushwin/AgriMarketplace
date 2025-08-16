package com.example.agrimarketplace

import java.io.Serializable

data class Product(
    val id: String,           // Unique identifier
    val name: String,
    val productName: String="",
    val description: String,
    val buyerName: String,
    val shopName: String,
    val address: String,
    val price: Double,
    val quantity: Int,      // Ensure this matches AddProductActivity
    val sellerId: String  // Seller ID for authentication
) : Serializable
