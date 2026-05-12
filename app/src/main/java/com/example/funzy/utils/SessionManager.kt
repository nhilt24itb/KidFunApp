package com.example.funzy.utils



import android.content.Context
import android.content.SharedPreferences
import com.example.funzy.model.User
import com.google.gson.Gson

class SessionManager private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("kidfun_prefs", Context.MODE_PRIVATE)

    companion object {
        @Volatile
        private var instance: SessionManager? = null

        fun getInstance(context: Context? = null): SessionManager {
            return instance ?: synchronized(this) {
                val ctx = context ?: throw IllegalStateException("Context required for first initialization")
                instance ?: SessionManager(ctx.applicationContext).also { instance = it }
            }
        }
    }

    private val KEY_TOKEN = "auth_token"
    private val KEY_USER = "current_user"
    private val KEY_IS_LOGGED_IN = "is_logged_in"

    fun saveSession(token: String, user: User) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_USER, Gson().toJson(user))
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUser(): User? {
        val userJson = prefs.getString(KEY_USER, null) ?: return null
        return Gson().fromJson(userJson, User::class.java)
    }
    fun getUserId(): Int {
        return getUser()?.id ?: 0
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun isAdmin(): Boolean = getUser()?.admin ?: false

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}