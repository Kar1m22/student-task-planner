package com.example.studenttaskplanner.core

import com.example.studenttaskplanner.core.tasks.TaskStatus
import com.example.studenttaskplanner.core.tasks.displayName
import com.example.studenttaskplanner.core.tasks.status
import com.example.studenttaskplanner.util.fakeTask
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskStatusTest {

    private val now = 10_000L

    @Test
    fun completedTask_isCompleted() {
        val task = fakeTask(dueAtEpochMillis = now + 1, isCompleted = true)
        assertEquals(TaskStatus.COMPLETED, task.status(now))
    }

    @Test
    fun completedTask_pastDeadline_stillCompleted() {
        val task = fakeTask(dueAtEpochMillis = now - 1, isCompleted = true)
        assertEquals(TaskStatus.COMPLETED, task.status(now))
    }

    @Test
    fun notCompleted_deadlineInFuture_isPending() {
        val task = fakeTask(dueAtEpochMillis = now + 1)
        assertEquals(TaskStatus.PENDING, task.status(now))
    }

    @Test
    fun notCompleted_deadlinePassed_isOverdue() {
        val task = fakeTask(dueAtEpochMillis = now - 1)
        assertEquals(TaskStatus.OVERDUE, task.status(now))
    }

    @Test
    fun notCompleted_deadlineExactlyNow_isStillPending() {
        val task = fakeTask(dueAtEpochMillis = now)
        assertEquals(TaskStatus.PENDING, task.status(now))
    }

    @Test
    fun displayNames_areHumanReadable() {
        assertEquals("Pending", TaskStatus.PENDING.displayName())
        assertEquals("Overdue", TaskStatus.OVERDUE.displayName())
        assertEquals("Completed", TaskStatus.COMPLETED.displayName())
    }
}
