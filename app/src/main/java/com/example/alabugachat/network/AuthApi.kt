package com.example.alabugachat.network

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body body: UserCreateRequest): UserResponse

    @POST("auth/login")
    suspend fun login(@Body body: UserLoginRequest): UserResponse
}
