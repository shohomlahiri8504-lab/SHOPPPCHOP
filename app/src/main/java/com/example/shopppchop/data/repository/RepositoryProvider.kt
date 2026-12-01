package com.example.shopppchop.data.repository

import android.content.Context
import com.example.shopppchop.seller.data.SellerRepositoryProvider

object RepositoryProvider {
    val productRepository: ProductRepository by lazy { ProductRepositoryImpl() }
    val cartRepository: CartRepository by lazy { CartRepositoryImpl() }
    val orderRepository: OrderRepository by lazy { OrderRepositoryImpl() }
    val userRepository: UserRepository by lazy { UserRepositoryImpl() }
    val wishlistRepository: WishlistRepository by lazy { WishlistRepositoryImpl() }
    val notificationRepository: NotificationRepository by lazy { NotificationRepositoryImpl() }
    val addressRepository: AddressRepository by lazy { AddressRepositoryImpl() }
    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl() }
    val reviewRepository: ReviewRepository by lazy { ReviewRepositoryImpl() }

    fun initialize(context: Context) {
        productRepository.initializePersistence(context)
        SellerRepositoryProvider.sellerRepository.initializePersistence(context)
    }
}
