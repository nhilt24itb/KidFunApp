package com.example.funzy.model

import com.google.gson.annotations.SerializedName

// Model dùng để hiển thị trong Game (có thuộc tính ẩn/hiện)
data class MemoryCard(
    val id: Int,
    val imageUrl: String,
    val cardName: String,
    var isFlipped: Boolean = false,
    var isMatched: Boolean = false
)

// Model dùng để gửi dữ liệu lên Server
data class MemoryCardRequest(
    @SerializedName("card_name") val card_Name: String,
    @SerializedName("image_url") val image_Url: String
)

// Model dùng để nhận dữ liệu từ Server về
data class MemoryCardResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("card_name") val cardName: String,
    @SerializedName("image_url") val imageUrl: String
)