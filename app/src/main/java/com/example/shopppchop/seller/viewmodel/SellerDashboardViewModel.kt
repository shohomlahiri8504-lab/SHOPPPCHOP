package com.example.shopppchop.seller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.data.model.Order
import com.example.shopppchop.seller.data.SellerProduct
import com.example.shopppchop.seller.data.SellerRepository
import com.example.shopppchop.seller.data.SellerRepositoryProvider
import com.example.shopppchop.seller.data.StoreMetrics
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SellerDashboardViewModel(
    private val sellerRepository: SellerRepository = SellerRepositoryProvider.sellerRepository
) : ViewModel() {

    val storeMetrics: StateFlow<StoreMetrics> = sellerRepository.getStoreMetrics()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StoreMetrics(
                totalRevenue = 154000.0,
                productsListed = 5,
                activeProducts = 4,
                ordersPending = 4,
                averageRating = 4.8f,
                totalSales = 142
            )
        )

    val sellerProducts: StateFlow<List<SellerProduct>> = sellerRepository.getSellerProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val sellerOrders: StateFlow<List<Order>> = sellerRepository.sellerOrders

    fun updateStock(productId: String, delta: Int) {
        viewModelScope.launch {
            sellerRepository.updateStockQuantity(productId, delta)
        }
    }

    fun toggleProductStatus(productId: String) {
        viewModelScope.launch {
            sellerRepository.toggleProductStatus(productId)
        }
    }

    fun removeProduct(productId: String) {
        viewModelScope.launch {
            sellerRepository.removeSellerProduct(productId)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            sellerRepository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun markOrderAsRead(orderId: String) {
        sellerRepository.markOrderAsRead(orderId)
    }
}
