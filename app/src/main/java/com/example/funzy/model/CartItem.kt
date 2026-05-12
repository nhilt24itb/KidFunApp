package com.example.funzy.model

data class CartItem(
    val userId: Int = 0,
    val productId: Int,
    val name: String = "",
    val price: Int = 0,
    val imageUrl: String = "",
    val quantity: Int = 1
)