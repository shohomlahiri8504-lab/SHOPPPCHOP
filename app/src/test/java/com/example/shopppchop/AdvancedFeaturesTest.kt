package com.example.shopppchop

import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.NotificationType
import com.example.shopppchop.data.model.Review
import com.example.shopppchop.data.repository.AddressRepositoryImpl
import com.example.shopppchop.data.repository.NotificationRepositoryImpl
import com.example.shopppchop.data.repository.OrderRepositoryImpl
import com.example.shopppchop.data.repository.ProductRepositoryImpl
import com.example.shopppchop.data.repository.ReviewRepositoryImpl
import com.example.shopppchop.data.repository.SettingsRepositoryImpl
import com.example.shopppchop.data.repository.ThemeMode
import com.example.shopppchop.data.repository.WishlistRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedFeaturesTest {

    @Test
    fun testWishlistRepositoryOperations() = runTest {
        val wishlistRepo = WishlistRepositoryImpl()
        val productRepo = ProductRepositoryImpl()

        val initialIds = wishlistRepo.wishlistIds.value
        assertTrue(initialIds.contains("prod_1"))

        wishlistRepo.toggleWishlist("prod_3")
        assertTrue(wishlistRepo.wishlistIds.value.contains("prod_3"))

        wishlistRepo.toggleWishlist("prod_3")
        assertFalse(wishlistRepo.wishlistIds.value.contains("prod_3"))

        val allProducts = productRepo.getProducts().first()
        val wishlisted = wishlistRepo.getWishlistedProducts(allProducts).first()
        assertTrue(wishlisted.isNotEmpty())
    }

    @Test
    fun testNotificationRepositoryOperations() = runTest {
        val notifRepo = NotificationRepositoryImpl()
        val initialNotifs = notifRepo.notifications.first()
        assertTrue(initialNotifs.isNotEmpty())

        val unreadBefore = notifRepo.unreadCount.value
        assertTrue(unreadBefore > 0)

        val firstId = initialNotifs.first().id
        notifRepo.markAsRead(firstId)

        notifRepo.addNotification("Test Alert", "This is a test notification message", NotificationType.GENERAL)
        val updatedNotifs = notifRepo.notifications.first()
        assertEquals("Test Alert", updatedNotifs.first().title)

        notifRepo.markAllAsRead()
        assertEquals(0, notifRepo.unreadCount.value)

        notifRepo.clearAll()
        assertTrue(notifRepo.notifications.first().isEmpty())
    }

    @Test
    fun testAddressRepositoryOperations() = runTest {
        val addressRepo = AddressRepositoryImpl()
        val addresses = addressRepo.addresses.first()
        assertTrue(addresses.size >= 3) // Home, Office, Parents

        val newAddress = Address(
            id = "addr_new",
            title = "Vacation House",
            name = "Rahul Sharma",
            phone = "+91 9876543210",
            pincode = "400001",
            addressLine = "Marine Drive",
            city = "Mumbai",
            state = "Maharashtra",
            isDefault = true
        )

        addressRepo.addAddress(newAddress)
        val updatedAddresses = addressRepo.addresses.first()
        assertTrue(updatedAddresses.any { it.id == "addr_new" })
        assertEquals("Vacation House", addressRepo.selectedAddress.value?.title)

        addressRepo.deleteAddress("addr_new")
        assertFalse(addressRepo.addresses.first().any { it.id == "addr_new" })
    }

    @Test
    fun testSettingsRepositoryThemeToggle() = runTest {
        val settingsRepo = SettingsRepositoryImpl()
        assertEquals(ThemeMode.SYSTEM, settingsRepo.themeMode.value)

        settingsRepo.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, settingsRepo.themeMode.value)

        settingsRepo.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, settingsRepo.themeMode.value)
    }

    @Test
    fun testReviewRepositoryAndOrderReturnFlow() = runTest {
        val reviewRepo = ReviewRepositoryImpl()
        val orderRepo = OrderRepositoryImpl()

        val initialReviews = reviewRepo.reviews.first()
        assertTrue(initialReviews.isNotEmpty())

        val newReview = Review(
            id = "REV-999",
            productId = "prod_1",
            orderId = "ORD-TEST",
            rating = 5,
            comment = "Fantastic!",
            userName = "Test User",
            timestamp = System.currentTimeMillis()
        )
        reviewRepo.addReview(newReview)
        assertEquals(5, reviewRepo.getReviewsForProduct("prod_1").first().rating)

        val sampleAddress = Address("1", "Home", "Rahul", "+919876543210", "400001", "MG Road", "Mumbai", "Maharashtra", true)
        val createdOrder = orderRepo.createOrder(emptyList(), 1000.0, 0.0, 0.0, 1000.0, sampleAddress)
        orderRepo.updateOrderStatus(createdOrder.id, "Return Requested")
        val fetchedOrder = orderRepo.getOrderById(createdOrder.id)
        assertEquals("Return Requested", fetchedOrder?.status)
    }
}
