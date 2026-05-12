package com.example.funzy.repository

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.funzy.model.CartoonVideo
import com.example.funzy.model.Product
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class KidShopReponsitory(private val api: ApiService) {
    suspend fun uploadImage(uri: Uri): Result<String> = suspendCoroutine { continuation ->
        println("☁️ Đang upload ảnh lên Cloudinary...")

        MediaManager.get().upload(uri).callback(object : UploadCallback {
            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val url = resultData?.get("secure_url") as? String
                if (url != null) {
                    println("✅ Upload Cloudinary thành công: $url")
                    continuation.resume(Result.success(url))
                } else {
                    continuation.resume(Result.failure(Exception("URL trả về từ Cloudinary bị trống")))
                }
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                val errorMsg = error?.description ?: "Lỗi Cloudinary không xác định"
                println("❌ Upload Cloudinary thất bại: $errorMsg")
                continuation.resume(Result.failure(Exception(errorMsg)))
            }

            override fun onStart(requestId: String?) {}
            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
            override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
        }).dispatch()
    }
    suspend fun addProduct(request: addProductRequest): Result<ApiResponse> = runCatching {
        println("📡Đang gửi dữ liệu lưu vào MySQL: $request")
        api.addProduct(request)
    }
    suspend fun getProduct(): Result<List<Product>> = runCatching {
        api.getProduct()
    }
    suspend fun deleteProduct(request: DeleteRequest): Result<ApiResponse> = runCatching {
        println("🗑️ Đang gửi yêu cầu xóa ID: $request.id")
        api.deleteProduct(request)
    }
    suspend fun updateProduct(request: updateProductRequest): Result<ApiResponse> = runCatching {
        println("🗑Đang update: $request.id")
        api.updateProduct(request)
    }
}