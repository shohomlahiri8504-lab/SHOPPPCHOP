package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.CartItem
import com.example.shopppchop.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface CartRepository {
    val cartItems: StateFlow<List<CartItem>>
    val appliedPromoCode: StateFlow<String?>
    val appliedDiscountAmount: StateFlow<Double>

    fun addToCart(product: Product, quantity: Int = 1, selectedSize: String? = null)
    fun removeFromCart(productId: String, selectedSize: String? = null)
    fun updateQuantity(productId: String, quantity: Int, selectedSize: String? = null)
    fun clearCart()
    fun applyPromoCode(code: String): Result<String>
    fun removePromoCode()
}

class CartRepositoryImpl : CartRepository {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    override val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedPromoCode = MutableStateFlow<String?>(null)
    override val appliedPromoCode: StateFlow<String?> = _appliedPromoCode.asStateFlow()

    private val _appliedDiscountAmount = MutableStateFlow<Double>(0.0)
    override val appliedDiscountAmount: StateFlow<Double> = _appliedDiscountAmount.asStateFlow()

    override fun addToCart(product: Product, quantity: Int, selectedSize: String?) {
        if (quantity <= 0) return
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id && it.selectedSize == selectedSize }
        if (index != -1) {
            val existingItem = currentList[index]
            val newQty = (existingItem.quantity + quantity).coerceAtMost(product.stockQuantity)
            currentList[index] = existingItem.copy(quantity = newQty)
        } else {
            val validQty = quantity.coerceAtMost(product.stockQuantity)
            currentList.add(CartItem(product = product, quantity = validQty, selectedSize = selectedSize))
        }
        _cartItems.value = currentList
        recalculatePromoDiscount()
    }

    override fun removeFromCart(productId: String, selectedSize: String?) {
        _cartItems.value = _cartItems.value.filterNot {
            it.product.id == productId && (selectedSize == null || it.selectedSize == selectedSize)
        }
        recalculatePromoDiscount()
    }

    override fun updateQuantity(productId: String, quantity: Int, selectedSize: String?) {
        if (quantity <= 0) {
            removeFromCart(productId, selectedSize)
            return
        }
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst {
            it.product.id == productId && (selectedSize == null || it.selectedSize == selectedSize)
        }
        if (index != -1) {
            val product = currentList[index].product
            val cappedQty = quantity.coerceAtMost(product.stockQuantity)
            currentList[index] = currentList[index].copy(quantity = cappedQty)
            _cartItems.value = currentList
            recalculatePromoDiscount()
        }
    }

    override fun clearCart() {
        _cartItems.value = emptyList()
        _appliedPromoCode.value = null
        _appliedDiscountAmount.value = 0.0
    }

    override fun applyPromoCode(code: String): Result<String> {
        val trimmedCode = code.trim().uppercase()
        val subtotal = _cartItems.value.sumOf { it.totalPrice }

        if (subtotal == 0.0) {
            return Result.failure(IllegalArgumentException("Cart is empty"))
        }

        return when (trimmedCode) {
            "SHOPPP10" -> {
                val discount = subtotal * 0.10
                _appliedPromoCode.value = "SHOPPP10"
                _appliedDiscountAmount.value = discount
                Result.success("Applied 10% discount!")
            }
            "WELCOME50" -> {
                if (subtotal < 100.0) {
                    Result.failure(IllegalArgumentException("Minimum cart value of ₹100 required for WELCOME50"))
                } else {
                    _appliedPromoCode.value = "WELCOME50"
                    _appliedDiscountAmount.value = 50.0
                    Result.success("Applied ₹50 discount!")
                }
            }
            "SAVE200" -> {
                if (subtotal < 1000.0) {
                    Result.failure(IllegalArgumentException("Minimum cart value of ₹1000 required for SAVE200"))
                } else {
                    _appliedPromoCode.value = "SAVE200"
                    _appliedDiscountAmount.value = 200.0
                    Result.success("Applied ₹200 discount!")
                }
            }
            else -> Result.failure(IllegalArgumentException("Invalid promo code"))
        }
    }

    override fun removePromoCode() {
        _appliedPromoCode.value = null
        _appliedDiscountAmount.value = 0.0
    }

    private fun recalculatePromoDiscount() {
        val currentCode = _appliedPromoCode.value ?: return
        val subtotal = _cartItems.value.sumOf { it.totalPrice }
        if (subtotal == 0.0) {
            _appliedPromoCode.value = null
            _appliedDiscountAmount.value = 0.0
            return
        }
        val result = applyPromoCode(currentCode)
        if (result.isFailure) {
            _appliedPromoCode.value = null
            _appliedDiscountAmount.value = 0.0
        }
    }
}
