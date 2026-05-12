package com.example.funzy.repository

import com.example.funzy.model.CartItem

class CartReponsitory(private val api: ApiService) {

    suspend fun getCart(userId: Int): Result<List<CartItem>> = runCatching {
        println("📦 getCart - userId: $userId")
        api.getCart(userId)
    }

    suspend fun addCart(cartItem: CartItem): Result<ApiResponse> = runCatching {
        println("🛒 addCart - userId:${cartItem.userId} - productId:${cartItem.productId} - name:${cartItem.name} - qty:${cartItem.quantity}")
        val response = api.addCart(cartItem)
        println("📡 Response: success=${response.success} - ${response.message}")
        response
    }

    suspend fun deleteCart(cartItem: CartItem): Result<ApiResponse> = runCatching {
        println("🗑️ deleteCart - userId:${cartItem.userId} - productId:${cartItem.productId}")
        api.deleteCart(cartItem)
    }

    suspend fun updateCart(cartItem: CartItem): Result<ApiResponse> = runCatching {
        println("✏️ updateCart - userId:${cartItem.userId} - productId:${cartItem.productId} - newQty:${cartItem.quantity}")
        api.updateCart(cartItem)
    }

    suspend fun clearCart(userId: Int): Result<ApiResponse> = runCatching {
        println("🧹 clearCart - userId: $userId")
        api.clearCart(CartItem(userId = userId, productId = 0))
    }
}