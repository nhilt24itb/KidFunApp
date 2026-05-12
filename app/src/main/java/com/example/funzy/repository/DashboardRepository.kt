package com.example.funzy.repository

import com.example.funzy.model.Dashboard

class DashboardRepository(
    private val api: ApiService
) {

    suspend fun getDashboardStats(): Result<Dashboard> = runCatching {
        println("📊 Fetching dashboard stats...")
        val response = api.getDashboardStats()
        if (!response.success) {
            throw Exception(response.message ?: "Lỗi tải dashboard")
        }
        response
    }
}