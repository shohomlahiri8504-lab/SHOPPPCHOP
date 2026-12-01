package com.example.shopppchop.data.model

data class Coupon(
    val code: String,
    val title: String,
    val discountDescription: String,
    val minSpend: Double,
    val expiryDate: String,
    val isAvailable: Boolean = true
)
