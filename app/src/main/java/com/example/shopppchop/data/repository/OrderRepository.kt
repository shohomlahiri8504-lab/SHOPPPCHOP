package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.CartItem
import com.example.shopppchop.data.model.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface OrderRepository {
    val orders: StateFlow<List<Order>>
    suspend fun createOrder(
        items: List<CartItem>,
        subtotal: Double,
        deliveryFee: Double,
        discount: Double,
        totalAmount: Double,
        address: Address,
        paymentId: String? = null,
        paymentMethod: String = "COD",
        orderId: String? = null
    ): Order
    fun getOrderById(orderId: String): Order?
    fun updateOrderStatus(orderId: String, newStatus: String): Boolean
}

class OrderRepositoryImpl : OrderRepository {

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    override val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    override suspend fun createOrder(
        items: List<CartItem>,
        subtotal: Double,
        deliveryFee: Double,
        discount: Double,
        totalAmount: Double,
        address: Address,
        paymentId: String?,
        paymentMethod: String,
        orderId: String?
    ): Order {
        val newOrder = Order(
            id = orderId ?: "ORD-${UUID.randomUUID().toString().take(8).uppercase()}",
            items = items,
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            discount = discount,
            totalAmount = totalAmount,
            address = address,
            status = "Placed",
            timestamp = System.currentTimeMillis(),
            paymentId = paymentId,
            paymentMethod = paymentMethod
        )

        val updatedList = _orders.value.toMutableList().apply { add(0, newOrder) }
        _orders.value = updatedList
        return newOrder
    }

    override fun getOrderById(orderId: String): Order? {
        return _orders.value.find { it.id == orderId }
    }

    override fun updateOrderStatus(orderId: String, newStatus: String): Boolean {
        val list = _orders.value.toMutableList()
        val index = list.indexOfFirst { it.id == orderId }
        if (index != -1) {
            val old = list[index]
            list[index] = old.copy(status = newStatus)
            _orders.value = list
            return true
        }
        return false
    }
}
