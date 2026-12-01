package com.example.shopppchop.data.repository

import android.content.Context
import com.example.shopppchop.data.model.Product
import com.example.shopppchop.seller.data.SellerProduct
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CatalogPersistenceManager {
    private const val PREF_NAME = "shopppchop_catalog_persistence"
    private const val KEY_SELLER_PRODUCTS = "seller_products"
    private const val KEY_CUSTOMER_PRODUCTS = "customer_products"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val sellerProductListType by lazy {
        Types.newParameterizedType(List::class.java, SellerProduct::class.java)
    }

    private val sellerProductAdapter: JsonAdapter<List<SellerProduct>> by lazy {
        moshi.adapter(sellerProductListType)
    }

    private val customerProductListType by lazy {
        Types.newParameterizedType(List::class.java, Product::class.java)
    }

    private val customerProductAdapter: JsonAdapter<List<Product>> by lazy {
        moshi.adapter(customerProductListType)
    }

    fun saveSellerProducts(context: Context, products: List<SellerProduct>) {
        try {
            val json = sellerProductAdapter.toJson(products)
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SELLER_PRODUCTS, json)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadSellerProducts(context: Context): List<SellerProduct> {
        return try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_SELLER_PRODUCTS, null) ?: return emptyList()
            sellerProductAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun saveCustomerProducts(context: Context, products: List<Product>) {
        try {
            val json = customerProductAdapter.toJson(products)
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CUSTOMER_PRODUCTS, json)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadCustomerProducts(context: Context): List<Product> {
        return try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val json = prefs.getString(KEY_CUSTOMER_PRODUCTS, null) ?: return emptyList()
            customerProductAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
