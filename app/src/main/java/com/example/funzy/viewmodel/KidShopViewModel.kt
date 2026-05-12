package com.example.funzy.viewmodel

import com.example.funzy.repository.ApiResponse
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.Category
import com.example.funzy.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import  com.example.funzy.R
import com.example.funzy.repository.DeleteRequest


import com.example.funzy.repository.KidShopReponsitory

import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.repository.addProductRequest
import com.example.funzy.repository.updateProductRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class KidShopViewModel : ViewModel() {
    private val repository = KidShopReponsitory(RetrofitInstance.api)

    private val _parentName = MutableStateFlow("Người dùng") // Giá trị mặc định
    val parentName: StateFlow<String> = _parentName


    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error


    private val _recommendedProducts = MutableStateFlow<List<Product>>(emptyList())
    val recommendedProducts: StateFlow<List<Product>> = _recommendedProducts

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _operationSuccess = MutableSharedFlow<Boolean>()
    val operationSuccess: SharedFlow<Boolean> = _operationSuccess

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _categories.value = listOf(
                Category("Đồ chơi", R.drawable.dochoi),
                Category("Quần áo", R.drawable.quanao),
                Category("Giày dép", R.drawable.giaydep),
                Category("Trang sức", R.drawable.trangsuc)
            )
        }
    }

    fun fetchProduct() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            println("🔄 ==== ĐANG TẢI DANH SÁCH CÂU HỎI ====")

            val result = repository.getProduct()
            result.onSuccess { list ->
                println("✅ Tải thành công: ${list.size} câu hỏi")
                _products.value = list
                          // dùng cho AllProductsScreen
                _recommendedProducts.value = list
            }.onFailure { e ->
                println("❌ Tải thất bại: ${e.message}")
                _error.value = "Lỗi kết nối server: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun uploadAndSave(
        uri: Uri,
        name: String,
        price: String,
        description: String,
        rating: Float,
        category: String,
        context: Context
    ) {
        viewModelScope.launch {
            _isLoading.value = true  // Bắt đầu loading
            _error.value = null

            // Bước 1: Upload ảnh
            val uploadResult = repository.uploadImage(uri)
            uploadResult.onSuccess { imageUrl ->
                // Bước 2: Lưu product (không cần loading tiếp vì nhanh)
                val request = addProductRequest(
                    name = name, price = price, description = description,
                    rating = rating, imageUrl = imageUrl, category = category
                )
                val dbResult = repository.addProduct(request)
                dbResult.onSuccess { response ->
                    if (response.success) {
                        fetchProduct()  // Reload sau khi thêm
                        _operationSuccess.emit(true)
                        _isLoading.value = false  // Tắt loading SAU KHI THÀNH CÔNG
                    } else {
                        _error.value = response.message
                        _isLoading.value = false  // Tắt loading nếu lỗi
                    }
                }.onFailure { e ->
                    _error.value = "Lỗi lưu SQL: ${e.message}"
                    _isLoading.value = false
                }
            }.onFailure { e ->
                _error.value = "Lỗi Cloudinary: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun updateProductLogic(
        product: Product
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            // Tạo request object (sử dụng data class updateProductRequest đã có trong ApiService)
            val request = updateProductRequest(
                id = product.id,              // QUAN TRỌNG: truyền id để server cập nhật đúng record
                name = product.name,
                price = product.price,
                description = product.description,
                rating = product.rating,
                imageUrl = product.imageUrl,
                category = product.category
            )

            // Gọi repository để update
            // Lưu ý: Repository hiện tại của ông đang nhận DeleteRequest cho hàm update,
            // nên cần sửa lại Repository trước (xem bước 2 phía dưới)
            val result = repository.updateProduct(request)

            result.onSuccess { response ->
                if (response.success) {
                    fetchProduct() // Tải lại danh sách sau khi sửa thành công
                    _operationSuccess.emit(true)
                } else {
                    _error.value = response.message
                }
            }.onFailure { e ->
                _error.value = "Lỗi cập nhật: ${e.message}"
            }
            _isLoading.value = false
        }
    }
    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.deleteProduct(DeleteRequest(id))
            result.onSuccess { response ->
                if (response.success) {
                    fetchProduct()
                    _operationSuccess.emit(true)
                } else {
                    _error.value = response.message
                }
            }.onFailure { e ->
                _error.value = "Lỗi xoá sản phẩm: ${e.message}"
            }
            _isLoading.value = false
        }
    }
}

