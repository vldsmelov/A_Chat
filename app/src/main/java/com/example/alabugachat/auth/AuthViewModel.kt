package com.example.alabugachat.auth

import retrofit2.HttpException
import com.google.gson.Gson
import com.example.alabugachat.network.ErrorResponse
import java.io.IOException

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alabugachat.network.UserResponse
import kotlinx.coroutines.launch

private fun extractErrorMessage(e: Throwable, defaultMessage: String): String {
    return when (e) {
        is HttpException -> {
            val errorBody = e.response()?.errorBody()?.string()
            val serverMessage = try {
                if (!errorBody.isNullOrBlank()) {
                    val parsed = Gson().fromJson(errorBody, ErrorResponse::class.java)
                    parsed?.detail
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }

            serverMessage ?: when (e.code()) {
                400 -> "Ошибка в запросе (400)"
                401 -> "Ошибка авторизации (401)"
                else -> "Ошибка сервера (${e.code()})"
            }
        }
        is IOException -> {
            "Проблема с сетью. Проверьте подключение к интернету."
        }
        else -> {
            e.message ?: defaultMessage
        }
    }
}


class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun register(
        email: String,
        name: String,
        password: String,
        onSuccess: (UserResponse) -> Unit
    ) {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val user = repository.register(email, name, password)
                onSuccess(user)
            } catch (e: Exception) {
                errorMessage = extractErrorMessage(e, "Ошибка регистрации")
            } finally {
                isLoading = false
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (UserResponse) -> Unit
    ) {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val user = repository.login(email, password)
                onSuccess(user)
            } catch (e: Exception) {
                errorMessage = extractErrorMessage(e, "Ошибка входа")
            } finally {
                isLoading = false
            }
        }
    }
}
