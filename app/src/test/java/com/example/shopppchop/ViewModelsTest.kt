package com.example.shopppchop

import com.example.shopppchop.data.repository.CartRepositoryImpl
import com.example.shopppchop.data.repository.OrderRepositoryImpl
import com.example.shopppchop.data.repository.ProductRepositoryImpl
import com.example.shopppchop.data.repository.UserRepositoryImpl
import com.example.shopppchop.viewmodel.AuthTab
import com.example.shopppchop.viewmodel.AuthViewModel
import com.example.shopppchop.viewmodel.CartViewModel
import com.example.shopppchop.viewmodel.CheckoutViewModel
import com.example.shopppchop.viewmodel.OrderPlacementState
import com.example.shopppchop.viewmodel.OtpState
import com.example.shopppchop.viewmodel.ProductViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testProductViewModelPincodeChecker() {
        val productRepo = ProductRepositoryImpl()
        val viewModel = ProductViewModel(productRepo)

        viewModel.onPincodeQueryChange("110001")
        viewModel.checkPincodeDelivery()
        assertEquals(true, viewModel.isPincodeValid.value)
        assertTrue(viewModel.pincodeDeliveryMessage.value?.contains("Express") == true)

        viewModel.onPincodeQueryChange("123")
        viewModel.checkPincodeDelivery()
        assertEquals(false, viewModel.isPincodeValid.value)
        assertEquals("Please enter a valid 6-digit Indian PIN code.", viewModel.pincodeDeliveryMessage.value)
    }

    @Test
    fun testCartViewModelCalculations() = runTest {
        val productRepo = ProductRepositoryImpl()
        val cartRepo = CartRepositoryImpl()
        val viewModel = CartViewModel(cartRepo)

        val product = productRepo.getProducts().first().first()
        viewModel.addToCart(product, 1)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.totalItemCount.value)
        assertEquals(product.discountedPrice, viewModel.subtotal.value, 0.01)

        // Free delivery over ₹500 subtotal, otherwise ₹49
        val expectedDelivery = if (viewModel.subtotal.value >= 500.0) 0.0 else 49.0
        assertEquals(expectedDelivery, viewModel.deliveryFee.value, 0.01)

        viewModel.onPromoCodeChange("SHOPPP10")
        viewModel.applyPromoCode()
        testDispatcher.scheduler.advanceUntilIdle()

        val expectedDiscount = viewModel.subtotal.value * 0.10
        assertEquals(expectedDiscount, viewModel.discount.value, 0.01)
    }

    @Test
    fun testCheckoutViewModelOrderPlacement() = runTest {
        val productRepo = ProductRepositoryImpl()
        val cartRepo = CartRepositoryImpl()
        val orderRepo = OrderRepositoryImpl()
        val userRepo = UserRepositoryImpl()

        val checkoutViewModel = CheckoutViewModel(cartRepo, orderRepo, userRepo)
        val product = productRepo.getProducts().first().first()

        cartRepo.addToCart(product, 1)
        assertTrue(checkoutViewModel.validateAddress())

        checkoutViewModel.placeOrder(isPaymentAlreadyDone = true)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = checkoutViewModel.orderPlacementState.value
        assertTrue("State should be Success but was $state", state is OrderPlacementState.Success)
        assertTrue("Cart should be cleared after order", cartRepo.cartItems.value.isEmpty())
        assertEquals(1, orderRepo.orders.value.size)
    }

    @Test
    fun testAuthViewModelPhoneOtpFlow() {
        val userRepo = UserRepositoryImpl()
        val authViewModel = AuthViewModel(userRepo)

        authViewModel.setSelectedTab(AuthTab.PHONE)
        assertEquals(AuthTab.PHONE, authViewModel.selectedTab.value)

        // Invalid phone number test
        authViewModel.onPhoneChanged("98765")
        authViewModel.sendOtp()
        assertTrue(authViewModel.otpState.value is OtpState.Error)

        // Valid phone number test
        authViewModel.onPhoneChanged("9876543210")
        authViewModel.sendOtp()
        assertEquals(OtpState.Sent, authViewModel.otpState.value)
        assertEquals("123456", authViewModel.enteredOtp.value)

        // Invalid OTP verification test
        assertFalse(authViewModel.verifyOtp("000000"))
        assertTrue(authViewModel.otpState.value is OtpState.Error)

        // Valid OTP verification test
        assertTrue(authViewModel.verifyOtp("123456"))
        assertEquals(OtpState.Verified, authViewModel.otpState.value)
        assertTrue(authViewModel.isLoggedIn.value)
        assertEquals("+91 9876543210", authViewModel.currentUser.value.phone)
    }

    @Test
    fun testAuthViewModelEmailLoginAndAdminCheck() = runTest {
        val userRepo = UserRepositoryImpl()
        val authViewModel = AuthViewModel(userRepo)

        // Check Admin Gmail Verification Logic
        assertTrue(authViewModel.isAdminUser("shopppchop.admin@gmail.com"))
        assertTrue(authViewModel.isAdminUser("admin@gmail.com"))
        assertTrue(authViewModel.isAdminUser("test.admin@gmail.com"))
        assertFalse(authViewModel.isAdminUser("user@example.com"))
        assertFalse(authViewModel.isAdminUser("user@gmail.com"))

        // Login with authorized Admin Gmail
        authViewModel.setSelectedTab(AuthTab.EMAIL)
        authViewModel.onEmailChanged("shopppchop.admin@gmail.com")
        authViewModel.onPasswordChanged("adminPass123")

        val loginSuccess = authViewModel.loginWithEmail()
        assertTrue(loginSuccess)
        assertTrue(authViewModel.isLoggedIn.value)
        assertEquals("shopppchop.admin@gmail.com", authViewModel.currentUser.value.email)

        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("Admin state should be true for authorized Gmail", authViewModel.isAdmin.value)
    }

    @Test
    fun testAuthViewModelGuestAndLogout() = runTest {
        val userRepo = UserRepositoryImpl()
        val authViewModel = AuthViewModel(userRepo)

        authViewModel.logout()
        assertFalse(authViewModel.isLoggedIn.value)
        assertEquals("Guest User", authViewModel.currentUser.value.name)

        authViewModel.loginAsGuest()
        assertFalse(authViewModel.isLoggedIn.value)
        assertEquals(OtpState.NotSent, authViewModel.otpState.value)
    }
}
