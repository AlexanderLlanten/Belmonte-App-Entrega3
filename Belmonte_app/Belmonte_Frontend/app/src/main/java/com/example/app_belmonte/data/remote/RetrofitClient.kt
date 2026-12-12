package com.example.app_belmonte.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Volatile var token: String? = null
        private set

    fun actualizarToken(value: String?) { token = value }

    private val http by lazy {
        OkHttpClient.Builder().addInterceptor { chain ->
            val original = chain.request()
            val jwt = token
            val request = if (!jwt.isNullOrBlank() && !original.url.encodedPath.startsWith("/api/auth/")) {
                original.newBuilder().header("Authorization", "Bearer $jwt").build()
            } else original
            chain.proceed(request)
        }.build()
    }

    val api: BelmonteApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BelmonteApi::class.java)
    }
}
