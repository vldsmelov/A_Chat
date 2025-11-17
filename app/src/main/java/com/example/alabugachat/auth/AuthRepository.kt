package com.example.alabugachat.auth

import com.example.alabugachat.network.ApiClient
import com.example.alabugachat.network.UserCreateRequest
import com.example.alabugachat.network.UserLoginRequest
import com.example.alabugachat.network.UserResponse

class AuthRepository(
    private val api: com.example.alabugachat.network.AuthApi = ApiClient.authApi
) {

    suspend fun register(email: String, name: String, password: String): UserResponse {
        val body = UserCreateRequest(
            email = email,
            displayName = name,
            password = password
        )
        return api.register(body)
    }

    suspend fun login(email: String, password: String): UserResponse {
        val body = UserLoginRequest(
            email = email,
            password = password
        )
        return api.login(body)
    }
}
