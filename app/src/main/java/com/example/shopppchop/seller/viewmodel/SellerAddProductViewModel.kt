package com.example.shopppchop.seller.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopppchop.seller.data.SellerProduct
import com.example.shopppchop.seller.data.SellerRepository
import com.example.shopppchop.seller.data.SellerRepositoryProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class ImageSource {
    GALLERY,
    CAMERA,
    URL,
    NONE
}

sealed interface SellerPublishState {
    data object Idle : SellerPublishState
    data object Loading : SellerPublishState
    data object Success : SellerPublishState
    data class Error(val message: String) : SellerPublishState
}

data class SampleImagePreset(val label: String, val category: String, val url: String)

class SellerAddProductViewModel(
    private val sellerRepository: SellerRepository = SellerRepositoryProvider.sellerRepository
) : ViewModel() {

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    private val _category = MutableStateFlow("Fashion")
    val category: StateFlow<String> = _category.asStateFlow()

    private val _originalPrice = MutableStateFlow("")
    val originalPrice: StateFlow<String> = _originalPrice.asStateFlow()

    private val _sellingPrice = MutableStateFlow("")
    val sellingPrice: StateFlow<String> = _sellingPrice.asStateFlow()

    private val _stockQuantity = MutableStateFlow("10")
    val stockQuantity: StateFlow<String> = _stockQuantity.asStateFlow()

    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    private val _imageUrl = MutableStateFlow("")
    val imageUrl: StateFlow<String> = _imageUrl.asStateFlow()

    private val _imageSource = MutableStateFlow(ImageSource.NONE)
    val imageSource: StateFlow<ImageSource> = _imageSource.asStateFlow()

    val supportedFashionSizes = listOf("S", "M", "L", "XL", "XXL", "Free Size")
    val supportedFootwearSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11")

    private val _availableSizes = MutableStateFlow<List<String>>(listOf("S", "M", "L", "XL", "XXL", "Free Size"))
    val availableSizes: StateFlow<List<String>> = _availableSizes.asStateFlow()

    private val _outOfStockSizes = MutableStateFlow<List<String>>(emptyList())
    val outOfStockSizes: StateFlow<List<String>> = _outOfStockSizes.asStateFlow()

    private val _publishState = MutableStateFlow<SellerPublishState>(SellerPublishState.Idle)
    val publishState: StateFlow<SellerPublishState> = _publishState.asStateFlow()

    val categories = listOf("Fashion", "Footwear", "Electronics", "Home", "Kitchen", "Beauty")

    val sampleImagePresets = listOf(
        SampleImagePreset("Headphones", "Electronics", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&q=80"),
        SampleImagePreset("Kurti Set", "Fashion", "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&q=80"),
        SampleImagePreset("Running Shoes", "Footwear", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80"),
        SampleImagePreset("Air Fryer", "Kitchen", "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600&q=80"),
        SampleImagePreset("Office Chair", "Home", "https://images.unsplash.com/photo-1580481072645-022f9a6d8310?w=600&q=80"),
        SampleImagePreset("Face Serum", "Beauty", "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&q=80")
    )

    fun updateTitle(value: String) { _title.value = value }

    fun updateCategory(value: String) {
        val oldCategory = _category.value
        _category.value = value

        if (!oldCategory.equals(value, ignoreCase = true)) {
            if (value.equals("Fashion", ignoreCase = true)) {
                _availableSizes.value = supportedFashionSizes
                _outOfStockSizes.value = emptyList()
            } else if (value.equals("Footwear", ignoreCase = true)) {
                _availableSizes.value = supportedFootwearSizes
                _outOfStockSizes.value = emptyList()
            } else {
                _availableSizes.value = emptyList()
                _outOfStockSizes.value = emptyList()
            }
        }
    }

    fun updateOriginalPrice(value: String) { _originalPrice.value = value }
    fun updateSellingPrice(value: String) { _sellingPrice.value = value }
    fun updateStockQuantity(value: String) { _stockQuantity.value = value }
    fun updateDescription(value: String) { _description.value = value }

    fun updateImageUrl(value: String) {
        _imageUrl.value = value
        _imageSource.value = if (value.isBlank()) ImageSource.NONE else ImageSource.URL
    }

    fun setImageUri(uri: Uri?, source: ImageSource) {
        setImageUriString(uri?.toString(), source)
    }

    fun setImageUriString(uriString: String?, source: ImageSource) {
        if (!uriString.isNullOrBlank()) {
            _imageUrl.value = uriString
            _imageSource.value = source
        } else {
            _imageUrl.value = ""
            _imageSource.value = ImageSource.NONE
        }
    }

    fun removeImage() {
        _imageUrl.value = ""
        _imageSource.value = ImageSource.NONE
    }

    fun toggleAvailableSize(size: String) {
        val current = _availableSizes.value.toMutableList()
        if (current.contains(size)) {
            current.remove(size)
            _outOfStockSizes.value = _outOfStockSizes.value.filter { it != size }
        } else {
            current.add(size)
        }
        _availableSizes.value = current
    }

    fun toggleSizeStockStatus(size: String) {
        if (!_availableSizes.value.contains(size)) return
        val currentOos = _outOfStockSizes.value.toMutableList()
        if (currentOos.contains(size)) {
            currentOos.remove(size)
        } else {
            currentOos.add(size)
        }
        _outOfStockSizes.value = currentOos
    }

    fun validateForm(): Boolean {
        val orig = _originalPrice.value.toDoubleOrNull()
        val sell = _sellingPrice.value.toDoubleOrNull()
        val stock = _stockQuantity.value.toIntOrNull()

        if (_title.value.isBlank()) return false
        if (orig == null || orig <= 0) return false
        if (sell == null || sell <= 0 || sell > orig) return false
        if (stock == null || stock < 0) return false
        if (_description.value.isBlank()) return false
        if (_imageUrl.value.isBlank()) return false

        return true
    }

    fun publishProduct() {
        if (!validateForm()) {
            _publishState.value = SellerPublishState.Error("Please fill all fields correctly with valid prices and stock.")
            return
        }

        val orig = _originalPrice.value.toDouble()
        val sell = _sellingPrice.value.toDouble()
        val stock = _stockQuantity.value.toInt()

        _publishState.value = SellerPublishState.Loading

        val hasSizes = _category.value.equals("Fashion", ignoreCase = true) || _category.value.equals("Footwear", ignoreCase = true)
        val finalAvailableSizes = if (hasSizes) _availableSizes.value else emptyList()
        val finalOutOfStockSizes = if (hasSizes) _outOfStockSizes.value else emptyList()

        viewModelScope.launch {
            val newSellerProduct = SellerProduct(
                id = "sp_" + UUID.randomUUID().toString().take(8),
                sellerId = "seller_1",
                title = _title.value.trim(),
                description = _description.value.trim(),
                originalPrice = orig,
                discountedPrice = sell,
                category = _category.value,
                imageUrl = _imageUrl.value.trim(),
                stockQuantity = stock,
                status = if (stock > 0) "ACTIVE" else "OUT_OF_STOCK",
                availableSizes = finalAvailableSizes,
                outOfStockSizes = finalOutOfStockSizes
            )

            val success = sellerRepository.addSellerProduct(newSellerProduct)
            if (success) {
                _publishState.value = SellerPublishState.Success
                resetForm()
            } else {
                _publishState.value = SellerPublishState.Error("Failed to publish product. Please try again.")
            }
        }
    }

    fun resetPublishState() {
        _publishState.value = SellerPublishState.Idle
    }

    fun resetForm() {
        _title.value = ""
        _category.value = "Fashion"
        _originalPrice.value = ""
        _sellingPrice.value = ""
        _stockQuantity.value = "10"
        _description.value = ""
        _imageUrl.value = ""
        _imageSource.value = ImageSource.NONE
        _availableSizes.value = supportedFashionSizes
        _outOfStockSizes.value = emptyList()
    }
}
