package com.example.alabugachat

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.alabugachat.auth.AuthViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val currentUser = authViewModel.currentUser
    val isLoading = authViewModel.isLoading
    val error = authViewModel.errorMessage

    var localStreamingEnabled by remember {
        mutableStateOf(currentUser?.streamingEnabled ?: true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Верхняя панель: стрелка назад + заголовок
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("←")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Личный кабинет",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (currentUser == null) {
            Text("Нет данных о пользователе")
            return
        }

        Text("Имя: ${currentUser.displayName}")
        Text("Email: ${currentUser.email}")

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Потоковое отображение ответа")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = localStreamingEnabled,
                onCheckedChange = { localStreamingEnabled = it },
                enabled = !isLoading
            )
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                authViewModel.updateStreamingEnabled(localStreamingEnabled) {
                    navController.popBackStack() // вернуться в чат после успешного сохранения
                }
            },
            enabled = !isLoading
        ) {
            Text("Сохранить")
        }
    }
}
