package com.example.funzy.model

data class GameInfo(
    val id: String,          // Định danh duy nhất (vd: "counting")
    val name: String,        // Tên hiển thị (vd: "Bé Tập Đếm")
    val iconRes: Int,        // Hình ảnh icon trong drawable
    val activityClass: Class<*> // Activity sẽ mở khi nhấn vào
)