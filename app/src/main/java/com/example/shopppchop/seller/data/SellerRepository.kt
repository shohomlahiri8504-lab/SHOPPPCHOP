package com.example.shopppchop.seller.data

import android.content.Context
import com.example.shopppchop.data.model.Address
import com.example.shopppchop.data.model.CartItem
import com.example.shopppchop.data.model.Order
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.data.repository.CatalogPersistenceManager
import com.example.shopppchop.data.repository.OrderRepository
import com.example.shopppchop.data.repository.ProductRepository
import com.example.shopppchop.data.repository.RepositoryProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

data class StoreMetrics(
    val totalRevenue: Double,
    val productsListed: Int,
    val activeProducts: Int,
    val ordersPending: Int,
    val averageRating: Float,
    val totalSales: Int
)

interface SellerRepository {
    fun initializePersistence(context: Context) {}
    val sellerOrders: StateFlow<List<Order>>
    fun getSellerProducts(): Flow<List<SellerProduct>>
    fun getSellerProductById(id: String): Flow<SellerProduct?>
    suspend fun addSellerProduct(sellerProduct: SellerProduct): Boolean
    suspend fun updateStockQuantity(productId: String, delta: Int): Boolean
    suspend fun toggleProductStatus(productId: String): Boolean
    suspend fun removeSellerProduct(productId: String): Boolean
    fun getStoreMetrics(): Flow<StoreMetrics>
    suspend fun addOrder(order: Order)
    suspend fun updateOrderStatus(orderId: String, newStatus: String): Boolean
    fun markOrderAsRead(orderId: String)
    fun getUnreadOrdersCount(): Int
}

