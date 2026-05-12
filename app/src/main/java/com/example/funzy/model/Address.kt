package com.example.funzy.model

data class Address(
    val id: Int = 0,
    val userId: Int = 0,// phải có trường id này
    val fullName: String = "",
    val phoneNumber: String = "",
    val location: String = "",
    val isDefault: Boolean = false
)
