package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.CartItem
import com.example.funzy.repository.CartReponsitory
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class cartViewModel : ViewModel() {
    private val repository = CartReponsitory(RetrofitInstance.api)

    private val _orders = MutableStateFlow<List<CartItem>>(emptyList())
    val orders: StateFlow<List<CartItem>> = _orders

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    // ✅ Thêm vào giỏ - truyền userId qua CartItem
    fun addToCart(productId: Int, name: String, price: Int, imageUrl: String, quantity: Int, userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val cartItem = CartItem(
                userId = userId,
                productId = productId,
                name = name,
                price = price,
                imageUrl = imageUrl,
                quantity = quantity
            )
            repository.addCart(cartItem)
                .onSuccess { fetchCart(userId) }
                .onFailure { _errorMessage.value = "Thêm thất bại: ${it.message}" }
            _isLoading.value = false
        }
    }

    // ✅ Lấy giỏ hàng
    fun fetchCart(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getCart(userId)
                .onSuccess { _orders.value = it }
                .onFailure { _errorMessage.value = "Lỗi: ${it.message}" }
            _isLoading.value = false
        }
    }

    // ✅ Xóa 1 sản phẩm
    fun deleteCartItem(productId: Int, userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val cartItem = CartItem(userId = userId, productId = productId)
            repository.deleteCart(cartItem)
                .onSuccess { fetchCart(userId) }
                .onFailure { _errorMessage.value = "Xóa thất bại: ${it.message}" }
            _isLoading.value = false
        }
    }

    // ✅ Cập nhật số lượng
    fun updateQuantity(productId: Int, quantity: Int, userId: Int) {
        viewModelScope.launch {

            val updatedList = _orders.value.map {
                if (it.productId == productId)
                    it.copy(quantity = quantity)
                else it
            }

            // 🔥 update UI ngay lập tức
            _orders.value = updatedList

            val currentItem = updatedList.find { it.productId == productId }

            if (currentItem != null) {
                repository.updateCart(currentItem)
                    .onFailure {
                        _errorMessage.value = "Cập nhật thất bại"
                    }
            }
        }
    }

    // ✅ Xóa toàn bộ giỏ hàng
    fun clearCart(userId: Int) {
        viewModelScope.launch {
            val cartItem = CartItem(userId = userId, productId = 0)
            repository.clearCart(userId)
                .onSuccess { _orders.value = emptyList() }
        }
    }
}