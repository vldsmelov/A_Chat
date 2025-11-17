package com.example.alabugachat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.alabugachat.auth.AuthViewModel
import com.example.alabugachat.network.ApiClient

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

    var localModel by remember {
        mutableStateOf(currentUser?.preferredModel ?: "")
    }

    var availableModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelsError by remember { mutableStateOf<String?>(null) }
    var modelsLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        modelsLoading = true
        modelsError = null
        try {
            val resp = ApiClient.modelsApi.getModels()
            availableModels = resp.models

            if (localModel.isBlank() && availableModels.isNotEmpty()) {
                localModel = availableModels.first()
            }
        } catch (e: Exception) {
            modelsError = e.message ?: "Не удалось загрузить список моделей"
        } finally {
            modelsLoading = false
        }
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

        Spacer(modifier = Modifier.height(24.dp))

        Text("Модель по умолчанию")
        Spacer(Modifier.height(8.dp))

        when {
            modelsLoading -> {
                CircularProgressIndicator()
            }

            modelsError != null -> {
                Text(
                    text = modelsError!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            availableModels.isEmpty() -> {
                Text(
                    text = "Нет доступных моделей",
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                Column {
                    availableModels.forEach { modelName ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = (localModel == modelName),
                                onClick = { localModel = modelName }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = modelName)
                        }
                    }
                }
            }
        }


        if (modelsError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = modelsError!!, color = MaterialTheme.colorScheme.error)
        }


        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                authViewModel.updateSettings(
                    streamingEnabled = localStreamingEnabled,
                    preferredModel = localModel.ifBlank { availableModels.firstOrNull() ?: "" }
                ) {
                    navController.popBackStack()
                }
            },
            enabled = !isLoading && localModel.isNotBlank()
        ) {
            Text("Сохранить")
        }
    }
}
