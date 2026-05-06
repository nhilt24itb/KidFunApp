package com.example.funzy.repository

import com.example.funzy.model.User
import com.example.funzy.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class AuthRepository(
    private val sessionManager: SessionManager
) {

    private val api = RetrofitInstance.api

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.login(email, password)

                if (response.success && response.token != null) {
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    val age = currentYear - (response.birth_year ?: 0)

                    val user = User(
                        age = age.toLong(),
                        birthYear = (response.birth_year ?: 0).toLong(),
                        childName = response.child_name ?: "",
                        email = response.email ?: email,
                        admin = response.is_admin == 1,
                        parentName = response.parent_name ?: "",
                        avatarUrl = response.avatar_url ?: ""
                    )

                    sessionManager.saveSession(response.token, user)
                    Result.success(response)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun register(
        email: String,
        password: String,
        parentName: String,
        childName: String,
        birthYear: Int
    ): Result<RegisterResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.register(email, password, parentName, childName, birthYear)

                if (response.success) {
                    Result.success(response)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun forgotPassword(email: String): Result<ForgotPasswordResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.forgotPassword(email)

                if (response.success) {
                    Result.success(response)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun resetPassword(email: String, token: String, newPassword: String): Result<ResetPasswordResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.resetPassword(email, token, newPassword)

                if (response.success) {
                    Result.success(response)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun isAdmin(): Boolean = sessionManager.isAdmin()

    fun getCurrentUser(): User? = sessionManager.getUser()
}