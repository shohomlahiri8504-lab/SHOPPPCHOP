package com.example.shopppchop.data.model

data class CartItem(
    val product: Product,
    val quantity: Int,
    val selectedSize: String? = null
) {
    val totalPrice: Double
        get() = product.discountedPrice * quantity
}
