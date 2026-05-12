package com.example.funzy.repository

import com.example.funzy.model.Order

class OrderRepository(
    private val api: ApiService
) {

    suspend fun createOrder(order: Order) =
        runCatching {
            println("dang tao don hang")
            api.createOrder(order)
        }

    suspend fun getOrdersByUser(userId: Int) =
        runCatching {
            api.getOrdersByUser(userId)
        }

    suspend fun getAllOrders() =
        runCatching {
            api.getAllOrders()
        }

    suspend fun cancelOrder(orderId: Int) =
        runCatching {
            api.cancelOrder(orderId)
        }

    suspend fun updateOrderStatus(
        orderId: Int,
        status: String
    ) = runCatching {
        api.updateOrderStatus(orderId, status)
    }
}