package com.example.funzy.repository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Trỏ về thư mục gốc của API thay vì trỏ thẳng vào auther
    private const val BASE_URL = "http://10.60.21.253/kidfun_api/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}