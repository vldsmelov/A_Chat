package com.example.alabugachat.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Long,
    val userId: Long,
    val role: String,   // "user" или "assistant"
    val content: String,
    val createdAt: String,
    val isPending: Boolean = false
)

class ChatViewModel(
    private val repository: ChatRepository = ChatRepository()
) : ViewModel() {

    var messages by mutableStateOf<List<ChatMessage>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadHistory(userId: Long) {
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val dtos = repository.loadHistory(userId)
                messages = dtos.map { dto ->
                    ChatMessage(
                        id = dto.id,
                        userId = dto.userId,
                        role = dto.role,
                        content = dto.content,
                        createdAt = dto.createdAt
                    )
                }
            } catch (e: Exception) {
                errorMessage = e.message ?: "Ошибка загрузки истории"
            } finally {
                isLoading = false
            }
        }
    }

    fun sendMessage(userId: Long, content: String, stream: Boolean) {
        val text = content.trim()
        if (text.isBlank()) return
        if (isLoading) return   // не даём запускать параллельно

        isLoading = true
        errorMessage = null

        // 1. Сообщение пользователя — сразу в UI
        val userMessage = ChatMessage(
            id = System.currentTimeMillis(), // временный ID
            userId = userId,
            role = "user",
            content = text,
            createdAt = "",
            isPending = false
        )

        // 2. Плейсхолдер ответа
        val assistantPlaceholder = ChatMessage(
            id = -System.currentTimeMillis(),
            userId = userId,
            role = "assistant",
            content = "(думаю...)",
            createdAt = "",
            isPending = true
        )

        messages = messages + listOf(userMessage, assistantPlaceholder)

        viewModelScope.launch {
            try {
                if (stream) {
                    // Режим: следим за генерацией
                    repository.sendMessageStreaming(userId, text) { partial ->
                        // Каждое обновление — перерисовываем плейсхолдер
                        messages = messages.map { msg ->
                            if (msg.isPending && msg.role == "assistant") {
                                msg.copy(content = partial)
                            } else msg
                        }
                    }
                    // Когда streaming завершился — снимаем флаг pending
                    messages = messages.map { msg ->
                        if (msg.isPending && msg.role == "assistant") {
                            msg.copy(isPending = false)
                        } else msg
                    }
                } else {
                    // Обычный режим: получаем полный ответ одним куском
                    val assistantDto = repository.sendMessage(userId, text)
                    val assistantFinal = ChatMessage(
                        id = assistantDto.id,
                        userId = assistantDto.userId,
                        role = assistantDto.role,
                        content = assistantDto.content,
                        createdAt = assistantDto.createdAt,
                        isPending = false
                    )

                    messages = messages.map { msg ->
                        if (msg.isPending && msg.role == "assistant") {
                            assistantFinal
                        } else msg
                    }
                }
            } catch (e: Exception) {
                // Ошибка: плейсхолдер превращаем в сообщение об ошибке
                messages = messages.map { msg ->
                    if (msg.isPending && msg.role == "assistant") {
                        msg.copy(
                            content = "Не удалось получить ответ от модели: ${e.message}",
                            isPending = false
                        )
                    } else msg
                }
                errorMessage = e.message ?: "Ошибка отправки сообщения"
            } finally {
                isLoading = false
            }
        }
    }


}
