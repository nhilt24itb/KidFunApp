package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.Order
import com.example.funzy.repository.OrderRepository
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {

    private val repository = OrderRepository(RetrofitInstance.api)

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin

    // =========================
    // LẤY ĐƠN HÀNG
    // =========================
    fun fetchOrders(userId: Int, isAdmin: Boolean) {

        _isAdmin.value = isAdmin

        viewModelScope.launch {

            _isLoading.value = true

            val result = if (isAdmin) {
                repository.getAllOrders()
            } else {
                repository.getOrdersByUser(userId)
            }

            result
                .onSuccess {
                    _orders.value = it
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Lỗi tải đơn hàng"
                }

            _isLoading.value = false
        }
    }

    // =========================
    // TẠO ĐƠN HÀNG
    // =========================
    fun createOrder(order: Order) {

        viewModelScope.launch {

            _isLoading.value = true

            repository.createOrder(order)
                .onSuccess {

                    fetchOrders(
                        userId = order.userId,
                        isAdmin = _isAdmin.value
                    )
                }
                .onFailure {
                    _errorMessage.value =
                        it.message ?: "Tạo đơn thất bại"
                }

            _isLoading.value = false
        }
    }

    // =========================
    // HUỶ ĐƠN
    // =========================
    fun cancelOrder(orderId: Int, userId: Int) {

        viewModelScope.launch {

            _isLoading.value = true

            repository.cancelOrder(orderId)
                .onSuccess {
                    fetchOrders(userId, _isAdmin.value)
                }
                .onFailure {
                    _errorMessage.value =
                        it.message ?: "Huỷ đơn thất bại"
                }

            _isLoading.value = false
        }
    }

    // =========================
    // CẬP NHẬT TRẠNG THÁI
    // =========================
    fun updateOrderStatus(
        orderId: Int,
        newStatus: String,
        userId: Int
    ) {

        viewModelScope.launch {

            _isLoading.value = true

            repository.updateOrderStatus(
                orderId,
                newStatus
            )
                .onSuccess {
                    fetchOrders(userId, _isAdmin.value)
                }
                .onFailure {
                    _errorMessage.value =
                        it.message ?: "Cập nhật thất bại"
                }

            _isLoading.value = false
        }
    }
}