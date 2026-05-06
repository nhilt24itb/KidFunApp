package com.example.funzy.repository

import com.example.funzy.model.CartoonVideo
import com.example.funzy.model.CountingQuestion
import com.example.funzy.model.MemoryCardRequest
import com.example.funzy.model.MemoryCardResponse


import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    // ========== CÁC FILE TRONG THƯ MỤC 'auther/' ==========

    @FormUrlEncoded
    @POST("auther/login.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): LoginResponse

    @FormUrlEncoded
    @POST("auther/register.php")
    suspend fun register(
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("parent_name") parentName: String,
        @Field("child_name") childName: String,
        @Field("birth_year") birthYear: Int
    ): RegisterResponse

    @FormUrlEncoded
    @POST("auther/forgot_password.php")
    suspend fun forgotPassword(
        @Field("email") email: String
    ): ForgotPasswordResponse

    @FormUrlEncoded
    @POST("auther/reset_password.php")
    suspend fun resetPassword(
        @Field("email") email: String,
        @Field("token") token: String,
        @Field("new_password") newPassword: String
    ): ResetPasswordResponse


    // ========== CÁC FILE TRONG THƯ MỤC 'learning/' ==========

    @GET("learning/get_counting_questions.php")
    suspend fun getCountingQuestions(): List<CountingQuestion>

    // Thêm câu hỏi mới - Gửi nguyên một Object dưới dạng JSON
    @POST("learning/add_question.php")
    suspend fun addQuestion(@Body question: CountingQuestionRequest): ApiResponse

    // Xóa câu hỏi - Dùng một request object để chứa ID
    @POST("learning/delete_question.php")
    suspend fun deleteQuestion(@Body request: DeleteRequest): ApiResponse


    @GET("learning/get_memory_cards.php")
    suspend fun getMemoryCards(): List<MemoryCardResponse>

    @POST("learning/add_memory_card.php")
    suspend fun addMemoryCard(@Body request: MemoryCardRequest): ApiResponse
    @POST("learning/delete_memory_card.php")
    suspend fun deleteMemoryCard(@Body request: DeleteRequest): ApiResponse



    // Trong interface ApiService
    //Cartoon
    @GET("cartoon/get_cartoon_videos.php")
    suspend fun getCartoonVideos(): List<CartoonVideo>
    @POST("cartoon/add_cartoon_video.php")
    suspend fun addCartoonVideo(@Body request: AddCartoonRequest): ApiResponse
    @POST("cartoon/delete_video.php")
    suspend fun  deleteVideo(@Body request: DeleteRequest): ApiResponse
}

// Các lớp chứa dữ liệu (Data Classes) giúp code minh bạch
data class CountingQuestionRequest(
    val question: String,
    val answer: String,
    val imageUrl: String
)

data class DeleteRequest(
    val id: Int
)

data class ApiResponse(
    val success: Boolean,
    val message: String
)

// ========== RESPONSE MODELS ==========

data class CommonResponse(val success: Boolean, val message: String)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val user_id: Int? = null,
    val email: String? = null,
    val parent_name: String? = null,
    val child_name: String? = null,
    val birth_year: Int? = null,
    val avatar_url: String? = null,
    val is_admin: Int? = null
)

data class RegisterResponse(val success: Boolean, val message: String)
data class ForgotPasswordResponse(val success: Boolean, val message: String)
data class ResetPasswordResponse(val success: Boolean, val message: String)

data class AddCartoonRequest(
    val title: String,
    val youtube_id: String // Đảm bảo tên biến khớp chính xác với key trong PHP
)
