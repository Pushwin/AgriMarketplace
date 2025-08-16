package com.example.agrimarketplace

/**
 * Data class representing a seller's request to a buyer.
 */
data class Request(
    var requestId: String = "", // Firestore document ID
    val sellerId: String = "",
    val buyerId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0,
    val description: String = "",
    var status: String = "Pending"

)
