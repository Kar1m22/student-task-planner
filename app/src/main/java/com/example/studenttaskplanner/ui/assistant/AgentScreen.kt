package com.example.studenttaskplanner.ui.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AgentScreen(
    onNavigateBack: () -> Unit
) {
    val application = LocalContext.current.applicationContext
            as com.example.studenttaskplanner.PlannerApplication

    val viewModel: AgentViewModel = viewModel(
        factory = AgentViewModel.provideFactory(application)
    )

    val uiState by viewModel.uiState.collectAsState()

    var message by remember { mutableStateOf("") }
    var lastSentMessage by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "AI Assistant",
                    style = MaterialTheme.typography.headlineSmall
                )

                TextButton(onClick = onNavigateBack) {
                    Text("Back")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Conversation area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Hello! I'm your study assistant. " +
                            "I can help you manage your tasks.",
                    style = MaterialTheme.typography.bodyLarge
                )

                if (lastSentMessage.isNotBlank()) {
                    Text(
                        text = "You: $lastSentMessage",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if (uiState.isLoading) {
                    CircularProgressIndicator()
                    Text("Assistant is thinking...")
                }

                if (uiState.response.isNotBlank()) {
                    Text(
                        text = "Assistant: ${uiState.response}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                uiState.error?.let { errorMessage ->
                    Text(
                        text = "Error: $errorMessage",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Message input
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ask your assistant...") },
                enabled = !uiState.isLoading,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Send button
            Button(
                onClick = {
                    lastSentMessage = message.trim()
                    viewModel.sendMessage(message)
                    message = ""
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = message.isNotBlank() && !uiState.isLoading
            ) {
                Text("Send")
            }
        }
    }
}
