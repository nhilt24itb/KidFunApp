package com.example.funzy.repository

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.funzy.repository.ApiResponse

import com.example.funzy.model.CountingQuestion

import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class CountingRepository(private val api: ApiService) {

    /**
     * Bước 1: Upload ảnh lên Cloudinary
     * Chuyển đổi Callback của Cloudinary thành Suspend Function để dùng với Coroutines
     */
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

    /**
     * Bước 2: Lưu thông tin câu hỏi vào MySQL qua API
     * Sử dụng runCatching để bắt các lỗi kết nối (Timeout, 404, 500...)
     */
    suspend fun addQuestion(request: CountingQuestionRequest): Result<ApiResponse> = runCatching {
        println("📡Đang gửi dữ liệu lưu vào MySQL: $request")
        api.addQuestion(request)
    }

    /**
     * Lấy danh sách câu hỏi từ Server
     */
    suspend fun getQuestions(): Result<List<CountingQuestion>> = runCatching {
        println("📡 Đang tải danh sách câu hỏi từ Server...")
        api.getCountingQuestions()
    }

    /**
     * Xóa câu hỏi theo ID
     */
    suspend fun deleteQuestion(request: DeleteRequest): Result<ApiResponse> = runCatching {
        println("🗑️ Đang gửi yêu cầu xóa ID: $request.id")
        api.deleteQuestion(request)
    }
}