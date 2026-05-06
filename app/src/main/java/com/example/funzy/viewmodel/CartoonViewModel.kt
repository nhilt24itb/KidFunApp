package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.Log.e
import com.example.funzy.model.CartoonVideo
import com.example.funzy.repository.CartoonRepository
import com.example.funzy.repository.DeleteRequest
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartoonViewModel : ViewModel() {
    private val repository = CartoonRepository(RetrofitInstance.api)

    private val _videos = MutableStateFlow<List<CartoonVideo>>(emptyList())
    val videos: StateFlow<List<CartoonVideo>> = _videos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    // Hàm lấy danh sách video
    fun fetchCartoonVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getVideos()
                .onSuccess { list ->
                    _videos.value = list
                    _errorMessage.value = ""
                }
                .onFailure { error ->
                    _errorMessage.value = "Lỗi kết nối: ${error.message}"
                }
            _isLoading.value = false
        }
    }

    // Hàm dành cho Admin thêm video
    fun addVideo(title: String, youtubeId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addVideo(title, youtubeId)
                .onSuccess {
                    // Thêm xong thì làm mới danh sách luôn
                    fetchCartoonVideos()
                }
                .onFailure { error ->
                    _errorMessage.value = "Không thể thêm video: ${error.message}"
                }
            _isLoading.value = false
        }
    }
    fun deleteVideo(id: Int){
        viewModelScope.launch { // chay bat dong bo khong lam lag ui
            _isLoading.value= true
            val request= DeleteRequest(id=id)
            val result=repository.deleteVideo(request)
            result.onSuccess { response ->
                if (response.success){
                    fetchCartoonVideos()
                }else{
                    _errorMessage.value=response.message
                }
            }.onFailure { e ->
                _errorMessage.value="Lỗi khi xóa: ${e.message}"
            }
            _isLoading.value= false

        }
    }
}