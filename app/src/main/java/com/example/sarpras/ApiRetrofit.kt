package com.example.sarpras.API

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiRetrofit {
    companion object {
        // GANTI URL INI SESUAI DENGAN SERVER ANDA
        const val BASE_URL = "http://192.168.1.5/sarpras_api/"
        const val UPLOADS_URL = BASE_URL + "uploads/"

        // Helper method to get full image URL
        fun getImageUrl(imageFileName: String?): String? {
            return if (imageFileName.isNullOrEmpty()) null else UPLOADS_URL + imageFileName
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Log semua request/response termasuk body
        redactHeader("Authorization") // Jangan log sensitive headers
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val endpoint: ApiService get() = retrofit.create(ApiService::class.java)
}
