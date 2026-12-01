package com.example.shopppchop.seller.data

data class SellerUser(
    val id: String = "seller_1",
    val businessName: String = "Apex Retailers Ltd.",
    val email: String = "vendor@shopppchop.com",
    val phone: String = "9876543210",
    val gstin: String = "27AAAAA0000A1Z5",
    val storeRating: Float = 4.8f,
    val totalSales: Int = 142,
    val isVerified: Boolean = true
)
