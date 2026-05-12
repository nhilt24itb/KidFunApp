package com.example.funzy.model

data class Rating(
    val id: Int = 0,
    val productId: Int = 0,
    val userId: Int = 0,
    val orderId: Int = 0,  // ✅ Int
    val rating: Int = 0,
    val comment: String = "",
    val date: String = "",
    val userName: String = ""
)