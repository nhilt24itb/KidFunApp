package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.Rating
import com.example.funzy.repository.RatingRepository
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RatingViewModel : ViewModel() {

    private val repository = RatingRepository(RetrofitInstance.api)

    private val _ratings = MutableStateFlow<List<Rating>>(emptyList())
    val ratings: StateFlow<List<Rating>> = _ratings

    private val _ratingStatus = MutableStateFlow<RatingStatus>(RatingStatus.Initial)
    val ratingStatus: StateFlow<RatingStatus> = _ratingStatus

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    fun submitRating(rating: Rating) {
        viewModelScope.launch {
            _isLoading.value = true
            _ratingStatus.value = RatingStatus.Loading

            repository.addRating(rating)
                .onSuccess { response ->
                    _ratingStatus.value = if (response.success)
                        RatingStatus.Success
                    else
                        RatingStatus.Error(response.message)
                }
                .onFailure {
                    _ratingStatus.value = RatingStatus.Error(it.message ?: "Đánh giá thất bại")
                }

            _isLoading.value = false
        }
    }

    // Trong RatingViewModel.kt
    fun getRatingByProduct(productId: Int, onResult: (List<Rating>) -> Unit) {
        viewModelScope.launch {
            repository.getRatingsByProduct(productId)
                .onSuccess { ratings ->
                    onResult(ratings)
                }
                .onFailure {
                    onResult(emptyList())
                }
        }
    }

    fun checkProductRated(
        userId: Int,
        productId: Int,
        orderId: Int,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            repository.checkProductRated(userId, productId, orderId)
                .onSuccess { response ->
                    onResult(response.rated)  // ✅ dùng rated
                }
                .onFailure {
                    onResult(false)
                }
        }
    }

    fun getRatingByUser(
        userId: Int,
        productId: Int,
        orderId: Int,
        onResult: (Rating?) -> Unit
    ) {
        viewModelScope.launch {
            repository.getRatingByUser(userId, productId, orderId)
                .onSuccess { rating ->
                    onResult(rating)
                }
                .onFailure {
                    onResult(null)
                }
        }
    }

    fun updateRating(rating: Rating) {
        viewModelScope.launch {
            _isLoading.value = true
            _ratingStatus.value = RatingStatus.Loading

            repository.updateRating(rating)
                .onSuccess { response ->
                    _ratingStatus.value = if (response.success)
                        RatingStatus.Success
                    else
                        RatingStatus.Error(response.message)
                }
                .onFailure {
                    _ratingStatus.value = RatingStatus.Error(it.message ?: "Cập nhật thất bại")
                }

            _isLoading.value = false
        }
    }

    fun fetchRatingsByProduct(productId: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getRatingsByProduct(productId)
                .onSuccess { ratings ->
                    _ratings.value = ratings
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Lỗi tải đánh giá"
                }

            _isLoading.value = false
        }
    }

    fun fetchUserName(userId: Int, onResult: (String?) -> Unit) {
        // Lấy từ SessionManager hoặc API
        onResult(null)
    }
}

sealed class RatingStatus {
    object Initial : RatingStatus()
    object Loading : RatingStatus()
    object Success : RatingStatus()
    data class Error(val message: String) : RatingStatus()
}