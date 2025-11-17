package com.example.alabugachat.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ChatApi {

    @GET("chat/history")
    suspend fun getHistory(
        @Query("user_id") userId: Long,
        @Query("limit") limit: Int = 50
    ): ChatHistoryResponseDto

    @POST("chat/send")
    suspend fun sendMessage(
        @Body body: ChatSendRequestDto
    ): ChatSendResponseDto
}
