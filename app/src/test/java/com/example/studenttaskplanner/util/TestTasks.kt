package com.example.studenttaskplanner.util

import com.example.studenttaskplanner.data.local.TaskEntity

/** Small factory so every test builds tasks the same way. */
fun fakeTask(
    id: Long = 1L,
    title: String = "Task $id",
    course: String = "OS",
    description: String = "",
    dueAtEpochMillis: Long = 1_000_000L,
    isCompleted: Boolean = false
) = TaskEntity(
    id = id,
    title = title,
    course = course,
    description = description,
    dueAtEpochMillis = dueAtEpochMillis,
    isCompleted = isCompleted
)
