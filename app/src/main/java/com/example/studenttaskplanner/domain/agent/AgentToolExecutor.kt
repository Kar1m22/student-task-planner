
package com.example.studenttaskplanner.domain.agent

import com.example.studenttaskplanner.data.local.TaskEntity
import com.example.studenttaskplanner.data.repository.TaskRepository
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.time.OffsetDateTime

class AgentToolExecutor(
    private val taskRepository: TaskRepository
) {

    suspend fun execute(
        functionName: String,
        arguments: JSONObject
    ): JSONObject {

        return try {
            when (functionName) {

                "add_task" -> addTask(arguments)

                "complete_task" -> completeTask(arguments)

                "delete_task" -> deleteTask(arguments)

                "get_pending_tasks" -> getPendingTasks()

                else -> result(
                    success = false,
                    message = "Unknown tool: $functionName"
                )
            }
        } catch (exception: Exception) {
            result(
                success = false,
                message = exception.message ?: "An unexpected error occurred."
            )
        }
    }

    // 1. Add a new task
    private suspend fun addTask(
        arguments: JSONObject
    ): JSONObject {

        val title = arguments.optString("title").trim()

        if (title.isBlank()) {
            return result(false, "Task title is required.")
        }

        val dueDateTime = arguments.optString("due_date_time").trim()

        if (dueDateTime.isBlank()) {
            return result(false, "Task due date and time are required.")
        }

        val dueAtEpochMillis = try {
            OffsetDateTime.parse(dueDateTime)
                .toInstant()
                .toEpochMilli()
        } catch (exception: Exception) {
            return result(
                false,
                "Invalid due date/time. Use ISO 8601 with a timezone offset."
            )
        }

        val task = TaskEntity(
            title = title,
            course = arguments.optString("course"),
            description = arguments.optString("description"),
            dueAtEpochMillis = dueAtEpochMillis,
            isCompleted = false
        )

        val newTaskId = taskRepository.addTask(task)

        return result(
            success = true,
            message = "Task '$title' was added successfully.",
            data = JSONObject().put("task_id", newTaskId)
        )
    }

    // 2. Complete an existing task
    private suspend fun completeTask(
        arguments: JSONObject
    ): JSONObject {

        val taskTitle = arguments.optString("task_title").trim()

        if (taskTitle.isBlank()) {
            return result(false, "Task title is required.")
        }

        val matchingTask = findMatchingTask(taskTitle)
            ?: return result(
                false,
                "No task matching '$taskTitle' was found."
            )

        if (matchingTask.isCompleted) {
            return result(
                true,
                "Task '${matchingTask.title}' is already completed."
            )
        }

        taskRepository.setTaskCompleted(
            taskId = matchingTask.id,
            isCompleted = true
        )

        return result(
            true,
            "Task '${matchingTask.title}' was marked as completed."
        )
    }

    // 3. Delete an existing task
    private suspend fun deleteTask(
        arguments: JSONObject
    ): JSONObject {

        val taskTitle = arguments.optString("task_title").trim()

        if (taskTitle.isBlank()) {
            return result(false, "Task title is required.")
        }

        val matchingTask = findMatchingTask(taskTitle)
            ?: return result(
                false,
                "No task matching '$taskTitle' was found."
            )

        taskRepository.deleteTask(matchingTask)

        return result(
            true,
            "Task '${matchingTask.title}' was deleted successfully."
        )
    }

    // 4. Retrieve all pending tasks
    private suspend fun getPendingTasks(): JSONObject {

        val pendingTasks = taskRepository.observeTasks()
            .first()
            .filter { !it.isCompleted }

        val tasksArray = org.json.JSONArray()

        pendingTasks.forEach { task ->
            tasksArray.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("course", task.course)
                    .put("description", task.description)
                    .put("due_at_epoch_millis", task.dueAtEpochMillis)
            )
        }

        return result(
            success = true,
            message = "Retrieved ${pendingTasks.size} pending task(s).",
            data = JSONObject().put("tasks", tasksArray)
        )
    }

    // Find a task safely using its title
    private suspend fun findMatchingTask(
        requestedTitle: String
    ): TaskEntity? {

        val tasks = taskRepository.observeTasks().first()

        val normalizedTitle = requestedTitle.trim()
            .lowercase()

        val exactMatches = tasks.filter {
            it.title.trim().lowercase() == normalizedTitle
        }

        if (exactMatches.size == 1) {
            return exactMatches.first()
        }

        if (exactMatches.size > 1) {
            throw IllegalArgumentException(
                "Multiple tasks have the exact title '$requestedTitle'. Please clarify."
            )
        }

        val partialMatches = tasks.filter {
            it.title.lowercase().contains(normalizedTitle)
        }

        return when (partialMatches.size) {
            0 -> null

            1 -> partialMatches.first()

            else -> throw IllegalArgumentException(
                "Multiple tasks match '$requestedTitle': " +
                        partialMatches.joinToString { it.title } +
                        ". Please clarify which task you mean."
            )
        }
    }

    // Standard response format for all tools
    private fun result(
        success: Boolean,
        message: String,
        data: JSONObject = JSONObject()
    ): JSONObject {

        return JSONObject()
            .put("success", success)
            .put("message", message)
            .put("data", data)
    }
}
