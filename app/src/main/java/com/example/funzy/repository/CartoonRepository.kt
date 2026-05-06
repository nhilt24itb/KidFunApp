package com.example.funzy.repository

import com.example.funzy.model.CartoonVideo

class CartoonRepository(private val api: ApiService) {

    // Lấy danh sách video từ server
    suspend fun getVideos(): Result<List<CartoonVideo>> = runCatching {
        api.getCartoonVideos()
    }

    // Admin thêm video mới
    suspend fun addVideo(title: String, youtubeId: String): Result<ApiResponse> = runCatching {
        api.addCartoonVideo(AddCartoonRequest(title, youtubeId))
    }
    suspend fun deleteVideo(request: DeleteRequest): Result<ApiResponse> = runCatching {
        println("🗑️ Đang gửi yêu cầu xóa ID: $request.id")
        api.deleteVideo((request))
    }
}