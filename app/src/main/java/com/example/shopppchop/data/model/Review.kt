package com.example.shopppchop.data.model

data class Review(
    val id: String,
    val productId: String,
    val orderId: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val userName: String,
    val timestamp: Long
)
