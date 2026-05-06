package com.example.funzy.model

data class CartoonVideo(
    val id: Int,
    val title: String,
    val videoUrl: String, // Đây là YouTube Video ID (ví dụ: dQw4w9WgXcQ)
    val thumbnailUrl: String
)