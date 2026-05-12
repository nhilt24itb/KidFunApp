package com.example.funzy.model

import android.os.Parcelable

data class Product(
    var id: Int , // Đảm bảo có giá trị mặc định nếu cần
    val name: String = "",
    val price: String = "",
    val description: String = "",
    val rating: Float = 0f,
    val imageUrl: String = "",
    val category: String = ""
)