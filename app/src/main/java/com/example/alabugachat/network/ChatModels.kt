package com.example.alabugachat.network

import com.google.gson.annotations.SerializedName

data class MessageDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    val role: String,
    val content: String,
    @SerializedName("created_at") val createdAt: String
)

data class ChatHistoryResponseDto(
    val messages: List<MessageDto>
)

data class ChatSendRequestDto(
    @SerializedName("user_id") val userId: Long,
    val content: String
)

data class ChatSendResponseDto(
    @SerializedName("user_message") val userMessage: MessageDto,
    @SerializedName("assistant_message") val assistantMessage: MessageDto
)
