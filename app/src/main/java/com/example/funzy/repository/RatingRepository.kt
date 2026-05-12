package com.example.funzy.repository

import com.example.funzy.model.Rating

class RatingRepository(
    private val api: ApiService
) {

    suspend fun addRating(rating: Rating) = runCatching {
        api.addRating(rating)
    }

    suspend fun updateRating(rating: Rating) = runCatching {
        api.updateRating(rating)
    }

    suspend fun checkProductRated(
        userId: Int,
        productId: Int,
        orderId: Int
    ) = runCatching {
        api.checkProductRated(userId, productId, orderId)
    }

    suspend fun getRatingByUser(
        userId: Int,
        productId: Int,
        orderId: Int
    ) = runCatching {
        api.getRatingByUser(userId, productId, orderId)
    }

    suspend fun getRatingsByProduct(
        productId: Int
    ) = runCatching {
        api.getRatingsByProduct(productId)
    }
}