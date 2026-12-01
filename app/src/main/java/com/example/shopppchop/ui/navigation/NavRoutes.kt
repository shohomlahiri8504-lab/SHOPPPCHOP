package com.example.shopppchop.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NavRoute : NavKey

@Serializable
data object SplashRoute : NavRoute

@Serializable
data object HomeRoute : NavRoute

@Serializable
data object CategoriesRoute : NavRoute

@Serializable
data object CartRoute : NavRoute

@Serializable
data object ProfileRoute : NavRoute

@Serializable
data class ProductDetailsRoute(val productId: String) : NavRoute

@Serializable
data object CheckoutRoute : NavRoute

@Serializable
data class OrderSuccessRoute(val orderId: String) : NavRoute

@Serializable
data object LoginRoute : NavRoute

@Serializable
data object WishlistRoute : NavRoute

@Serializable
data object NotificationsRoute : NavRoute

@Serializable
data object CouponWalletRoute : NavRoute

@Serializable
data object AddressBookRoute : NavRoute

@Serializable
data object HelpSupportChatRoute : NavRoute
