package com.example.shopppchop.data.model

data class Order(
    val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val discount: Double,
    val totalAmount: Double,
    val address: Address,
    val status: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val paymentId: String? = null,
    val paymentMethod: String = "COD"
)
