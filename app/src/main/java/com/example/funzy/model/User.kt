package com.example.funzy.model

data class User(
    val age: Long = 0,
    val birthYear: Long = 0,
    val childName: String = "",
    val email: String = "",
    val admin: Boolean = false,
    val parentName: String = "",
    val avatarUrl: String = ""  // nếu có ảnh lưu URL
)
