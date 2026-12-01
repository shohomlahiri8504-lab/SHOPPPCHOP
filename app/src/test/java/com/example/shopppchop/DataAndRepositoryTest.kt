package com.example.shopppchop

import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.data.repository.CartRepositoryImpl
import com.example.shopppchop.data.repository.OrderRepositoryImpl
import com.example.shopppchop.data.repository.ProductRepositoryImpl
import com.example.shopppchop.data.repository.UserRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataAndRepositoryTest {

    @Test
    fun testProductRepositoryInitialDataAndSearch() = runTest {
        val repo = ProductRepositoryImpl()
        val products = repo.getProducts().first()
        assertTrue("Products list should not be empty", products.isNotEmpty())

        val headphones = repo.getProductById("prod_1").first()
        assertNotNull(headphones)
        assertEquals("Wireless Noise Cancelling Headphones", headphones?.title)

        val electronics = repo.getProductsByCategory("Electronics").first()
        assertTrue("Electronics list should contain products", electronics.isNotEmpty())
        assertTrue("All returned items should be in Electronics category", electronics.all { it.category == "Electronics" })

        val searchResults = repo.searchProducts("Smartphone").first()
        assertEquals(1, searchResults.size)
        assertEquals("prod_2", searchResults.first().id)
    }

    @Test
    fun testAddProductToRepository() = runTest {
        val repo = ProductRepositoryImpl()
        val newProd = Product(
            id = "test_1",
            title = "Test Product",
            description = "Test Desc",
            originalPrice = 1000.0,
            discountedPrice = 500.0,
            discountPercentage = 50,
            rating = 5.0f,
            ratingCount = 10,
            category = "Electronics",
            imageUrl = "http://example.com/img.jpg"
        )
        repo.addProduct(newProd)
        val products = repo.getProducts().first()
        assertTrue(products.any { it.id == "test_1" })
    }

    @Test
    fun testCartRepositoryOperations() = runTest {
        val repo = CartRepositoryImpl()
        val prod = Product(
            id = "prod_1",
            title = "Headphones",
            description = "Desc",
            originalPrice = 2000.0,
            discountedPrice = 1000.0,
            discountPercentage = 50,
            rating = 4.5f,
            ratingCount = 100,
            category = "Electronics",
            imageUrl = "http://example.com/img.jpg"
        )

        repo.addToCart(prod, 2)
        assertEquals(1, repo.cartItems.value.size)
        assertEquals(2, repo.cartItems.value.first().quantity)
        assertEquals(2000.0, repo.cartItems.value.first().totalPrice, 0.01)

        repo.updateQuantity("prod_1", 3)
        assertEquals(3, repo.cartItems.value.first().quantity)

        val promoResult = repo.applyPromoCode("SHOPPP10")
        assertTrue(promoResult.isSuccess)
        assertEquals(300.0, repo.appliedDiscountAmount.value, 0.01)

        repo.removeFromCart("prod_1")
        assertTrue(repo.cartItems.value.isEmpty())
    }

    @Test
    fun testOrderRepositoryCreation() = runTest {
        val repo = OrderRepositoryImpl()
        val address = Address("Rahul", "9876543210", "110001", "Line 1", "Delhi", "Delhi")
        val order = repo.createOrder(
            items = emptyList(),
            subtotal = 1000.0,
            deliveryFee = 0.0,
            discount = 100.0,
            totalAmount = 900.0,
            address = address
        )

        assertNotNull(order.id)
        assertTrue(order.id.startsWith("ORD-"))
        assertEquals(1, repo.orders.value.size)
        assertEquals(order, repo.getOrderById(order.id))
    }

    @Test
    fun testUserRepositoryToggleAdmin() = runTest {
        val repo = UserRepositoryImpl()
        val initialAdmin = repo.currentUser.value.isAdmin

        repo.toggleAdminStatus()
        assertEquals(!initialAdmin, repo.currentUser.value.isAdmin)

        repo.setAdminStatus(true)
        assertTrue(repo.currentUser.value.isAdmin)
    }

    @Test
    fun testProductBadgesSpecificationsAndStockReduction() = runTest {
        val repo = ProductRepositoryImpl()
        val product = repo.getProductById("prod_1").first()
        assertNotNull(product)
        assertTrue("prod_1 should be best seller", product?.isBestSeller == true)
        assertTrue("prod_1 should have prime delivery", product?.isPrimeDelivery == true)
        assertTrue("prod_1 specifications should not be empty", product?.specifications?.isNotEmpty() == true)
        assertEquals("SHOPPPCHOP Tech", product?.specifications?.get("Brand"))

        val initialStock = product?.stockQuantity ?: 0
        repo.updateStockQuantity("prod_1", -5)
        val updatedProduct = repo.getProductById("prod_1").first()
        assertEquals(initialStock - 5, updatedProduct?.stockQuantity)

        // Reduce stock to 0 and verify isAvailable becomes false
        repo.updateStockQuantity("prod_1", -(updatedProduct?.stockQuantity ?: 0))
        val outOfStockProduct = repo.getProductById("prod_1").first()
        assertEquals(0, outOfStockProduct?.stockQuantity)
        assertEquals(false, outOfStockProduct?.isAvailable)
    }

    @Test
    fun testOrderRepositoryStatusUpdate() = runTest {
        val repo = OrderRepositoryImpl()
        val address = Address("Rahul", "9876543210", "110001", "Line 1", "Delhi", "Delhi")
        val order = repo.createOrder(
            items = emptyList(),
            subtotal = 1000.0,
            deliveryFee = 0.0,
            discount = 100.0,
            totalAmount = 900.0,
            address = address
        )

        assertEquals("Placed", order.status)
        repo.updateOrderStatus(order.id, "Shipped")
        val updatedOrder = repo.getOrderById(order.id)
        assertEquals("Shipped", updatedOrder?.status)
    }

    @Test
    fun testFashionSizeSelectionAndCartTracking() = runTest {
        val productRepo = ProductRepositoryImpl()
        val fashionProduct = productRepo.getProductById("prod_3").first()

        assertNotNull(fashionProduct)
        assertEquals("Fashion", fashionProduct?.category)
        assertTrue("prod_3 should have available sizes", fashionProduct?.availableSizes?.isNotEmpty() == true)
        assertTrue("prod_3 should have out-of-stock sizes", fashionProduct?.outOfStockSizes?.contains("XL") == true)

        val cartRepo = CartRepositoryImpl()
        cartRepo.addToCart(fashionProduct!!, quantity = 1, selectedSize = "L")

        val cartItems = cartRepo.cartItems.value
        assertEquals(1, cartItems.size)
        assertEquals("L", cartItems.first().selectedSize)

        // Adding same product with different size should create separate cart entry
        cartRepo.addToCart(fashionProduct, quantity = 1, selectedSize = "M")
        val updatedCartItems = cartRepo.cartItems.value
        assertEquals(2, updatedCartItems.size)
        assertTrue(updatedCartItems.any { it.selectedSize == "L" })
        assertTrue(updatedCartItems.any { it.selectedSize == "M" })
    }

    @Test
    fun testFootwearCategoryAndSizesInRepository() = runTest {
        val repo = ProductRepositoryImpl()
        val footwearProducts = repo.getProductsByCategory("Footwear").first()

        assertTrue("Footwear category should contain products", footwearProducts.isNotEmpty())
        val runningShoes = footwearProducts.find { it.title.contains("Running Shoes") }
        assertNotNull(runningShoes)
        assertEquals("Footwear", runningShoes?.category)
        assertEquals(listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"), runningShoes?.availableSizes)
        assertEquals(listOf("UK 6", "UK 10"), runningShoes?.outOfStockSizes)
    }
}
