package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.Address
import com.example.funzy.model.User
import com.example.funzy.repository.ProfileReponsitory
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(

    private val sessionManager: SessionManager
) : ViewModel() {

    private val repository = ProfileReponsitory(RetrofitInstance.api)

    // ✅ Sửa: userId là Int
    private val userId: Int = sessionManager.getUserId()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    init {
        fetchAddresses()
        fetchUser()
        println("🔑 userId từ session: $userId")
    }

    private fun fetchUser() {
        _user.value = sessionManager.getUser()
    }



    // ✅ Sửa: không nhận tham số, dùng userId cố định
    fun fetchAddresses() {
        if (userId == 0) return
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAddress(userId)
                .onSuccess { _addresses.value = it }
                .onFailure { _errorMessage.value = "Lỗi: ${it.message}" }
            _isLoading.value = false
        }
    }

    // ✅ Sửa: đúng logic update
    fun updateAddress(id: Int, fullName: String, phoneNumber: String, location: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val existingAddress = _addresses.value.find { it.id == id }
            if (existingAddress != null) {
                val updatedAddress = existingAddress.copy(
                    fullName = fullName,
                    phoneNumber = phoneNumber,
                    location = location
                )
                repository.updateAddress(updatedAddress)
                    .onSuccess { fetchAddresses() }  // ✅ Gọi fetchAddresses không tham số
                    .onFailure { _errorMessage.value = "Cập nhật thất bại: ${it.message}" }
            }
            _isLoading.value = false
        }
    }

    // ✅ Sửa: bỏ tham số id
    fun addAddress(fullName: String, phone: String, location: String) {
        if (userId == 0) return
        viewModelScope.launch {
            _isLoading.value = true
            val address = Address(
                id = 0,
                userId = userId,  // ✅ Thêm dòng này
                fullName = fullName,
                phoneNumber = phone,
                location = location,
                isDefault = false
            )
            repository.addAddress(address)
                .onSuccess {
                    fetchAddresses()  // ✅ Reload lại danh sách từ server
                }
                .onFailure {
                    _errorMessage.value = "Thêm thất bại: ${it.message}"
                }
            _isLoading.value = false
        }
    }

    // ✅ Sửa: đúng kiểu param
    fun deleteAddress(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val address = Address(id = id)
            repository.deleteAddress(address)
                .onSuccess { fetchAddresses() }
                .onFailure { _errorMessage.value = "Xóa thất bại: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun setDefaultAddress(id: Int) {
        // TODO: Gọi API set default
        _addresses.value = _addresses.value.map {
            it.copy(isDefault = it.id == id)
        }
    }



}