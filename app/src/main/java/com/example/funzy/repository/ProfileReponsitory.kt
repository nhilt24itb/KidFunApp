package com.example.funzy.repository

import com.example.funzy.model.Address
import com.example.funzy.model.CartItem
import com.example.funzy.model.Product

class ProfileReponsitory(private val api: ApiService) {

    suspend fun getAddress(userId: Int): Result<List<Address>> = runCatching {
        println("📦 getAddress - AddressId: $userId")
        api.getAddress(userId)
    }

    suspend fun addAddress(address: Address): Result<ApiResponse> = runCatching {
        println("🛒 addAddress - AddressId:${address.id} - Name:${address.fullName} - Location:${address.location} ")
        val response = api.addAddress(address)
        println("📡 Response: success=${response.success} - ${response.message}")
        response
    }

    suspend fun deleteAddress(address: Address): Result<ApiResponse> = runCatching {
        println("🗑️ deleteAddress - AddressId:${address.id} - Name:${address.fullName} - Location:${address.location}")
        api.deleteAddress(address)
    }

    suspend fun updateAddress(address: Address): Result<ApiResponse> = runCatching {
        println("✏️ updateAddress - AddressId:${address.id} - Name:${address.fullName} - Location:${address.location}")
        api.updateAddress(address)
    }


}