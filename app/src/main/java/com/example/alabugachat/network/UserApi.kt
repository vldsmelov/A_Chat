package com.example.alabugachat.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.Path

data class UserSettingsUpdateRequest(
    @SerializedName("streaming_enabled") val streamingEnabled: Boolean,
    @SerializedName("preferred_model") val preferredModel: String
)

interface UserApi {
    @PATCH("users/{userId}/settings")
    suspend fun updateSettings(
        @Path("userId") userId: Long,
        @Body body: UserSettingsUpdateRequest
    ): UserResponse
}
