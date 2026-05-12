package com.example.funzy.model


data class Dashboard(
    val success: Boolean,
    val totalOrders: Int,
    val totalRevenue: Int,
    val totalProductsSold: Int,
    val totalUsers: Int,
    val orders: List<Order>,
    val message: String? = null
)