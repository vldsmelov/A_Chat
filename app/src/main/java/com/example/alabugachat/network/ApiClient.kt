package com.example.alabugachat.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


object ApiClient {

    // ⚠ Для эмулятора: 10.0.2.2 = хост-машина
    // Если будешь запускать на реальном устройстве,
    // поменяй на IP твоего компьютера, например "http://192.168.0.15:8000/"
    private const val BASE_URL = "http://10.0.2.2:8015/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .callTimeout(120, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val chatApi: ChatApi = retrofit.create(ChatApi::class.java)
    val userApi: UserApi = retrofit.create(UserApi::class.java)
    val modelsApi: ModelsApi = retrofit.create(ModelsApi::class.java)

}
