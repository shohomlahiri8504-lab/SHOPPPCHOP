package com.example.shopppchop.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Product(
    val id: String,
    val title: String,
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val discountPercentage: Int,
    val rating: Float,
    val ratingCount: Int,
    val category: String,
    val imageUrl: String,
    val isAvailable: Boolean = true,
    val stockQuantity: Int = 10,
    val isBestSeller: Boolean = false,
    val isLimitedTimeDeal: Boolean = false,
    val isPrimeDelivery: Boolean = false,
    val isFlashSale: Boolean = false,
    val flashSaleEndTime: Long = 0L,
    val specifications: Map<String, String> = emptyMap(),
    val availableSizes: List<String> = emptyList(),
    val outOfStockSizes: List<String> = emptyList()
)
