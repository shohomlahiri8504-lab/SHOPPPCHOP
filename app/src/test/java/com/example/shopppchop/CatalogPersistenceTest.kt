package com.example.shopppchop

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.data.repository.CatalogPersistenceManager
import com.example.shopppchop.data.repository.ProductRepositoryImpl
import com.example.shopppchop.seller.data.SellerProduct
import com.example.shopppchop.seller.data.SellerRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeSharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map

    override fun getString(key: String?, defValue: String?): String? {
        return map[key] as? String ?: defValue
    }

    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? {
        @Suppress("UNCHECKED_CAST")
        return map[key] as? MutableSet<String> ?: defValues
    }

    override fun getInt(key: String?, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue

    override fun contains(key: String?): Boolean = map.containsKey(key)

    override fun edit(): SharedPreferences.Editor = FakeEditor()

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    inner class FakeEditor : SharedPreferences.Editor {
        private val tempMap = mutableMapOf<String, Any?>()
        private var clear = false

        override fun putString(key: String?, value: String?): SharedPreferences.Editor {
            key?.let { tempMap[it] = value }
            return this
        }

        override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor {
            key?.let { tempMap[it] = values }
            return this
        }

        override fun putInt(key: String?, value: Int): SharedPreferences.Editor {
            key?.let { tempMap[it] = value }
            return this
        }

        override fun putLong(key: String?, value: Long): SharedPreferences.Editor {
            key?.let { tempMap[it] = value }
            return this
        }

        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor {
            key?.let { tempMap[it] = value }
            return this
        }

        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor {
            key?.let { tempMap[it] = value }
            return this
        }

        override fun remove(key: String?): SharedPreferences.Editor {
            key?.let { tempMap[it] = null }
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            clear = true
            return this
        }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun apply() {
            if (clear) {
                map.clear()
            }
            for ((k, v) in tempMap) {
                if (v == null) map.remove(k) else map[k] = v
            }
        }
    }
}

class FakeContext : ContextWrapper(null) {
    private val prefs = FakeSharedPreferences()
    override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
    override fun getApplicationContext(): Context = this
}

class CatalogPersistenceTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = FakeContext()
    }

    @Test
    fun testCatalogPersistenceManagerSellerProducts() {
        val testSellerProducts = listOf(
            SellerProduct(
                id = "sp_test_1",
                sellerId = "seller_99",
                title = "Persisted Keyboard",
                description = "RGB Keyboard",
                originalPrice = 2999.0,
                discountedPrice = 1999.0,
                category = "Electronics",
                imageUrl = "http://example.com/keyboard.jpg",
                stockQuantity = 10,
                status = "ACTIVE"
            )
        )

        CatalogPersistenceManager.saveSellerProducts(context, testSellerProducts)
        val loadedSellerProducts = CatalogPersistenceManager.loadSellerProducts(context)

        assertEquals(1, loadedSellerProducts.size)
        assertEquals("sp_test_1", loadedSellerProducts.first().id)
        assertEquals("Persisted Keyboard", loadedSellerProducts.first().title)
    }

    @Test
    fun testCatalogPersistenceManagerCustomerProducts() {
        val testCustomerProducts = listOf(
            Product(
                id = "prod_test_1",
                title = "Persisted Monitor",
                description = "4K Display",
                originalPrice = 25000.0,
                discountedPrice = 20000.0,
                discountPercentage = 20,
                rating = 4.8f,
                ratingCount = 50,
                category = "Electronics",
                imageUrl = "http://example.com/monitor.jpg"
            )
        )

        CatalogPersistenceManager.saveCustomerProducts(context, testCustomerProducts)
        val loadedCustomerProducts = CatalogPersistenceManager.loadCustomerProducts(context)

        assertEquals(1, loadedCustomerProducts.size)
        assertEquals("prod_test_1", loadedCustomerProducts.first().id)
        assertEquals("Persisted Monitor", loadedCustomerProducts.first().title)
    }

    @Test
    fun testRepositoryInitializationWithPersistence() = runTest {
        val customerProductRepo = ProductRepositoryImpl()
        val sellerRepo = SellerRepositoryImpl(productRepository = customerProductRepo)

        customerProductRepo.initializePersistence(context)
        sellerRepo.initializePersistence(context)

        // Add seller product with persistence active
        val newSellerProd = SellerProduct(
            id = "sp_test_persist_1",
            sellerId = "seller_1",
            title = "Persisted Seller Item",
            description = "Persistent description",
            originalPrice = 1999.0,
            discountedPrice = 999.0,
            category = "Electronics",
            imageUrl = "http://example.com/item.jpg",
            stockQuantity = 5,
            status = "ACTIVE"
        )

        sellerRepo.addSellerProduct(newSellerProd)

        // Verify loaded directly from manager
        val persistedSeller = CatalogPersistenceManager.loadSellerProducts(context)
        assertTrue(persistedSeller.any { it.id == "sp_test_persist_1" })

        val persistedCustomer = CatalogPersistenceManager.loadCustomerProducts(context)
        assertTrue(persistedCustomer.any { it.id == "sp_test_persist_1" })

        // Create fresh repository instances and initialize from disk
        val freshCustomerRepo = ProductRepositoryImpl()
        val freshSellerRepo = SellerRepositoryImpl(productRepository = freshCustomerRepo)

        freshCustomerRepo.initializePersistence(context)
        freshSellerRepo.initializePersistence(context)

        val freshCustomerList = freshCustomerRepo.getProducts().first()
        val freshSellerList = freshSellerRepo.getSellerProducts().first()

        assertTrue(freshSellerList.any { it.id == "sp_test_persist_1" })
        assertTrue(freshCustomerList.any { it.id == "sp_test_persist_1" })
    }
}
