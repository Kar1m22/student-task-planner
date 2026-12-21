package com.example.studenttaskplanner.ui.assistant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studenttaskplanner.PlannerApplication
import com.example.studenttaskplanner.data.remote.GeminiApiClient
import com.example.studenttaskplanner.data.repository.TaskRepository
import com.example.studenttaskplanner.domain.agent.AgentToolDefinitions
import com.example.studenttaskplanner.domain.agent.AgentToolExecutor
import com.example.studenttaskplanner.ui.tasklist.TaskListViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class AgentUiState(
    val isLoading: Boolean = false,
    val response: String = "",
    val error: String? = null
)

class AgentViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        (application as PlannerApplication).taskRepository

    private val geminiApiClient = GeminiApiClient()

    private val toolExecutor =
        AgentToolExecutor(repository)

    private val _uiState = MutableStateFlow(AgentUiState())
    val uiState: StateFlow<AgentUiState> = _uiState.asStateFlow()

    // Keeps the conversation context between messages.
    private var previousInteractionId: String? = null

    fun sendMessage(message: String) {

        if (message.isBlank() || _uiState.value.isLoading) {
            return
        }

        viewModelScope.launch {

            _uiState.value = AgentUiState(isLoading = true)

            try {
                val response = runAgent(message.trim())

                _uiState.value = AgentUiState(
                    isLoading = false,
                    response = response
                )

            } catch (exception: Exception) {

                _uiState.value = AgentUiState(
                    isLoading = false,
                    error = exception.message
                        ?: "Something went wrong."
                )
            }
        }
    }

    private suspend fun runAgent(
        message: String
    ): String {

        // First request: send the student's message to Gemini.
        val requestBody = JSONObject()
            .put("model", GeminiApiClient.MODEL)
            .put(
                "input",
                """
                ${getCurrentDateTimeContext()}
                 Student's message:
                 $message
                """.trimIndent()
            )

            .put("tools", AgentToolDefinitions.asJsonArray())

        previousInteractionId?.let {
            requestBody.put("previous_interaction_id", it)
        }

        var interaction =
            geminiApiClient.createInteraction(requestBody)

        // Allow up to five rounds of tool execution.
        repeat(5) {

            val interactionId =
                interaction.optString("id")

            if (interactionId.isNotBlank()) {
                previousInteractionId = interactionId
            }

            val steps = interaction.optJSONArray("steps")
                ?: JSONArray()

            val functionResults = JSONArray()

            // Look for function calls requested by Gemini.
            for (index in 0 until steps.length()) {

                val step = steps.optJSONObject(index)
                    ?: continue

                if (step.optString("type") != "function_call") {
                    continue
                }

                val functionName = step.optString("name")
                val callId = step.optString("id")
                val arguments = step.optJSONObject("arguments")
                    ?: JSONObject()

                // Execute the requested function inside our app.
                val toolResult = toolExecutor.execute(
                    functionName = functionName,
                    arguments = arguments
                )

                // Prepare the result in Gemini's required format.
                functionResults.put(
                    JSONObject()
                        .put("type", "function_result")
                        .put("name", functionName)
                        .put("call_id", callId)
                        .put(
                            "result",
                            JSONArray().put(
                                JSONObject()
                                    .put("type", "text")
                                    .put("text", toolResult.toString())
                            )
                        )
                )
            }

            // No function calls means Gemini has finished responding.
            if (functionResults.length() == 0) {
                return extractResponseText(interaction)
            }

            // Send the executed function results back to Gemini.
            val continuationRequest = JSONObject()
                .put("model", GeminiApiClient.MODEL)
                .put("previous_interaction_id", previousInteractionId)
                .put("input", functionResults)
                .put("tools", AgentToolDefinitions.asJsonArray())

            interaction =
                geminiApiClient.createInteraction(continuationRequest)
        }

        return extractResponseText(interaction).ifBlank {
            "I completed the available tool operations, but could not generate a final response."
        }
    }

    private fun extractResponseText(
        interaction: JSONObject
    ): String {

        val steps = interaction.optJSONArray("steps")
            ?: return interaction.optString("output_text")

        val response = StringBuilder()

        for (index in 0 until steps.length()) {

            val step = steps.optJSONObject(index)
                ?: continue

            if (step.optString("type") != "model_output") {
                continue
            }

            val content = step.optJSONArray("content")
                ?: continue

            for (contentIndex in 0 until content.length()) {

                val item = content.optJSONObject(contentIndex)
                    ?: continue

                if (item.optString("type") == "text") {
                    response.append(item.optString("text"))
                }
            }
        }

        return response.toString().ifBlank {
            interaction.optString("output_text")
        }
    }

    private fun getCurrentDateTimeContext(): String {
        val currentDateTime = ZonedDateTime.now(ZoneId.systemDefault())

        val formattedDateTime = currentDateTime.format(
            DateTimeFormatter.ISO_OFFSET_DATE_TIME
        )

        val timeZone = ZoneId.systemDefault().id

        return """
        Current date and time: $formattedDateTime
        Timezone: $timeZone

        Date and time instructions:
        - Use this date and time as the reference for today.
        - Interpret today, tomorrow, and next week relative to this date.
        - When creating tasks, convert the requested due date and time
          into ISO 8601 format with the correct timezone offset.
        - Preserve the exact time requested by the user.
        - Do not guess or invent a different date or time.
    """.trimIndent()
    }

    companion object {
        fun provideFactory(
            application: Application
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AgentViewModel(application)
            }
        }
    }
}
