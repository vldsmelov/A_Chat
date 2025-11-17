package com.example.alabugachat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.alabugachat.auth.AuthViewModel
import com.example.alabugachat.chat.ChatMessage
import com.example.alabugachat.chat.ChatViewModel

import kotlinx.coroutines.delay


@Composable
fun ChatScreen(
    userId: Long,
    navController: NavController,
    authViewModel: AuthViewModel,
    viewModel: ChatViewModel = viewModel()
) {
    val currentUser = authViewModel.currentUser
    val streamingEnabled = currentUser?.streamingEnabled ?: true
    val userName = currentUser?.displayName ?: "Пользователь"

    val messages = viewModel.messages
    val isLoading = viewModel.isLoading
    val error = viewModel.errorMessage

    var inputText by remember { mutableStateOf("") }
    var typingEffectEnabled by rememberSaveable { mutableStateOf(true) }


    // Загружаем историю один раз при заходе на экран
    LaunchedEffect(userId) {
        viewModel.loadHistory(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Чат: $userName",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start
            )

            TextButton(onClick = { navController.navigate("settings") }) {
                Text("⚙") // простая шестерёнка символом
            }
        }

        Divider()

        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                modifier = Modifier.padding(8.dp)
            )
        }

        val listState = rememberLazyListState()

        // Берём ссылку на последнее сообщение (по времени)
        val lastMessage = messages.lastOrNull()

        // Автоскролл – всегда к НОВОМУ последнему сообщению
        LaunchedEffect(lastMessage) {
            if (lastMessage != null && messages.isNotEmpty()) {
                // В reverseLayout = true индекс 0 – это НИЗ списка (последнее сообщение)
                listState.animateScrollToItem(0)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                state = listState,
                reverseLayout = true   // ← ключевая настройка
            ) {
                // Рисуем сообщения в обратном порядке:
                // последний по времени будет индексом 0 и окажется внизу
                items(messages.asReversed()) { msg ->
                    ChatMessageItem(msg = msg, currentUserId = userId)
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            if (isLoading && messages.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Divider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Введите сообщение") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    val text = inputText.trim()
                    if (text.isNotEmpty()) {
                        viewModel.sendMessage(
                            userId = userId,
                            content = text,
                            stream = streamingEnabled
                        )
                        inputText = ""
                    }
                },
                enabled = !isLoading
            ) {
                Text("Отпр.")
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    msg: ChatMessage,
    currentUserId: Long
) {
    val isUser = msg.role == "user"
    val bubbleColor = if (isUser) Color(0xFFD1E7FF) else Color(0xFFE9ECEF)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    color = bubbleColor,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(8.dp)
        ) {
            Text(
                text = if (isUser) "Вы" else "Модель",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
            Text(
                text = msg.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (msg.isPending) Color.Gray else Color.Unspecified
            )
        }
    }
}

