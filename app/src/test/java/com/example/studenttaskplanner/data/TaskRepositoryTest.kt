package com.example.studenttaskplanner.data

import com.example.studenttaskplanner.data.local.TaskDao
import com.example.studenttaskplanner.data.repository.TaskRepository
import com.example.studenttaskplanner.util.fakeTask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

/** TaskDao is mocked, so no real database is needed. */
class TaskRepositoryTest {

    private lateinit var dao: TaskDao
    private lateinit var repository: TaskRepository

    @Before
    fun setUp() {
        dao = mock()
        repository = TaskRepository(dao)
    }

    @Test
    fun observeTasks_returnsDaoTasks() = runTest {
        val tasks = listOf(fakeTask(1), fakeTask(2))
        whenever(dao.observeTasks()).thenReturn(flowOf(tasks))

        assertEquals(tasks, repository.observeTasks().first())
    }

    @Test
    fun observeTaskById_returnsMatchingTask() = runTest {
        val task = fakeTask(7)
        whenever(dao.observeTaskById(7L)).thenReturn(flowOf(task))

        assertEquals(task, repository.observeTaskById(7L).first())
    }

    @Test
    fun observeTaskById_missingTask_emitsNull() = runTest {
        whenever(dao.observeTaskById(99L)).thenReturn(flowOf(null))

        assertEquals(null, repository.observeTaskById(99L).first())
    }

    @Test
    fun addTask_insertsAndReturnsGeneratedId() = runTest {
        val task = fakeTask(0)
        whenever(dao.insertTask(any())).thenReturn(42L)

        val id = repository.addTask(task)

        assertEquals(42L, id)
        verify(dao).insertTask(task)
    }

    @Test
    fun updateTask_delegatesToDao() = runTest {
        val task = fakeTask(3, title = "Edited")

        repository.updateTask(task)

        verify(dao).updateTask(task)
    }

    @Test
    fun deleteTask_delegatesToDao() = runTest {
        val task = fakeTask(4)

        repository.deleteTask(task)

        verify(dao).deleteTask(task)
    }

    @Test
    fun setTaskCompleted_updatesCompletionOnly() = runTest {
        repository.setTaskCompleted(taskId = 5L, isCompleted = true)

        verify(dao).updateCompletion(5L, true)
        verifyNoMoreInteractions(dao)
    }
}
