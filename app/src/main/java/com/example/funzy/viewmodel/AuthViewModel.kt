package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.User
import com.example.funzy.repository.AuthRepository
import com.example.funzy.utils.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val sessionManager: SessionManager  // 👈 Nhận sessionManager từ bên ngoài
) : ViewModel() {

    // 👈 Tạo repository với sessionManager đã có
    private val repository = AuthRepository(sessionManager)

    // ========== Login States ==========
    private val _loginSuccess = MutableSharedFlow<Boolean>()
    val loginSuccess: SharedFlow<Boolean> = _loginSuccess

    private val _loginMessage = MutableStateFlow<String?>(null)
    val loginMessage: StateFlow<String?> = _loginMessage

    // ========== Register States ==========
    private val _registerSuccess = MutableSharedFlow<Boolean>()
    val registerSuccess: SharedFlow<Boolean> = _registerSuccess

    private val _registerMessage = MutableStateFlow<String?>(null)
    val registerMessage: StateFlow<String?> = _registerMessage

    // ========== Forgot Password States ==========
    private val _forgotSuccess = MutableSharedFlow<Boolean>()
    val forgotSuccess: SharedFlow<Boolean> = _forgotSuccess

    private val _forgotMessage = MutableStateFlow<String?>(null)
    val forgotMessage: StateFlow<String?> = _forgotMessage

    // ========== Reset Password States ==========
    private val _resetSuccess = MutableSharedFlow<Boolean>()
    val resetSuccess: SharedFlow<Boolean> = _resetSuccess

    private val _resetMessage = MutableStateFlow<String?>(null)
    val resetMessage: StateFlow<String?> = _resetMessage

    // ========== Loading & Error ==========
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // ========== User Session ==========
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin

    init {
        // Khôi phục session khi khởi tạo ViewModel
        _isLoggedIn.value = repository.isLoggedIn()
        _isAdmin.value = repository.isAdmin()
        _currentUser.value = repository.getCurrentUser()
    }

    // ========== Login ==========
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            println("🔐 LOGIN - BẮT ĐẦU: $email")

            val result = repository.login(email, password)

            result.onSuccess { response ->
                println("✅ LOGIN THÀNH CÔNG: ${response.message}")
                _loginMessage.value = response.message
                _loginSuccess.emit(true)
                // Cập nhật session state
                _isLoggedIn.value = true
                _isAdmin.value = repository.isAdmin()
                _currentUser.value = repository.getCurrentUser()
            }.onFailure { exception ->
                println("❌ LOGIN THẤT BẠI: ${exception.message}")
                _error.value = exception.message
                _loginSuccess.emit(false)
            }

            _isLoading.value = false
        }
    }

    // ========== Register ==========
    fun register(email: String, password: String, parentName: String, childName: String, birthYear: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            println("📝 REGISTER - BẮT ĐẦU: $email")

            val result = repository.register(email, password, parentName, childName, birthYear)

            result.onSuccess { response ->
                println("✅ REGISTER THÀNH CÔNG: ${response.message}")
                _registerMessage.value = response.message
                _registerSuccess.emit(true)
            }.onFailure { exception ->
                println("❌ REGISTER THẤT BẠI: ${exception.message}")
                _error.value = exception.message
                _registerSuccess.emit(false)
            }

            _isLoading.value = false
        }
    }

    // ========== Forgot Password ==========
    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            println("📧 FORGOT PASSWORD - BẮT ĐẦU: $email")

            val result = repository.forgotPassword(email)

            result.onSuccess { response ->
                println("✅ FORGOT PASSWORD THÀNH CÔNG: ${response.message}")
                _forgotMessage.value = response.message
                _forgotSuccess.emit(true)
            }.onFailure { exception ->
                println("❌ FORGOT PASSWORD THẤT BẠI: ${exception.message}")
                _error.value = exception.message
                _forgotSuccess.emit(false)
            }

            _isLoading.value = false
        }
    }

    // ========== Reset Password ==========
    fun resetPassword(email: String, token: String, newPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            println("🔑 RESET PASSWORD - BẮT ĐẦU: $email")

            val result = repository.resetPassword(email, token, newPassword)

            result.onSuccess { response ->
                println("✅ RESET PASSWORD THÀNH CÔNG: ${response.message}")
                _resetMessage.value = response.message
                _resetSuccess.emit(true)
            }.onFailure { exception ->
                println("❌ RESET PASSWORD THẤT BẠI: ${exception.message}")
                _error.value = exception.message
                _resetSuccess.emit(false)
            }

            _isLoading.value = false
        }
    }

    // ========== Logout ==========
    fun logout() {
        repository.logout()
        _isLoggedIn.value = false
        _isAdmin.value = false
        _currentUser.value = null
        println("👋 LOGOUT - Đã đăng xuất")
    }

    // ========== Clear States ==========
    fun clearError() {
        _error.value = null
    }

    fun clearLoginMessage() {
        _loginMessage.value = null
    }

    fun clearRegisterMessage() {
        _registerMessage.value = null
    }

    fun clearForgotMessage() {
        _forgotMessage.value = null
    }

    fun clearResetMessage() {
        _resetMessage.value = null
    }
    // Trong AuthViewModel.kt
    fun refreshUser() {
        _currentUser.value = repository.getCurrentUser()
        _isLoggedIn.value = repository.isLoggedIn()
        _isAdmin.value = repository.isAdmin()
    }
}