class SellerRepositoryImpl(
    private val productRepository: ProductRepository = RepositoryProvider.productRepository,
    private val orderRepository: OrderRepository = RepositoryProvider.orderRepository
) : SellerRepository {

    private val initialProducts = listOf(
        SellerProduct(
            id = "prod_1",
            sellerId = "seller_1",
            title = "Wireless Noise Cancelling Headphones",
            description = "Experience immersive sound with active noise cancellation, 30-hour battery life, and ultra-soft memory foam earcups.",
            originalPrice = 7999.0,
            discountedPrice = 3999.0,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&q=80",
            stockQuantity = 25,
            status = "ACTIVE"
        ),
        SellerProduct(
            id = "prod_2",
            sellerId = "seller_1",
            title = "Flagship 5G Smartphone (128GB)",
            description = "Stunning 120Hz AMOLED display, 64MP AI triple camera setup, 5000mAh battery with 67W fast charging capability.",
            originalPrice = 29999.0,
            discountedPrice = 24999.0,
            category = "Electronics",
            imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=600&q=80",
            stockQuantity = 15,
            status = "ACTIVE"
        ),
        SellerProduct(
            id = "prod_3",
            sellerId = "seller_1",
            title = "Designer Anarkali Kurti Set",
            description = "Elegant floral embroidered cotton silk Anarkali kurti paired with matching dupatta and palazzo.",
            originalPrice = 3499.0,
            discountedPrice = 1499.0,
            category = "Fashion",
            imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&q=80",
            stockQuantity = 0,
            status = "OUT_OF_STOCK",
            availableSizes = listOf("S", "M", "L", "XL", "XXL", "Free Size"),
            outOfStockSizes = listOf("XL", "XXL")
        ),
        SellerProduct(
            id = "prod_4",
            sellerId = "seller_1",
            title = "High-Back Ergonomic Office Chair",
            description = "Adjustable lumbar support, breathable mesh backrest, 3D armrests for working comfort.",
            originalPrice = 11999.0,
            discountedPrice = 5999.0,
            category = "Home",
            imageUrl = "https://images.unsplash.com/photo-1580481072645-022f9a6d8310?w=600&q=80",
            stockQuantity = 8,
            status = "ACTIVE"
        ),
        SellerProduct(
            id = "prod_5",
            sellerId = "seller_1",
            title = "Hydrating Vitamin C Face Serum (50ml)",
            description = "Dermatologically tested glowing serum enriched with Hyaluronic Acid and Niacinamide.",
            originalPrice = 899.0,
            discountedPrice = 499.0,
            category = "Beauty",
            imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=600&q=80",
            stockQuantity = 45,
            status = "ACTIVE"
        ),
        SellerProduct(
            id = "prod_6",
            sellerId = "seller_1",
            title = "Lightweight Men's Running Shoes",
            description = "Breathable mesh upper with responsive foam cushioning for maximum comfort.",
            originalPrice = 2599.0,
            discountedPrice = 1299.0,
            category = "Footwear",
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&q=80",
            stockQuantity = 18,
            status = "ACTIVE",
            availableSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            outOfStockSizes = listOf("UK 6", "UK 10")
        ),
        SellerProduct(
            id = "prod_13",
            sellerId = "seller_1",
            title = "Casual Leather Loafers",
            description = "Handcrafted genuine leather loafers with cushioned footbed.",
            originalPrice = 3999.0,
            discountedPrice = 1999.0,
            category = "Footwear",
            imageUrl = "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=600&q=80",
            stockQuantity = 14,
            status = "ACTIVE",
            availableSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            outOfStockSizes = listOf("UK 6", "UK 10")
        )
    )

    private val sampleProduct1 = Product(
        id = "prod_1",
        title = "Wireless Noise Cancelling Headphones",
        description = "Experience immersive sound with active noise cancellation",
        originalPrice = 7999.0,
        discountedPrice = 3999.0,
        discountPercentage = 50,
        rating = 4.6f,
        ratingCount = 1280,
        category = "Electronics",
        imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&q=80",
        isAvailable = true,
        stockQuantity = 25
    )

    private val sampleFashionProduct = Product(
        id = "prod_3",
        title = "Designer Anarkali Kurti Set",
        description = "Elegant floral embroidered cotton silk Anarkali kurti paired with matching dupatta and palazzo.",
        originalPrice = 3499.0,
        discountedPrice = 1499.0,
        discountPercentage = 57,
        rating = 4.4f,
        ratingCount = 890,
        category = "Fashion",
        imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&q=80",
        isAvailable = true,
        stockQuantity = 10,
        availableSizes = listOf("S", "M", "L", "XL", "XXL", "Free Size"),
        outOfStockSizes = listOf("XL", "XXL")
    )

    private val initialSellerOrders = listOf(
        Order(
            id = "ORD-902183A",
            items = listOf(
                CartItem(product = sampleProduct1, quantity = 1),
                CartItem(product = sampleFashionProduct, quantity = 1, selectedSize = "L")
            ),
            subtotal = 5498.0,
            deliveryFee = 0.0,
            discount = 0.0,
            totalAmount = 5498.0,
            address = Address(
                name = "Aarav Mehta",
                phone = "9876543210",
                pincode = "400001",
                addressLine = "Flat 102, Sunshine Apts, Marine Drive",
                city = "Mumbai",
                state = "Maharashtra"
            ),
            status = "Placed",
            timestamp = System.currentTimeMillis() - 3600000,
            isRead = false
        ),
        Order(
            id = "ORD-481920B",
            items = listOf(CartItem(product = sampleProduct1, quantity = 2)),
            subtotal = 7998.0,
            deliveryFee = 0.0,
            discount = 500.0,
            totalAmount = 7498.0,
            address = Address(
                name = "Priya Sharma",
                phone = "9812345678",
                pincode = "560038",
                addressLine = "45 Rose Garden, Indiranagar",
                city = "Bengaluru",
                state = "Karnataka"
            ),
            status = "Processing",
            timestamp = System.currentTimeMillis() - 86400000,
            isRead = true
        )
    )

    private val _sellerProducts = MutableStateFlow<List<SellerProduct>>(initialProducts)
    private val _sellerOrders = MutableStateFlow<List<Order>>(initialSellerOrders)
    private var appContext: Context? = null

    override fun initializePersistence(context: Context) {
        appContext = context.applicationContext
        val loaded = CatalogPersistenceManager.loadSellerProducts(context.applicationContext)
        if (loaded.isNotEmpty()) {
            _sellerProducts.value = loaded
        }
    }

    override val sellerOrders: StateFlow<List<Order>> = _sellerOrders.asStateFlow()

    override fun getSellerProducts(): Flow<List<SellerProduct>> = _sellerProducts.asStateFlow()

    override fun getSellerProductById(id: String): Flow<SellerProduct?> {
        return _sellerProducts.map { list -> list.find { it.id == id } }
    }

    override suspend fun addSellerProduct(sellerProduct: SellerProduct): Boolean {
        val list = _sellerProducts.value.toMutableList()
        list.add(0, sellerProduct)
        _sellerProducts.value = list
        appContext?.let { CatalogPersistenceManager.saveSellerProducts(it, list) }

        val discountPct = if (sellerProduct.originalPrice > 0) {
            (((sellerProduct.originalPrice - sellerProduct.discountedPrice) / sellerProduct.originalPrice) * 100).roundToInt().coerceAtLeast(0)
        } else 0

        val customerProduct = Product(
            id = sellerProduct.id,
            title = sellerProduct.title,
            description = sellerProduct.description,
            originalPrice = sellerProduct.originalPrice,
            discountedPrice = sellerProduct.discountedPrice,
            discountPercentage = discountPct,
            rating = 4.5f,
            ratingCount = 1,
            category = sellerProduct.category,
            imageUrl = sellerProduct.imageUrl,
            isAvailable = sellerProduct.status == "ACTIVE" && sellerProduct.stockQuantity > 0,
            stockQuantity = sellerProduct.stockQuantity,
            availableSizes = sellerProduct.availableSizes,
            outOfStockSizes = sellerProduct.outOfStockSizes
        )
        productRepository.addProduct(customerProduct)
        return true
    }

    override suspend fun updateStockQuantity(productId: String, delta: Int): Boolean {
        val list = _sellerProducts.value.toMutableList()
        val index = list.indexOfFirst { it.id == productId }
        if (index != -1) {
            val old = list[index]
            val newQty = (old.stockQuantity + delta).coerceAtLeast(0)
            val newStatus = if (newQty == 0) "OUT_OF_STOCK" else if (old.status == "OUT_OF_STOCK" && newQty > 0) "ACTIVE" else old.status
            list[index] = old.copy(stockQuantity = newQty, status = newStatus)
            _sellerProducts.value = list
            appContext?.let { CatalogPersistenceManager.saveSellerProducts(it, list) }
            productRepository.updateStockQuantity(productId, delta)
            return true
        }
        return false
    }

    override suspend fun toggleProductStatus(productId: String): Boolean {
        val list = _sellerProducts.value.toMutableList()
        val index = list.indexOfFirst { it.id == productId }
        if (index != -1) {
            val old = list[index]
            val newStatus = if (old.status == "ACTIVE") "OUT_OF_STOCK" else "ACTIVE"
            list[index] = old.copy(status = newStatus)
            _sellerProducts.value = list
            appContext?.let { CatalogPersistenceManager.saveSellerProducts(it, list) }
            return true
        }
        return false
    }

    override suspend fun removeSellerProduct(productId: String): Boolean {
        val list = _sellerProducts.value.toMutableList()
        val removed = list.removeIf { it.id == productId }
        if (removed) {
            _sellerProducts.value = list
            appContext?.let { CatalogPersistenceManager.saveSellerProducts(it, list) }
        }
        return removed
    }

    override fun getStoreMetrics(): Flow<StoreMetrics> {
        return _sellerProducts.map { products ->
            val totalRev = products.sumOf { it.discountedPrice * (5 + (it.title.length % 10)) }
            val active = products.count { it.status == "ACTIVE" && it.stockQuantity > 0 }
            val pendingOrdersCount = _sellerOrders.value.count { it.status == "Placed" || it.status == "Processing" }
            StoreMetrics(
                totalRevenue = totalRev,
                productsListed = products.size,
                activeProducts = active,
                ordersPending = pendingOrdersCount,
                averageRating = 4.8f,
                totalSales = 142 + _sellerOrders.value.size
            )
        }
    }

    override suspend fun addOrder(order: Order) {
        val updated = _sellerOrders.value.toMutableList().apply { add(0, order.copy(isRead = false)) }
        _sellerOrders.value = updated
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: String): Boolean {
        val list = _sellerOrders.value.toMutableList()
        val index = list.indexOfFirst { it.id == orderId }
        if (index != -1) {
            val old = list[index]
            list[index] = old.copy(status = newStatus, isRead = true)
            _sellerOrders.value = list
            orderRepository.updateOrderStatus(orderId, newStatus)
            return true
        }
        return false
    }

    override fun markOrderAsRead(orderId: String) {
        val list = _sellerOrders.value.toMutableList()
        val index = list.indexOfFirst { it.id == orderId }
        if (index != -1 && !list[index].isRead) {
            list[index] = list[index].copy(isRead = true)
            _sellerOrders.value = list
        }
    }

    override fun getUnreadOrdersCount(): Int {
        return _sellerOrders.value.count { !it.isRead }
    }
}

object SellerRepositoryProvider {
    val sellerRepository: SellerRepository by lazy { SellerRepositoryImpl() }
}
