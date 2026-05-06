package com.example.funzy.repository

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.funzy.model.MemoryCardResponse
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import com.example.funzy.model.MemoryCardRequest

class MemoryRepository(private val api: ApiService) {

    // 1. Upload ảnh lên Cloudinary dùng Coroutine
    suspend fun uploadImage(uri: Uri): Result<String> = suspendCoroutine { cont ->
        MediaManager.get().upload(uri).callback(object : UploadCallback {
            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val secureUrl = resultData?.get("secure_url") as? String
                if (secureUrl != null) {
                    cont.resume(Result.success(secureUrl))
                } else {
                    cont.resume(Result.failure(Exception("URL Cloudinary null")))
                }
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                cont.resume(Result.failure(Exception(error?.description ?: "Lỗi upload")))
            }

            override fun onStart(requestId: String?) {}
            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
            override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
        }).dispatch()
    }

    // 2. Lấy danh sách thẻ bài
    suspend fun getCards(): Result<List<MemoryCardResponse>> = runCatching {
        api.getMemoryCards()
    }

    // 3. Thêm thẻ bài
    suspend fun addCard(name: String, url: String): Result<ApiResponse> = runCatching {
        api.addMemoryCard(MemoryCardRequest(name, url))
    }

    // 4. Xóa thẻ bài
    suspend fun deleteCard(id: Int): Result<ApiResponse> = runCatching {
        // Đảm bảo trong ApiService đã có hàm deleteMemoryCard
        api.deleteMemoryCard(DeleteRequest(id))
    }
}