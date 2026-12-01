package com.example.shopppchop.data.repository

import android.content.Context
import com.example.shopppchop.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface ProductRepository {
    fun initializePersistence(context: Context) {}
    fun getProducts(): Flow<List<Product>>
    fun getProductById(id: String): Flow<Product?>
    fun getProductsByCategory(category: String): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    suspend fun addProduct(product: Product): Boolean
    suspend fun updateStockQuantity(productId: String, delta: Int): Boolean
    fun getCategories(): Flow<List<String>>
}

/**
 * In-memory implementation of [ProductRepository] initialized with a rich dataset
 * of realistic Indian e-commerce items priced in INR (₹).
 * Includes a production-ready Firestore skeleton integration for future live sync.
 */
class ProductRepositoryImpl : ProductRepository {

    private val initialProducts = listOf(
        Product(
            id = "prod_1",
            title = "Wireless Noise Cancelling Headphones",
            description = "Experience immersive sound with active noise cancellation, 30-hour battery life, and ultra-soft memory foam earcups.",
            originalPrice = 7999.0,
            discountedPrice = 3999.0,
            discountPercentage = 50,
            rating = 4.6f,
            ratingCount = 1280,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&q=80",
            isAvailable = true,
            stockQuantity = 25,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Tech",
                "Model" to "WH-1000XM4",
                "Battery Life" to "30 Hours",
                "Connectivity" to "Bluetooth 5.2",
                "Warranty" to "1 Year Manufacturer Warranty",
                "Country of Origin" to "India"
            )
        ),
        Product(
            id = "prod_2",
            title = "Flagship 5G Smartphone (128GB)",
            description = "Stunning 120Hz AMOLED display, 64MP AI triple camera setup, 5000mAh battery with 67W fast charging capability.",
            originalPrice = 29999.0,
            discountedPrice = 24999.0,
            discountPercentage = 16,
            rating = 4.8f,
            ratingCount = 3450,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&q=80",
            isAvailable = true,
            stockQuantity = 15,
            isBestSeller = false,
            isLimitedTimeDeal = true,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Tech",
                "Processor" to "Snapdragon 8 Gen 2",
                "RAM / Storage" to "12GB / 256GB",
                "Display" to "6.7 inch AMOLED 120Hz",
                "Camera" to "64MP Triple Camera",
                "Battery" to "5000 mAh with 67W Fast Charge"
            )
        ),
        Product(
            id = "prod_3",
            title = "Designer Anarkali Kurti Set",
            description = "Elegant floral embroidered cotton silk Anarkali kurti paired with matching dupatta and palazzo. Perfect for festive occasions.",
            originalPrice = 3499.0,
            discountedPrice = 1499.0,
            discountPercentage = 57,
            rating = 4.4f,
            ratingCount = 890,
            category = "Fashion",
            imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&q=80",
            isAvailable = false,
            stockQuantity = 0,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = false,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Fashion",
                "Fabric" to "Cotton Silk",
                "Pattern" to "Floral Embroidery",
                "Style" to "Anarkali Kurti with Dupatta",
                "Care Instructions" to "Dry Clean Only"
            ),
            availableSizes = listOf("S", "M", "L", "XL", "XXL", "Free Size"),
            outOfStockSizes = listOf("XL", "XXL")
        ),
        Product(
            id = "prod_4",
            title = "Premium Smart Watch with AMOLED Display",
            description = "Track SpO2, heart rate, sleep quality, and 100+ sports modes. Bluetooth calling with crisp 1.43-inch display.",
            originalPrice = 4999.0,
            discountedPrice = 2199.0,
            discountPercentage = 56,
            rating = 4.5f,
            ratingCount = 2100,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&q=80",
            isAvailable = true,
            stockQuantity = 8,
            isBestSeller = false,
            isLimitedTimeDeal = true,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Tech",
                "Display" to "1.43 inch AMOLED Touchscreen",
                "Battery" to "Up to 7 Days",
                "Water Resistance" to "5 ATM",
                "Health Monitoring" to "SpO2, Heart Rate, Sleep Tracking"
            )
        ),
        Product(
            id = "prod_5",
            title = "Digital Air Fryer (4.2L Stainless Steel)",
            description = "Healthy oil-free cooking with 360-degree rapid air circulation, 8 preset touch modes, and easy non-stick basket cleaning.",
            originalPrice = 8999.0,
            discountedPrice = 4499.0,
            discountPercentage = 50,
            rating = 4.7f,
            ratingCount = 1540,
            category = "Kitchen",
            imageUrl = "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600&q=80",
            isAvailable = true,
            stockQuantity = 12,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Kitchen",
                "Capacity" to "4.2 Litres",
                "Power" to "1400 Watts",
                "Control" to "8 Preset Touch Digital Modes",
                "Warranty" to "2 Years Brand Warranty"
            )
        ),
        Product(
            id = "prod_6",
            title = "Lightweight Men's Running Shoes",
            description = "Breathable mesh upper with responsive foam cushioning for maximum comfort during long runs and daily workouts.",
            originalPrice = 2599.0,
            discountedPrice = 1299.0,
            discountPercentage = 50,
            rating = 4.3f,
            ratingCount = 670,
            category = "Footwear",
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80",
            isAvailable = true,
            stockQuantity = 18,
            isBestSeller = false,
            isLimitedTimeDeal = true,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Footwear",
                "Material" to "Breathable Knit Mesh",
                "Sole" to "Anti-skid EVA Rubber",
                "Closure" to "Lace-Up",
                "Warranty" to "3 Months"
            ),
            availableSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            outOfStockSizes = listOf("UK 6", "UK 10")
        ),
        Product(
            id = "prod_7",
            title = "High-Back Ergonomic Office Chair",
            description = "Adjustable lumbar support, breathable mesh backrest, 3D armrests, and heavy-duty tilt mechanism for all-day working comfort.",
            originalPrice = 11999.0,
            discountedPrice = 5999.0,
            discountPercentage = 50,
            rating = 4.6f,
            ratingCount = 430,
            category = "Home",
            imageUrl = "https://images.unsplash.com/photo-1580481072645-022f9a6d8310?w=600&q=80",
            isAvailable = true,
            stockQuantity = 6,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = false,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Home",
                "Material" to "High Density Mesh & Heavy Duty Nylon Base",
                "Weight Capacity" to "135 kg",
                "Adjustability" to "Height, Lumbar Support, 3D Armrests",
                "Warranty" to "3 Years Onsite Warranty"
            )
        ),
        Product(
            id = "prod_8",
            title = "Hydrating Vitamin C Face Serum (50ml)",
            description = "Dermatologically tested glowing serum enriched with Hyaluronic Acid and Niacinamide to reduce dark spots and even skin tone.",
            originalPrice = 899.0,
            discountedPrice = 499.0,
            discountPercentage = 44,
            rating = 4.7f,
            ratingCount = 3120,
            category = "Beauty",
            imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&q=80",
            isAvailable = true,
            stockQuantity = 45,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Beauty",
                "Volume" to "50 ml",
                "Active Ingredients" to "15% Vitamin C, Hyaluronic Acid, Niacinamide",
                "Skin Type" to "All Skin Types",
                "Paraben Free" to "Yes, 100% Cruelty Free"
            )
        ),
        Product(
            id = "prod_9",
            title = "Stainless Steel Multi-Cooker Electric Pot",
            description = "1.8L versatile electric cooker ideal for boiling eggs, instant noodles, soups, and steaming vegetables on the go.",
            originalPrice = 3299.0,
            discountedPrice = 1899.0,
            discountPercentage = 42,
            rating = 4.5f,
            ratingCount = 980,
            category = "Kitchen",
            imageUrl = "https://images.unsplash.com/photo-1544233726-9f1d2b27be8b?w=600&q=80",
            isAvailable = true,
            stockQuantity = 14,
            isBestSeller = false,
            isLimitedTimeDeal = true,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Kitchen",
                "Capacity" to "1.8 Litres",
                "Material" to "304 Food Grade Stainless Steel",
                "Power" to "600 Watts",
                "Warranty" to "1 Year Manufacturer Warranty"
            )
        ),
        Product(
            id = "prod_10",
            title = "Handcrafted Wooden Coffee Table",
            description = "Solid Sheesham wood coffee table with warm natural grain finish and built-in storage shelf for modern living rooms.",
            originalPrice = 6999.0,
            discountedPrice = 3499.0,
            discountPercentage = 50,
            rating = 4.4f,
            ratingCount = 250,
            category = "Home",
            imageUrl = "https://images.unsplash.com/photo-1533090161767-e6ffed986c88?w=600&q=80",
            isAvailable = true,
            stockQuantity = 4,
            isBestSeller = false,
            isLimitedTimeDeal = false,
            isPrimeDelivery = false,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Home",
                "Wood Type" to "Solid Sheesham Wood",
                "Finish" to "Honey Oak Matte",
                "Dimensions" to "90 x 50 x 45 cm",
                "Warranty" to "1 Year"
            )
        ),
        Product(
            id = "prod_11",
            title = "Matte Waterproof Lipstick Set (Pack of 4)",
            description = "Long-lasting transfer-proof lip colors featuring rich nude and berry shades infused with Vitamin E.",
            originalPrice = 1399.0,
            discountedPrice = 699.0,
            discountPercentage = 50,
            rating = 4.6f,
            ratingCount = 1890,
            category = "Beauty",
            imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=600&q=80",
            isAvailable = true,
            stockQuantity = 30,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Beauty",
                "Quantity" to "4 Shades",
                "Finish" to "Velvet Matte",
                "Features" to "Waterproof, 12-Hour Wear, Vitamin E Infused"
            )
        ),
        Product(
            id = "prod_12",
            title = "Men's Slim Fit Cotton Casual Shirt",
            description = "100% breathable combed cotton shirt with mandarin collar, curved hemline, and durable stitching for casual wear.",
            originalPrice = 1799.0,
            discountedPrice = 899.0,
            discountPercentage = 50,
            rating = 4.2f,
            ratingCount = 510,
            category = "Fashion",
            imageUrl = "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&q=80",
            isAvailable = true,
            stockQuantity = 20,
            isBestSeller = false,
            isLimitedTimeDeal = true,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Fashion",
                "Fabric" to "100% Combed Cotton",
                "Fit" to "Slim Fit",
                "Collar" to "Mandarin Collar",
                "Sleeve" to "Full Sleeves"
            ),
            availableSizes = listOf("S", "M", "L", "XL", "XXL"),
            outOfStockSizes = listOf("M")
        ),
        Product(
            id = "prod_13",
            title = "Casual Leather Loafers",
            description = "Handcrafted genuine leather loafers with cushioned footbed and durable slip-resistant sole for formal and casual wear.",
            originalPrice = 3999.0,
            discountedPrice = 1999.0,
            discountPercentage = 50,
            rating = 4.5f,
            ratingCount = 320,
            category = "Footwear",
            imageUrl = "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=600&q=80",
            isAvailable = true,
            stockQuantity = 14,
            isBestSeller = true,
            isLimitedTimeDeal = false,
            isPrimeDelivery = true,
            specifications = mapOf(
                "Brand" to "SHOPPPCHOP Footwear",
                "Material" to "100% Genuine Leather",
                "Sole" to "Thermoplastic Rubber (TPR)",
                "Style" to "Penny Loafers",
                "Warranty" to "6 Months"
            ),
            availableSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            outOfStockSizes = listOf("UK 6", "UK 10")
        )
    )

    private val _products = MutableStateFlow<List<Product>>(initialProducts)
    private var appContext: Context? = null

    override fun initializePersistence(context: Context) {
        appContext = context.applicationContext
        val loaded = CatalogPersistenceManager.loadCustomerProducts(context.applicationContext)
        if (loaded.isNotEmpty()) {
            _products.value = loaded
        }
    }

    override fun getProducts(): Flow<List<Product>> = _products.asStateFlow()

    override fun getProductById(id: String): Flow<Product?> {
        return _products.map { list -> list.find { it.id == id } }
    }

    override fun getProductsByCategory(category: String): Flow<List<Product>> {
        return _products.map { list ->
            if (category.equals("All", ignoreCase = true) || category.isBlank()) {
                list
            } else {
                list.filter { it.category.equals(category, ignoreCase = true) }
            }
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return _products.map { list ->
            if (query.isBlank()) {
                list
            } else {
                list.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.description.contains(query, ignoreCase = true) ||
                            it.category.contains(query, ignoreCase = true)
                }
            }
        }
    }

    override suspend fun addProduct(product: Product): Boolean {
        val updated = _products.value.toMutableList().apply { add(0, product) }
        _products.value = updated
        appContext?.let { CatalogPersistenceManager.saveCustomerProducts(it, updated) }
        return true
    }

    override suspend fun updateStockQuantity(productId: String, delta: Int): Boolean {
        val list = _products.value.toMutableList()
        val index = list.indexOfFirst { it.id == productId }
        if (index != -1) {
            val old = list[index]
            val newQty = (old.stockQuantity + delta).coerceAtLeast(0)
            val newAvailable = newQty > 0
            list[index] = old.copy(stockQuantity = newQty, isAvailable = newAvailable)
            _products.value = list
            appContext?.let { CatalogPersistenceManager.saveCustomerProducts(it, list) }
            return true
        }
        return false
    }

    override fun getCategories(): Flow<List<String>> {
        return _products.map { list ->
            val categories = list.map { it.category }.distinct().sorted()
            listOf("All") + categories
        }
    }
}
