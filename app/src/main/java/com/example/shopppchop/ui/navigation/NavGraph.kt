package com.example.shopppchop.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.shopppchop.ui.screens.AddressBookScreen
import com.example.shopppchop.ui.screens.CartScreen
import com.example.shopppchop.ui.screens.CategoriesScreen
import com.example.shopppchop.ui.screens.CheckoutAddressScreen
import com.example.shopppchop.ui.screens.CouponWalletScreen
import com.example.shopppchop.ui.screens.HelpSupportChatScreen
import com.example.shopppchop.ui.screens.HomeScreen
import com.example.shopppchop.ui.screens.LoginScreen
import com.example.shopppchop.ui.screens.NotificationsScreen
import com.example.shopppchop.ui.screens.OrderSuccessScreen
import com.example.shopppchop.ui.screens.ProductDetailsScreen
import com.example.shopppchop.ui.screens.ProfileScreen
import com.example.shopppchop.ui.screens.SplashScreen
import com.example.shopppchop.ui.screens.WishlistScreen
import com.example.shopppchop.viewmodel.AuthViewModel
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.ProductViewModel

@Composable
fun AppNavDisplay(
    backStack: NavBackStack<NavKey>,
    onSelectTopLevel: (NavRoute) -> Unit,
    productViewModel: ProductViewModel,
    cartViewModel: CartViewModel,
    authViewModel: AuthViewModel,
    onOpenSellerMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.size - 1)
            }
        },
        entryProvider = entryProvider {
            entry<SplashRoute> {
                SplashScreen(
                    onSplashFinished = {
                        backStack.add(HomeRoute)
                        backStack.remove(SplashRoute)
                    }
                )
            }

            entry<HomeRoute> {
                HomeScreen(
                    onProductClick = { productId ->
                        backStack.add(ProductDetailsRoute(productId))
                    },
                    onCartClick = {
                        onSelectTopLevel(CartRoute)
                    },
                    onNotificationClick = {
                        backStack.add(NotificationsRoute)
                    },
                    onWishlistClick = {
                        backStack.add(WishlistRoute)
                    },
                    onOpenCouponWallet = {
                        backStack.add(CouponWalletRoute)
                    },
                    onOpenAddressBook = {
                        backStack.add(AddressBookRoute)
                    },
                    productViewModel = productViewModel,
                    cartViewModel = cartViewModel
                )
            }

            entry<CategoriesRoute> {
                CategoriesScreen(
                    onProductClick = { productId ->
                        backStack.add(ProductDetailsRoute(productId))
                    },
                    onCategorySelectedAndNavigateToHome = { _ ->
                        onSelectTopLevel(HomeRoute)
                    },
                    productViewModel = productViewModel,
                    cartViewModel = cartViewModel
                )
            }

            entry<CartRoute> {
                CartScreen(
                    onNavigateToCheckout = {
                        if (authViewModel.isLoggedIn.value) {
                            backStack.add(CheckoutRoute)
                        } else {
                            backStack.add(LoginRoute)
                        }
                    },
                    onContinueShopping = {
                        onSelectTopLevel(HomeRoute)
                    },
                    cartViewModel = cartViewModel
                )
            }

            entry<ProfileRoute> {
                ProfileScreen(
                    onOpenSellerApp = onOpenSellerMode,
                    onNavigateToLogin = {
                        backStack.add(LoginRoute)
                    },
                    onNavigateToWishlist = {
                        backStack.add(WishlistRoute)
                    },
                    onNavigateToNotifications = {
                        backStack.add(NotificationsRoute)
                    },
                    onNavigateToCouponWallet = {
                        backStack.add(CouponWalletRoute)
                    },
                    onNavigateToAddressBook = {
                        backStack.add(AddressBookRoute)
                    },
                    onNavigateToHelpChat = {
                        backStack.add(HelpSupportChatRoute)
                    },
                    authViewModel = authViewModel
                )
            }

            entry<LoginRoute> {
                LoginScreen(
                    onLoginSuccess = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.size - 1)
                        }
                    },
                    onBackClick = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.size - 1)
                        }
                    },
                    authViewModel = authViewModel
                )
            }

            entry<ProductDetailsRoute> { key ->
                ProductDetailsScreen(
                    productId = key.productId,
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    },
                    onNavigateToCheckout = {
                        if (authViewModel.isLoggedIn.value) {
                            backStack.add(CheckoutRoute)
                        } else {
                            backStack.add(LoginRoute)
                        }
                    },
                    productViewModel = productViewModel,
                    cartViewModel = cartViewModel
                )
            }

            entry<CheckoutRoute> {
                CheckoutAddressScreen(
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    },
                    onOrderPlacedSuccess = { orderId ->
                        while (backStack.size > 1 && backStack.lastOrNull() !in listOf(HomeRoute, CategoriesRoute, CartRoute, ProfileRoute)) {
                            backStack.removeAt(backStack.size - 1)
                        }
                        backStack.add(OrderSuccessRoute(orderId))
                    },
                    cartViewModel = cartViewModel
                )
            }

            entry<OrderSuccessRoute> { key ->
                OrderSuccessScreen(
                    orderId = key.orderId,
                    onContinueShopping = {
                        onSelectTopLevel(HomeRoute)
                    },
                    onViewOrders = {
                        onSelectTopLevel(ProfileRoute)
                    }
                )
            }

            entry<WishlistRoute> {
                WishlistScreen(
                    onProductClick = { productId ->
                        backStack.add(ProductDetailsRoute(productId))
                    },
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    },
                    productViewModel = productViewModel,
                    cartViewModel = cartViewModel
                )
            }

            entry<NotificationsRoute> {
                NotificationsScreen(
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    }
                )
            }

            entry<CouponWalletRoute> {
                CouponWalletScreen(
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    },
                    onApplyCoupon = { code ->
                        cartViewModel.onPromoCodeChange(code)
                        cartViewModel.applyPromoCode()
                    }
                )
            }

            entry<AddressBookRoute> {
                AddressBookScreen(
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    }
                )
            }

            entry<HelpSupportChatRoute> {
                HelpSupportChatScreen(
                    onBackClick = {
                        if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                    }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
