package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface WishlistRepository {
    val wishlistIds: StateFlow<Set<String>>
    fun isInWishlist(productId: String): Flow<Boolean>
    fun toggleWishlist(productId: String)
    fun getWishlistedProducts(allProducts: List<Product>): Flow<List<Product>>
}

class WishlistRepositoryImpl : WishlistRepository {
    private val _wishlistIds = MutableStateFlow<Set<String>>(setOf("prod_1", "prod_2", "prod_4"))
    override val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

    override fun isInWishlist(productId: String): Flow<Boolean> {
        return _wishlistIds.map { it.contains(productId) }
    }

    override fun toggleWishlist(productId: String) {
        val current = _wishlistIds.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _wishlistIds.value = current
    }

    override fun getWishlistedProducts(allProducts: List<Product>): Flow<List<Product>> {
        return _wishlistIds.map { ids -> allProducts.filter { it.id in ids } }
    }
}
