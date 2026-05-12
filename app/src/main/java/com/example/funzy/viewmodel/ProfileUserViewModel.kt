package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.UpdateProfileRequest
import com.example.funzy.repository.UserProfile
import com.example.funzy.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileUserViewModel(
    private val sessionManager: SessionManager,
    private val repository: ProfileKidShopRepository  // ✅ Nhận repository, không tự tạo api
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    fun fetchUserProfile(userId: Int) {
        if (userId == 0) return
        viewModelScope.launch {
            _isLoading.value = true
            println("📱 Fetching profile for userId: $userId")

            // ✅ Gọi qua repository thay vì api trực tiếp
            repository.getProfile(userId)
                .onSuccess { profile ->
                    _userProfile.value = profile
                }
                .onFailure { error ->
                    _errorMessage.value = error.message ?: "Lỗi tải profile"
                }

            _isLoading.value = false
        }
    }

    fun updateUserProfile(request: UpdateProfileRequest, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true

            // ✅ Gọi qua repository
            repository.updateProfile(request)
                .onSuccess { response ->
                    onResult(response.success)
                    if (response.success) {
                        // Cập nhật lại session local
                        sessionManager.getUser()?.let { user ->
                            val updatedUser = user.copy(
                                parentName = request.parentName,
                                childName = request.childName,
                                birthYear = request.birthYear.toLong(),
                                avatarUrl = request.avatarUrl
                            )
                            sessionManager.saveSession(sessionManager.getToken() ?: "", updatedUser)
                        }
                        // Refresh profile từ server
                        fetchUserProfile(request.userId)
                    }
                }
                .onFailure { error ->
                    _errorMessage.value = error.message ?: "Lỗi cập nhật profile"  // ✅ Fix nullable
                    onResult(false)
                }

            _isLoading.value = false
        }
    }
}