package com.example.alabugachat.chat

import com.example.alabugachat.network.ApiClient
import com.example.alabugachat.network.ChatSendRequestDto
import com.example.alabugachat.network.MessageDto

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val STREAM_BASE_URL = "http://10.0.2.2:8015/" // как в ApiClient

private val streamingClient: OkHttpClient = OkHttpClient.Builder()
    .callTimeout(0, TimeUnit.MILLISECONDS)   // без общего таймаута
    .readTimeout(0, TimeUnit.MILLISECONDS)   // ждём сколько нужно
    .build()


class ChatRepository(
    private val api: com.example.alabugachat.network.ChatApi = ApiClient.chatApi
) {

    suspend fun loadHistory(userId: Long, limit: Int = 50): List<MessageDto> {
        val response = api.getHistory(userId = userId, limit = limit)
        return response.messages
    }

    suspend fun sendMessage(userId: Long, content: String): MessageDto {
        val body = ChatSendRequestDto(userId = userId, content = content)
        val response = api.sendMessage(body)
        // Возвращаем сразу две записи: пользователь и ассистент
        return response.assistantMessage
    }

    suspend fun sendMessageStreaming(
        userId: Long,
        content: String,
        onPartial: (String) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            val json = JSONObject().apply {
                put("user_id", userId)
                put("content", content)
            }.toString()

            val body = json.toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(STREAM_BASE_URL + "chat/send_stream")
                .post(body)
                .build()

            streamingClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Streaming HTTP ${response.code}")
                }

                val source = response.body?.source() ?: return@use

                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    if (line.isBlank()) continue

                    val obj = JSONObject(line)
                    when (obj.optString("type")) {
                        "delta" -> {
                            val partial = obj.optString("content")
                            onPartial(partial)
                        }
                        "done" -> {
                            val final = obj.optString("content")
                            onPartial(final)   // финальный вызов
                            break
                        }
                        "error" -> {
                            val detail = obj.optString("detail")
                            throw IOException("Streaming error: $detail")
                        }
                    }
                }
            }
        }
    }

}
