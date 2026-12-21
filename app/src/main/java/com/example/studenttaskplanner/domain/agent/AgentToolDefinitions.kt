package com.example.studenttaskplanner.domain.agent

import org.json.JSONArray
import org.json.JSONObject

object AgentToolDefinitions {

    fun asJsonArray(): JSONArray = JSONArray().apply {

        // 1. Add a new task
        put(
            function(
                name = "add_task",
                description = """
                    Add a new task to the student's task planner.
                    Only call this when the task title and due date/time
                    are known. The due date/time must be ISO 8601,
                    including a timezone offset.
                """.trimIndent(),
                properties = JSONObject()
                    .put(
                        "title",
                        stringProperty("The task title.")
                    )
                    .put(
                        "course",
                        stringProperty("The course or subject name.")
                    )
                    .put(
                        "description",
                        stringProperty("Additional details about the task.")
                    )
                    .put(
                        "due_date_time",
                        stringProperty(
                            "Due date and time in ISO 8601 format, including timezone offset."
                        )
                    ),
                required = listOf("title", "due_date_time")
            )
        )

        // 2. Complete an existing task
        put(
            function(
                name = "complete_task",
                description = """
                    Mark an existing task as completed.
                    Use the task title to identify it.
                    If multiple tasks match, ask the student to clarify.
                """.trimIndent(),
                properties = JSONObject()
                    .put(
                        "task_title",
                        stringProperty("The exact or distinctive task title.")
                    ),
                required = listOf("task_title")
            )
        )

        // 3. Delete an existing task
        put(
            function(
                name = "delete_task",
                description = """
                    Delete an existing task from the planner.
                    Use the task title to identify it.
                    If multiple tasks match, ask the student to clarify.
                """.trimIndent(),
                properties = JSONObject()
                    .put(
                        "task_title",
                        stringProperty("The exact or distinctive task title.")
                    ),
                required = listOf("task_title")
            )
        )

        // 4. Retrieve pending tasks
        put(
            function(
                name = "get_pending_tasks",
                description = """
                    Retrieve all tasks that have not been completed.
                    This function does not require any parameters.
                """.trimIndent(),
                properties = JSONObject(),
                required = emptyList()
            )
        )
    }

    private fun function(
        name: String,
        description: String,
        properties: JSONObject,
        required: List<String>
    ): JSONObject {

        val parameters = JSONObject()
            .put("type", "object")
            .put("properties", properties)
            .put("required", JSONArray(required))
            .put("additionalProperties", false)

        return JSONObject()
            .put("type", "function")
            .put("name", name)
            .put("description", description)
            .put("parameters", parameters)
    }

    private fun stringProperty(description: String): JSONObject {
        return JSONObject()
            .put("type", "string")
            .put("description", description)
    }
}
