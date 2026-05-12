package com.example.funzy.repository

class ProfileKidShopRepository(
    private val api: ApiService
) {

    suspend fun getProfile(userId: Int): Result<UserProfile> = runCatching {
        println("📱 Getting profile for userId: $userId")
        val response = api.getProfile(userId)
        if (!response.success) {
            throw Exception(response.message ?: "Lỗi tải profile")
        }
        response.user ?: throw Exception("Không tìm thấy user")
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<ApiResponse> = runCatching {
        println("📱 Updating profile for userId: ${request.userId}")
        api.updateProfile(request)
    }
}