package com.example.alabugachat.network

import com.google.gson.annotations.SerializedName

data class UserCreateRequest(
    val email: String,
    @SerializedName("display_name") val displayName: String,
    val password: String
)

data class UserLoginRequest(
    val email: String,
    val password: String
)

data class UserResponse(
    val id: Long,
    val email: String,
    @SerializedName("display_name") val displayName: String,
    @SerializedName("streaming_enabled") val streamingEnabled: Boolean,
    @SerializedName("preferred_model") val preferredModel: String?
)
