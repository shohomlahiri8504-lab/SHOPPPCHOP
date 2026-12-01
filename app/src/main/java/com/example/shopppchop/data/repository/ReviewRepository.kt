package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.Review
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface ReviewRepository {
    val reviews: StateFlow<List<Review>>
    suspend fun addReview(review: Review)
    fun getReviewsForProduct(productId: String): List<Review>
    fun getReviewForOrder(orderId: String, productId: String): Review?
}

class ReviewRepositoryImpl : ReviewRepository {

    private val initialReviews = listOf(
        Review(
            id = "REV-101",
            productId = "prod_1",
            orderId = "ORD-1234",
            rating = 5,
            comment = "Absolute premium quality! Super fast Prime delivery.",
            userName = "Rahul Sharma",
            timestamp = System.currentTimeMillis() - 86400000L * 2
        ),
        Review(
            id = "REV-102",
            productId = "prod_2",
            orderId = "ORD-5678",
            rating = 4,
            comment = "Very comfortable fit and nice fabric. Highly recommended.",
            userName = "Priya Mehta",
            timestamp = System.currentTimeMillis() - 86400000L * 5
        )
    )

    private val _reviews = MutableStateFlow<List<Review>>(initialReviews)
    override val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    override suspend fun addReview(review: Review) {
        val updated = listOf(review) + _reviews.value
        _reviews.value = updated
    }

    override fun getReviewsForProduct(productId: String): List<Review> {
        return _reviews.value.filter { it.productId == productId }
    }

    override fun getReviewForOrder(orderId: String, productId: String): Review? {
        return _reviews.value.find { it.orderId == orderId && it.productId == productId }
    }
}
