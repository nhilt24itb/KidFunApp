package com.example.funzy

import android.app.Application
import com.cloudinary.android.MediaManager

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Cấu hình Cloudinary
        val config = mapOf(
            "cloud_name" to "dw04yhrvy",
            "api_key" to "174599722114314",
            "api_secret" to "IASMQkV__87BBqNsS5uQH8x7Hko"
        )
        MediaManager.init(this, config)
    }
}