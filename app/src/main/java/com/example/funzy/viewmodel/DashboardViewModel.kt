package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.Order

import com.example.funzy.repository.DashboardRepository
import com.example.funzy.repository.KidShopReponsitory
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val repository = DashboardRepository(RetrofitInstance.api)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage
    private val _totalOrders = MutableStateFlow(0)
    val totalOrders: StateFlow<Int> = _totalOrders
    private val _totalRevenue = MutableStateFlow(0)
    val totalRevenue: StateFlow<Int> = _totalRevenue
    private val _totalProductsSold = MutableStateFlow(0)
    val totalProductsSold: StateFlow<Int> = _totalProductsSold

    private val _totalUsers = MutableStateFlow(0)
    val totalUsers: StateFlow<Int> = _totalUsers

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    init {
        fetchDashboard()
    }

    private fun fetchDashboard() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getDashboardStats()
                .onSuccess { response ->
                    println("📊 Dashboard data loaded successfully")
                    _totalOrders.value = response.totalOrders
                    _totalRevenue.value = response.totalRevenue
                    _totalProductsSold.value = response.totalProductsSold
                    _totalUsers.value = response.totalUsers
                    _orders.value = response.orders
                }.onFailure { e ->
                    println("📊 Dashboard error: ${e.message}")
                    _errorMessage.value = e.message ?: "Lỗi tải dashboard"
                }

            _isLoading.value = false
        }
    }
}