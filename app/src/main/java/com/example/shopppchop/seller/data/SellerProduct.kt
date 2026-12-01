package com.example.shopppchop.seller.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SellerProduct(
    val id: String,
    val sellerId: String,
    val title: String,
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val category: String,
    val imageUrl: String,
    val stockQuantity: Int,
    val status: String, // "ACTIVE", "OUT_OF_STOCK", "DRAFT"
    val isAvailable: Boolean = status == "ACTIVE" && stockQuantity > 0,
    val availableSizes: List<String> = emptyList(),
    val outOfStockSizes: List<String> = emptyList()
)
