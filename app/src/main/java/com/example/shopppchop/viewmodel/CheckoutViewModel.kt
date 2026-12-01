package com.example.shopppchop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.Order
import com.example.shopppchop.data.repository.CartRepository
import com.example.shopppchop.data.repository.OrderRepository
import com.example.shopppchop.data.repository.ProductRepository
import com.example.shopppchop.data.repository.RepositoryProvider
import com.example.shopppchop.data.repository.UserRepository
import com.example.shopppchop.seller.data.SellerRepository
import com.example.shopppchop.seller.data.SellerRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OrderPlacementState {
    object Idle : OrderPlacementState
    object Loading : OrderPlacementState
    data class Success(val order: Order) : OrderPlacementState
    data class Error(val message: String) : OrderPlacementState
    data class RequiresPayment(
        val amountInRupees: Double,
        val orderId: String,
        val customerName: String,
        val customerPhone: String
    ) : OrderPlacementState
}

class CheckoutViewModel(
    private val cartRepository: CartRepository = RepositoryProvider.cartRepository,
    private val orderRepository: OrderRepository = RepositoryProvider.orderRepository,
    private val userRepository: UserRepository = RepositoryProvider.userRepository,
    private val productRepository: ProductRepository = RepositoryProvider.productRepository,
    private val sellerRepository: SellerRepository = SellerRepositoryProvider.sellerRepository
) : ViewModel() {

    private val _address = MutableStateFlow(
        Address(
            name = userRepository.currentUser.value.name,
            phone = userRepository.currentUser.value.phone.replace(" ", "").replace("+91", ""),
            pincode = "110001",
            addressLine = "Flat 402, Green Valley Apartments",
            city = "New Delhi",
            state = "Delhi"
        )
    )
    val address: StateFlow<Address> = _address.asStateFlow()

    private val _addressErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val addressErrors: StateFlow<Map<String, String>> = _addressErrors.asStateFlow()

    private val _selectedPaymentMethod = MutableStateFlow("ONLINE")
    val selectedPaymentMethod: StateFlow<String> = _selectedPaymentMethod.asStateFlow()

    private val _orderPlacementState = MutableStateFlow<OrderPlacementState>(OrderPlacementState.Idle)
    val orderPlacementState: StateFlow<OrderPlacementState> = _orderPlacementState.asStateFlow()

    fun updateName(name: String) {
        _address.value = _address.value.copy(name = name)
        clearFieldError("name")
    }

    fun updatePhone(phone: String) {
        _address.value = _address.value.copy(phone = phone)
        clearFieldError("phone")
    }

    fun updatePincode(pincode: String) {
        _address.value = _address.value.copy(pincode = pincode)
        clearFieldError("pincode")
    }

    fun updateAddressLine(addressLine: String) {
        _address.value = _address.value.copy(addressLine = addressLine)
        clearFieldError("addressLine")
    }

    fun updateCity(city: String) {
        _address.value = _address.value.copy(city = city)
        clearFieldError("city")
    }

    fun updateState(state: String) {
        _address.value = _address.value.copy(state = state)
        clearFieldError("state")
    }

    fun selectPaymentMethod(method: String) {
        _selectedPaymentMethod.value = method
    }

    fun validateAddress(): Boolean {
        val current = _address.value
        val errors = mutableMapOf<String, String>()

        if (current.name.isBlank()) {
            errors["name"] = "Full name is required"
        }

        val cleanPhone = current.phone.trim()
        if (cleanPhone.length < 10 || !cleanPhone.all { it.isDigit() }) {
            errors["phone"] = "Enter a valid 10-digit mobile number"
        }

        val pin = current.pincode.trim()
        if (pin.length != 6 || !pin.all { it.isDigit() }) {
            errors["pincode"] = "Enter a valid 6-digit PIN code"
        }

        if (current.addressLine.isBlank()) {
            errors["addressLine"] = "Flat/House No. and Street address required"
        }

        if (current.city.isBlank()) {
            errors["city"] = "City is required"
        }

        if (current.state.isBlank()) {
            errors["state"] = "State is required"
        }

        _addressErrors.value = errors
        return errors.isEmpty()
    }

    fun placeOrder(isPaymentAlreadyDone: Boolean = false) {
        if (!validateAddress()) {
            _orderPlacementState.value = OrderPlacementState.Error("Please fix errors in address form")
            return
        }

        val items = cartRepository.cartItems.value
        if (items.isEmpty()) {
            _orderPlacementState.value = OrderPlacementState.Error("Your cart is empty")
            return
        }

        val subtotal = items.sumOf { it.totalPrice }
        val discount = cartRepository.appliedDiscountAmount.value
        val deliveryFee = if (subtotal >= 500.0) 0.0 else 49.0
        val totalAmount = (subtotal + deliveryFee - discount).coerceAtLeast(0.0)

        if (!isPaymentAlreadyDone && _selectedPaymentMethod.value == "ONLINE") {
            _orderPlacementState.value = OrderPlacementState.RequiresPayment(
                amountInRupees = totalAmount,
                orderId = "ORD-${System.currentTimeMillis()}",
                customerName = _address.value.name,
                customerPhone = _address.value.phone
            )
            return
        }

        _orderPlacementState.value = OrderPlacementState.Loading

        viewModelScope.launch {
            try {
                val order = orderRepository.createOrder(
                    items = items,
                    subtotal = subtotal,
                    deliveryFee = deliveryFee,
                    discount = discount,
                    totalAmount = totalAmount,
                    address = _address.value,
                    paymentMethod = _selectedPaymentMethod.value
                )

                // Reduce stock quantity for each purchased item in ProductRepository & SellerRepository
                for (item in items) {
                    productRepository.updateStockQuantity(item.product.id, -item.quantity)
                    sellerRepository.updateStockQuantity(item.product.id, -item.quantity)
                }

                // Sync new order to SellerRepository
                sellerRepository.addOrder(order)

                cartRepository.clearCart()
                _orderPlacementState.value = OrderPlacementState.Success(order)
            } catch (e: Exception) {
                _orderPlacementState.value = OrderPlacementState.Error(e.message ?: "Failed to place order")
            }
        }
    }

    fun resetOrderState() {
        _orderPlacementState.value = OrderPlacementState.Idle
    }

    private fun clearFieldError(field: String) {
        if (_addressErrors.value.containsKey(field)) {
            _addressErrors.value = _addressErrors.value - field
        }
    }
}
