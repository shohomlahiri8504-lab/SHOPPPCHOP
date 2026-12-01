package com.example.shopppchop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.data.repository.ProductRepository
import com.example.shopppchop.data.repository.RepositoryProvider
import com.example.shopppchop.data.repository.WishlistRepository
import com.example.shopppchop.ui.components.SortOption
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProductViewModel(
    private val productRepository: ProductRepository = RepositoryProvider.productRepository,
    private val wishlistRepository: WishlistRepository = RepositoryProvider.wishlistRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    val wishlistIds: StateFlow<Set<String>> = wishlistRepository.wishlistIds

    val wishlistedProducts: StateFlow<List<Product>> = combine(
        productRepository.getProducts(),
        wishlistIds
    ) { products, ids ->
        products.filter { it.id in ids }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val flashSaleProducts: StateFlow<List<Product>> = productRepository.getProducts().map { products ->
        products.filter { it.isLimitedTimeDeal || it.isFlashSale || it.discountPercentage >= 50 }.take(6)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val categories: StateFlow<List<String>> = productRepository.getCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = listOf("All", "Electronics", "Fashion", "Home", "Kitchen", "Beauty")
        )

    val filteredProducts: StateFlow<List<Product>> = combine(
        productRepository.getProducts(),
        _searchQuery,
        _selectedCategory,
        _sortOption
    ) { products, query, category, sort ->
        val filtered = products.filter { product ->
            val matchesCategory = category.equals("All", ignoreCase = true) ||
                    product.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        when (sort) {
            SortOption.DEFAULT -> filtered
            SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.discountedPrice }
            SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.discountedPrice }
            SortOption.RATING_HIGH -> filtered.sortedByDescending { it.rating }
            SortOption.DISCOUNT_HIGH -> filtered.sortedByDescending { it.discountPercentage }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    // Hero / Promotional Banner Image URLs
    private val _bannerUrls = MutableStateFlow(
        listOf(
            "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=1200&q=80",
            "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=1200&q=80",
            "https://images.unsplash.com/photo-1607083206869-4c7672e72a8a?w=1200&q=80"
        )
    )
    val bannerUrls: StateFlow<List<String>> = _bannerUrls.asStateFlow()

    // Delivery Pincode Checker Logic
    private val _pincodeQuery = MutableStateFlow("")
    val pincodeQuery: StateFlow<String> = _pincodeQuery.asStateFlow()

    private val _pincodeDeliveryMessage = MutableStateFlow<String?>(null)
    val pincodeDeliveryMessage: StateFlow<String?> = _pincodeDeliveryMessage.asStateFlow()

    private val _isPincodeValid = MutableStateFlow<Boolean?>(null)
    val isPincodeValid: StateFlow<Boolean?> = _isPincodeValid.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
    }

    fun toggleWishlist(productId: String) {
        wishlistRepository.toggleWishlist(productId)
    }

    fun isInWishlist(productId: String): StateFlow<Boolean> {
        return wishlistRepository.isInWishlist(productId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = wishlistRepository.wishlistIds.value.contains(productId)
        )
    }

    fun onPincodeQueryChange(pincode: String) {
        _pincodeQuery.value = pincode
        if (pincode.isEmpty()) {
            _pincodeDeliveryMessage.value = null
            _isPincodeValid.value = null
        }
    }

    fun checkPincodeDelivery() {
        val pin = _pincodeQuery.value.trim()
        if (pin.length == 6 && pin.all { it.isDigit() }) {
            _isPincodeValid.value = true
            _pincodeDeliveryMessage.value = when {
                pin.startsWith("11") || pin.startsWith("40") || pin.startsWith("56") || pin.startsWith("70") ->
                    "Express 1-Day Delivery available for $pin!"
                else ->
                    "Standard 2-4 Day Delivery available for $pin."
            }
        } else {
            _isPincodeValid.value = false
            _pincodeDeliveryMessage.value = "Please enter a valid 6-digit Indian PIN code."
        }
    }
}
