package com.example.funzy.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.api.ApiResponse
import com.example.funzy.model.CountingQuestion
import com.example.funzy.repository.CountingQuestionRequest
import com.example.funzy.repository.CountingRepository
import com.example.funzy.repository.DeleteRequest
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch



class CountingViewModel : ViewModel() {

    // Khởi tạo Repository (Truyền API vào)
    private val repository = CountingRepository(RetrofitInstance.api)

    private val _questions = MutableStateFlow<List<CountingQuestion>>(emptyList())
    val questions: StateFlow<List<CountingQuestion>> = _questions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Luồng sự kiện thông báo thành công (để đóng màn hình Activity/Compose)
    private val _operationSuccess = MutableSharedFlow<Boolean>()
    val operationSuccess: SharedFlow<Boolean> = _operationSuccess

    init {
        fetchQuestions()
    }

    fun fetchQuestions() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            println("🔄 ==== ĐANG TẢI DANH SÁCH CÂU HỎI ====")

            val result = repository.getQuestions()
            result.onSuccess { list ->
                println("✅ Tải thành công: ${list.size} câu hỏi")
                _questions.value = list
            }.onFailure { e ->
                println("❌ Tải thất bại: ${e.message}")
                _error.value = "Lỗi kết nối server: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    // Hàm upload và lưu theo style "OrderManager" xịn
    fun uploadAndSave(uri: Uri, questionText: String, answerText: String, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val uploadResult = repository.uploadImage(uri)

            uploadResult.onSuccess { imageUrl ->
                // BƯỚC 2: TẠO ĐỐI TƯỢNG REQUEST TRƯỚC KHI GỬI
                val request = CountingQuestionRequest(
                    question = questionText,
                    answer = answerText,
                    imageUrl = imageUrl
                )

                // TRUYỀN ĐỐI TƯỢNG REQUEST VÀO REPOSITORY
                val dbResult = repository.addQuestion(request)

                dbResult.onSuccess { response ->
                    if (response.success) {
                        fetchQuestions()
                        _operationSuccess.emit(true)
                    } else {
                        _error.value = response.message
                    }
                }.onFailure { e ->
                    _error.value = "Lỗi lưu SQL: ${e.message}"
                }

            }.onFailure { e ->
                _error.value = "Lỗi Cloudinary: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun deleteQuestion(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            // TẠO ĐỐI TƯỢNG DELETE REQUEST
            val request = DeleteRequest(id = id)

            val result = repository.deleteQuestion(request)
            result.onSuccess { response ->
                if (response.success) {
                    fetchQuestions()
                } else {
                    _error.value = response.message
                }
            }.onFailure { e ->
                _error.value = "Lỗi khi xóa: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}