import com.example.shopppchop.data.repository.ProductRepositoryImpl
import com.example.shopppchop.seller.data.SellerProduct
import com.example.shopppchop.seller.data.SellerRepositoryImpl
import com.example.shopppchop.seller.viewmodel.ImageSource
import com.example.shopppchop.seller.viewmodel.SellerAddProductViewModel
import com.example.shopppchop.seller.viewmodel.SellerAuthTab
import com.example.shopppchop.seller.viewmodel.SellerAuthViewModel
import com.example.shopppchop.seller.viewmodel.SellerDashboardViewModel
import com.example.shopppchop.seller.viewmodel.SellerOtpState
import com.example.shopppchop.seller.viewmodel.SellerPublishState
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SellerViewModelsTest {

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
    fun testSellerRepositoryAddAndSyncWithCustomerProductRepo() = runTest {
        val customerProductRepo = ProductRepositoryImpl()
        val sellerRepo = SellerRepositoryImpl(productRepository = customerProductRepo)

        val initialSellerProducts = sellerRepo.getSellerProducts().first()
        assertTrue("Initial seller products should not be empty", initialSellerProducts.isNotEmpty())

        val newSellerProd = SellerProduct(
            id = "sp_test_100",
            sellerId = "seller_1",
            title = "Pro Wireless Gaming Keyboard",
            description = "Mechanical RGB mechanical keyboard with custom switches.",
            originalPrice = 5999.0,
            discountedPrice = 3499.0,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=600&q=80",
            stockQuantity = 15,
            status = "ACTIVE"
        )

        val addResult = sellerRepo.addSellerProduct(newSellerProd)
        assertTrue("Add product should succeed", addResult)

        // Verify added to seller repository
        val updatedSellerProducts = sellerRepo.getSellerProducts().first()
        assertTrue("Updated list should contain new item", updatedSellerProducts.any { it.id == "sp_test_100" })

        // Verify live sync to customer marketplace ProductRepository!
        val customerProducts = customerProductRepo.getProducts().first()
        val syncedItem = customerProducts.find { it.id == "sp_test_100" }
        assertNotNull("Product must appear live in Customer ProductRepository", syncedItem)
        assertEquals("Pro Wireless Gaming Keyboard", syncedItem?.title)
        assertEquals(3499.0, syncedItem?.discountedPrice ?: 0.0, 0.01)

        // Test stock adjustment
        sellerRepo.updateStockQuantity("sp_test_100", 5)
        val productAfterStock = sellerRepo.getSellerProductById("sp_test_100").first()
        assertEquals(20, productAfterStock?.stockQuantity)

        // Test status toggle
        sellerRepo.toggleProductStatus("sp_test_100")
        val productAfterToggle = sellerRepo.getSellerProductById("sp_test_100").first()
        assertEquals("OUT_OF_STOCK", productAfterToggle?.status)

        // Test removal
        sellerRepo.removeSellerProduct("sp_test_100")
        val productsAfterRemove = sellerRepo.getSellerProducts().first()
        assertFalse(productsAfterRemove.any { it.id == "sp_test_100" })
    }

    @Test
    fun testSellerAuthViewModelVendorRegistrationAndLogin() {
        val authViewModel = SellerAuthViewModel()

        authViewModel.setSelectedTab(SellerAuthTab.REGISTER)
        assertEquals(SellerAuthTab.REGISTER, authViewModel.selectedTab.value)

        authViewModel.updateBusinessName("Quantum Electronics LLP")
        authViewModel.updateGstin("29BBBBB1111B2Z6")
        authViewModel.updateEmail("contact@quantumelectronics.in")
        authViewModel.updatePhone("9876543210")
        authViewModel.updateRegisterPassword("vendorPass123")

        val regResult = authViewModel.registerVendor()
        assertTrue("Vendor registration should succeed", regResult)
        assertTrue("Vendor should be logged in after registration", authViewModel.isLoggedIn.value)

        val seller = authViewModel.currentSeller.value
        assertNotNull(seller)
        assertEquals("Quantum Electronics LLP", seller?.businessName)
        assertEquals("29BBBBB1111B2Z6", seller?.gstin)

        // Test OTP simulation
        authViewModel.sendOtp()
        assertEquals(SellerOtpState.Sent, authViewModel.otpState.value)
        assertEquals("654321", authViewModel.enteredOtp.value)

        assertTrue(authViewModel.verifyOtp("654321"))
        assertEquals(SellerOtpState.Verified, authViewModel.otpState.value)

        // Test Logout
        authViewModel.logout()
        assertFalse(authViewModel.isLoggedIn.value)
    }

    @Test
    fun testSellerAddProductViewModelValidationAndPublishing() = runTest {
        val customerProductRepo = ProductRepositoryImpl()
        val sellerRepo = SellerRepositoryImpl(productRepository = customerProductRepo)
        val addProductViewModel = SellerAddProductViewModel(sellerRepository = sellerRepo)

        // Test initial invalid form validation
        assertFalse("Empty form should fail validation", addProductViewModel.validateForm())

        // Fill form fields
        addProductViewModel.updateTitle("Smart Fitness Smartband")
        addProductViewModel.updateCategory("Electronics")
        addProductViewModel.updateOriginalPrice("2999")
        addProductViewModel.updateSellingPrice("1499")
        addProductViewModel.updateStockQuantity("25")
        addProductViewModel.updateDescription("Track heart rate, steps, SpO2 with AMOLED touch display.")
        addProductViewModel.updateImageUrl("https://images.unsplash.com/photo-1575311373937-040b8e1fd5b6?w=600&q=80")

        assertTrue("Valid form should pass validation", addProductViewModel.validateForm())

        addProductViewModel.publishProduct()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = addProductViewModel.publishState.value
        assertTrue("Publish state should be Success but was $state", state is SellerPublishState.Success)

        // Verify product in Seller Repository
        val sellerProducts = sellerRepo.getSellerProducts().first()
        assertTrue("Seller products should contain Smart Fitness Smartband", sellerProducts.any { it.title == "Smart Fitness Smartband" })

        // Verify live sync to Customer Marketplace!
        val customerProducts = customerProductRepo.getProducts().first()
        assertTrue("Customer Marketplace should contain Smart Fitness Smartband", customerProducts.any { it.title == "Smart Fitness Smartband" })
    }

    @Test
    fun testSellerDashboardViewModelMetrics() = runTest {
        val sellerRepo = SellerRepositoryImpl()
        val dashboardViewModel = SellerDashboardViewModel(sellerRepository = sellerRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val metrics = dashboardViewModel.storeMetrics.value
        assertNotNull(metrics)
        assertTrue(metrics.totalRevenue > 0)
        assertTrue(metrics.productsListed > 0)
        assertEquals(4.8f, metrics.averageRating, 0.1f)

        val products = dashboardViewModel.sellerProducts.value
        assertTrue("Seller products in dashboard should not be empty", products.isNotEmpty())
    }

    @Test
    fun testSellerOrderFulfillmentAndUnreadCount() = runTest {
        val sellerRepo = SellerRepositoryImpl()
        val dashboardViewModel = SellerDashboardViewModel(sellerRepository = sellerRepo)
        testDispatcher.scheduler.advanceUntilIdle()

        val orders = dashboardViewModel.sellerOrders.value
        assertTrue("Initial seller orders should not be empty", orders.isNotEmpty())

        val firstOrderId = orders.first().id
        dashboardViewModel.updateOrderStatus(firstOrderId, "Shipped")
        testDispatcher.scheduler.advanceUntilIdle()

        val updatedOrders = dashboardViewModel.sellerOrders.value
        assertEquals("Shipped", updatedOrders.find { it.id == firstOrderId }?.status)

        dashboardViewModel.markOrderAsRead(firstOrderId)
        assertEquals(true, updatedOrders.find { it.id == firstOrderId }?.isRead)
    }

    @Test
    fun testSellerFashionSizeSetupAndPublishing() = runTest {
        val customerProductRepo = ProductRepositoryImpl()
        val sellerRepo = SellerRepositoryImpl(productRepository = customerProductRepo)
        val viewModel = SellerAddProductViewModel(sellerRepository = sellerRepo)

        viewModel.updateTitle("Silk Designer Dress")
        viewModel.updateCategory("Fashion")
        viewModel.updateOriginalPrice("4999")
        viewModel.updateSellingPrice("2999")
        viewModel.updateStockQuantity("15")
        viewModel.updateDescription("Gorgeous Silk Evening Dress with embroidery.")
        viewModel.updateImageUrl("https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&q=80")

        // Toggle available sizes and out of stock sizes
        viewModel.toggleAvailableSize("XXL") // remove XXL
        viewModel.toggleSizeStockStatus("XL") // mark XL out of stock

        assertTrue(viewModel.validateForm())
        viewModel.publishProduct()
        testDispatcher.scheduler.advanceUntilIdle()

        val publishedSellerProd = sellerRepo.getSellerProducts().first().find { it.title == "Silk Designer Dress" }
        assertNotNull(publishedSellerProd)
        assertTrue(publishedSellerProd?.availableSizes?.contains("M") == true)
        assertFalse(publishedSellerProd?.availableSizes?.contains("XXL") == true)
        assertTrue(publishedSellerProd?.outOfStockSizes?.contains("XL") == true)

        val publishedCustomerProd = customerProductRepo.getProducts().first().find { it.title == "Silk Designer Dress" }
        assertNotNull(publishedCustomerProd)
        assertTrue(publishedCustomerProd?.availableSizes?.contains("M") == true)
        assertTrue(publishedCustomerProd?.outOfStockSizes?.contains("XL") == true)
    }

    @Test
    fun testSellerFootwearSizeSetupAndPublishing() = runTest {
        val customerProductRepo = ProductRepositoryImpl()
        val sellerRepo = SellerRepositoryImpl(productRepository = customerProductRepo)
        val viewModel = SellerAddProductViewModel(sellerRepository = sellerRepo)

        viewModel.updateTitle("Pro Runner Leather Sneakers")
        viewModel.updateCategory("Footwear")
        assertEquals(viewModel.supportedFootwearSizes, viewModel.availableSizes.value)

        viewModel.updateOriginalPrice("4999")
        viewModel.updateSellingPrice("2499")
        viewModel.updateStockQuantity("20")
        viewModel.updateDescription("Comfortable sports running shoes.")
        viewModel.updateImageUrl("https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80")

        // Toggle sizes
        viewModel.toggleAvailableSize("UK 11") // remove UK 11
        viewModel.toggleSizeStockStatus("UK 6") // mark UK 6 out of stock

        assertTrue(viewModel.validateForm())
        viewModel.publishProduct()
        testDispatcher.scheduler.advanceUntilIdle()

        val publishedSellerProd = sellerRepo.getSellerProducts().first().find { it.title == "Pro Runner Leather Sneakers" }
        assertNotNull(publishedSellerProd)
        assertEquals("Footwear", publishedSellerProd?.category)
        assertTrue(publishedSellerProd?.availableSizes?.contains("UK 9") == true)
        assertFalse(publishedSellerProd?.availableSizes?.contains("UK 11") == true)
        assertTrue(publishedSellerProd?.outOfStockSizes?.contains("UK 6") == true)

        val publishedCustomerProd = customerProductRepo.getProducts().first().find { it.title == "Pro Runner Leather Sneakers" }
        assertNotNull(publishedCustomerProd)
        assertEquals("Footwear", publishedCustomerProd?.category)
        assertTrue(publishedCustomerProd?.availableSizes?.contains("UK 9") == true)
        assertTrue(publishedCustomerProd?.outOfStockSizes?.contains("UK 6") == true)
    }

    @Test
    fun testSellerImageSelectionOptionsAndSourceTracking() = runTest {
        val viewModel = SellerAddProductViewModel()

        // Default state
        assertEquals("", viewModel.imageUrl.value)
        assertEquals(ImageSource.NONE, viewModel.imageSource.value)

        // Option 3: URL Input
        val sampleUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80"
        viewModel.updateImageUrl(sampleUrl)
        assertEquals(sampleUrl, viewModel.imageUrl.value)
        assertEquals(ImageSource.URL, viewModel.imageSource.value)

        // Option 1: Gallery URI selection (mocked Uri string)
        val mockGalleryUriStr = "content://media/external/images/media/101"
        viewModel.setImageUriString(mockGalleryUriStr, ImageSource.GALLERY)
        assertEquals(mockGalleryUriStr, viewModel.imageUrl.value)
        assertEquals(ImageSource.GALLERY, viewModel.imageSource.value)

        // Option 2: Camera photo capture (mocked Camera Uri)
        val mockCameraUriStr = "content://com.example.shopppchop.fileprovider/cache_files/seller_product_123.jpg"
        viewModel.setImageUriString(mockCameraUriStr, ImageSource.CAMERA)
        assertEquals(mockCameraUriStr, viewModel.imageUrl.value)
        assertEquals(ImageSource.CAMERA, viewModel.imageSource.value)

        // Test Remove Image
        viewModel.removeImage()
        assertEquals("", viewModel.imageUrl.value)
        assertEquals(ImageSource.NONE, viewModel.imageSource.value)
        assertFalse(viewModel.validateForm())
    }
}
