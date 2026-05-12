package com.example.funzy.repository

import com.example.funzy.model.Address
import com.example.funzy.model.CartItem
import com.example.funzy.model.CartoonVideo
import com.example.funzy.model.CountingQuestion
import com.example.funzy.model.Dashboard
import com.example.funzy.model.MemoryCardRequest
import com.example.funzy.model.MemoryCardResponse
import com.example.funzy.model.Order
import com.example.funzy.model.Product
import com.example.funzy.model.Rating


import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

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
        @Field("otp") otp: String,           // đổi từ "token" → "otp"
        @Field("new_password") newPassword: String
    ): ResetPasswordResponse
    // Trong ApiService.kt
    @GET("auther/get_profile.php")
    suspend fun getProfile(
        @Query("userId") userId: Int
    ): GetProfileResponse

    @POST("auther/update_profile.php")
    suspend fun updateProfile(
        @Body profileData: UpdateProfileRequest
    ): ApiResponse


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


    //shop
    @GET("kidshop/get_product.php")
    suspend fun getProduct(): List<Product>
    @POST("kidshop/add_product.php")
    suspend fun addProduct(@Body request: addProductRequest): ApiResponse
    @POST("kidshop/delete_product.php")
    suspend fun  deleteProduct(@Body request: DeleteRequest): ApiResponse
    @POST("kidshop/update_product.php")
    suspend fun  updateProduct(@Body request: updateProductRequest): ApiResponse


    //Order
    @GET("Cart/get_Cart.php")
    suspend fun getCart(@Query("userId") userId: Int): List<CartItem>
    @POST("Cart/add_Cart.php")
    suspend fun addCart(@Body cartItem: CartItem): ApiResponse
    @POST("Cart/delete_Cart.php")
    suspend fun  deleteCart(@Body cartItem: CartItem): ApiResponse
    @POST("Cart/update_Cart.php")
    suspend fun updateCart(@Body cartItem: CartItem): ApiResponse

    @POST("Cart/clear_Cart.php")
    suspend fun clearCart(@Body cartItem: CartItem): ApiResponse  // ← Dùng thẳng CartItem

    //Address
    @GET("Address/get_Address.php")
    suspend fun getAddress(@Query("userId") userId: Int): List<Address>
    @POST("Address/add_Address.php")
    suspend fun addAddress(@Body address: Address): ApiResponse
    @POST("Address/delete_Address.php")
    suspend fun  deleteAddress(@Body address: Address): ApiResponse
    @POST("Address/update_Address.php")
    suspend fun updateAddress(@Body address: Address): ApiResponse


    //danh gia
    @POST("Rating/add_Rating.php")
    suspend fun addRating(
        @Body rating: Rating
    ): ApiResponse

    @POST("Rating/update_Rating.php")
    suspend fun updateRating(
        @Body rating: Rating
    ): ApiResponse

    // ✅ Nên dùng ApiResponse
    @GET("Rating/check_Rating.php")
    suspend fun checkProductRated(
        @Query("userId") userId: Int,
        @Query("productId") productId: Int,
        @Query("orderId") orderId: Int
    ): CheckRatingResponse

    @GET("Rating/get_Rating_By_User.php")
    suspend fun getRatingByUser(
        @Query("userId") userId: Int,
        @Query("productId") productId: Int,
        @Query("orderId") orderId: Int
    ): Rating?

    @GET("Rating/get_Rating_By_Product.php")
    suspend fun getRatingsByProduct(
        @Query("productId") productId: Int
    ): List<Rating>

    // don hang
    @POST("Order/create_Order.php")
    suspend fun createOrder(
        @Body order: Order
    ): ApiResponse

    @GET("Order/get_Order_By_User.php")
    suspend fun getOrdersByUser(
        @Query("userId") userId: Int
    ): List<Order>

    @GET("Order/get_All_Orders.php")
    suspend fun getAllOrders(): List<Order>

    @POST("Order/cancel_Order.php")
    suspend fun cancelOrder(
        @Query("orderId") orderId: Int
    ): ApiResponse

    @POST("Order/update_Order_Status.php")
    suspend fun updateOrderStatus(
        @Query("orderId") orderId: Int,
        @Query("status") status: String
    ): ApiResponse

    //dashboard
    // Trong ApiService.kt
    @GET("dashboard/get_dashboard_stats.php")
    suspend fun getDashboardStats(): Dashboard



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
data class addProductRequest(
    val name: String,
    val price: String,
    val description: String,
    val rating: Float ,
    val imageUrl: String,
    val category: String
)
data class updateProductRequest(
    val id: Int,
    val name: String,
    val price: String,
    val description: String,
    val rating: Float ,
    val imageUrl: String,
    val category: String
)
data class addCartRequest(
    val productId: Int,
    val name: String,
    val price: Int ,
    val imageUrl: String ,
    val quantity: Int = 1
)
data class updateCartRequest(
    val productId: Int,  // ✅ Dùng productId
    val quantity: Int
)
data class CheckRatingResponse(
    val success: Boolean,
    val rated: Boolean
)

data class GetProfileResponse(
    val success: Boolean,
    val user: UserProfile? = null,
    val message: String? = null
)

data class UserProfile(
    val id: Int,
    val parentName: String,
    val childName: String,
    val birthYear: Int,
    val age: Int,
    val avatarUrl: String,
    val email: String,
    val admin: Boolean
)

data class UpdateProfileRequest(
    val userId: Int,
    val parentName: String,
    val childName: String,
    val birthYear: Int,
    val avatarUrl: String
)

