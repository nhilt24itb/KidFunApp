package com.example.funzy.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class KidShopViewModel : ViewModel(){
    private val _parentName = MutableStateFlow("Người dùng") // Giá trị mặc định
    val parentName: StateFlow<String> = _parentName


    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin
}