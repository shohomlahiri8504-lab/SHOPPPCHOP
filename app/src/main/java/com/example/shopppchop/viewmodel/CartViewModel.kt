package com.example.shopppchop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.data.model.CartItem
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.data.repository.CartRepository
import com.example.shopppchop.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    private val cartRepository: CartRepository = RepositoryProvider.cartRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    val appliedPromoCode: StateFlow<String?> = cartRepository.appliedPromoCode

    val discount: StateFlow<Double> = cartRepository.appliedDiscountAmount

    private val _promoCodeInput = MutableStateFlow("")
    val promoCodeInput: StateFlow<String> = _promoCodeInput.asStateFlow()

    private val _promoResult = MutableStateFlow<Result<String>?>(null)
    val promoResult: StateFlow<Result<String>?> = _promoResult.asStateFlow()

    val subtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = cartItems.value.sumOf { it.totalPrice }
    )

    // Delivery fee is ₹49 unless subtotal > ₹500 or cart is empty
    val deliveryFee: StateFlow<Double> = subtotal.combine(cartItems) { sub, items ->
        if (items.isEmpty() || sub >= 500.0) 0.0 else 49.0
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = if (cartItems.value.isEmpty() || cartItems.value.sumOf { it.totalPrice } >= 500.0) 0.0 else 49.0
    )

    val totalAmount: StateFlow<Double> = combine(subtotal, deliveryFee, discount) { sub, fee, disc ->
        (sub + fee - disc).coerceAtLeast(0.0)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = 0.0
    )

    val totalItemCount: StateFlow<Int> = cartItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = cartItems.value.sumOf { it.quantity }
    )

    private val _cartError = MutableSharedFlow<String>()
    val cartError = _cartError.asSharedFlow()

    fun addToCart(product: Product, quantity: Int = 1, selectedSize: String? = null) {
        val currentQty = cartItems.value.find { it.product.id == product.id && it.selectedSize == selectedSize }?.quantity ?: 0
        if (currentQty + quantity > product.stockQuantity) {
            viewModelScope.launch { _cartError.emit("Cannot add more. Only ${product.stockQuantity} items in stock.") }
        }
        cartRepository.addToCart(product, quantity, selectedSize)
    }

    fun removeFromCart(productId: String, selectedSize: String? = null) {
        cartRepository.removeFromCart(productId, selectedSize)
    }

    fun updateQuantity(productId: String, quantity: Int, selectedSize: String? = null) {
        val item = cartItems.value.find { it.product.id == productId && it.selectedSize == selectedSize }
        val maxStock = item?.product?.stockQuantity ?: 0
        if (quantity > maxStock) {
            viewModelScope.launch { _cartError.emit("Cannot increase quantity. Only $maxStock items in stock.") }
        }
        cartRepository.updateQuantity(productId, quantity, selectedSize)
    }

    fun clearCart() {
        cartRepository.clearCart()
        _promoCodeInput.value = ""
        _promoResult.value = null
    }

    fun onPromoCodeChange(code: String) {
        _promoCodeInput.value = code
        _promoResult.value = null
    }

    fun applyPromoCode() {
        val code = _promoCodeInput.value
        val res = cartRepository.applyPromoCode(code)
        _promoResult.value = res
    }

    fun removePromoCode() {
        cartRepository.removePromoCode()
        _promoCodeInput.value = ""
        _promoResult.value = null
    }
}
