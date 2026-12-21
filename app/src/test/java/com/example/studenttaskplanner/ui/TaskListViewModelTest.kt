package com.example.studenttaskplanner.ui

import com.example.studenttaskplanner.data.local.TaskEntity
import com.example.studenttaskplanner.data.repository.TaskRepository
import com.example.studenttaskplanner.ui.tasklist.TaskFilter
import com.example.studenttaskplanner.ui.tasklist.TaskListViewModel
import com.example.studenttaskplanner.util.MainDispatcherRule
import com.example.studenttaskplanner.util.fakeTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository: TaskRepository = mock()

    private val pendingA = fakeTask(1, "A", isCompleted = false)
    private val doneB = fakeTask(2, "B", isCompleted = true)
    private val pendingC = fakeTask(3, "C", isCompleted = false)
    private val allTasks = listOf(pendingA, doneB, pendingC)

    /** uiState uses stateIn(WhileSubscribed), so something must collect it. */
    private fun TestScope.createViewModel(
        tasks: List<TaskEntity> = allTasks
    ): TaskListViewModel {
        whenever(repository.observeTasks()).thenReturn(flowOf(tasks))
        val viewModel = TaskListViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        return viewModel
    }

    @Test
    fun defaultFilter_isAll_andShowsEveryTask() = runTest {
        val viewModel = createViewModel()

        assertEquals(TaskFilter.ALL, viewModel.uiState.value.selectedFilter)
        assertEquals(allTasks, viewModel.uiState.value.tasks)
    }

    @Test
    fun pendingFilter_hidesCompletedTasks() = runTest {
        val viewModel = createViewModel()

        viewModel.selectFilter(TaskFilter.PENDING)

        assertEquals(listOf(pendingA, pendingC), viewModel.uiState.value.tasks)
        assertEquals(TaskFilter.PENDING, viewModel.uiState.value.selectedFilter)
    }

    @Test
    fun completedFilter_showsOnlyCompletedTasks() = runTest {
        val viewModel = createViewModel()

        viewModel.selectFilter(TaskFilter.COMPLETED)

        assertEquals(listOf(doneB), viewModel.uiState.value.tasks)
    }

    @Test
    fun switchingBackToAll_restoresEveryTask() = runTest {
        val viewModel = createViewModel()

        viewModel.selectFilter(TaskFilter.COMPLETED)
        viewModel.selectFilter(TaskFilter.ALL)

        assertEquals(allTasks, viewModel.uiState.value.tasks)
    }

    @Test
    fun emptyRepository_givesEmptyList() = runTest {
        val viewModel = createViewModel(tasks = emptyList())

        assertTrue(viewModel.uiState.value.tasks.isEmpty())
    }

    @Test
    fun setTaskCompleted_callsRepository() = runTest {
        val viewModel = createViewModel()

        viewModel.setTaskCompleted(taskId = 1L, isCompleted = true)

        verify(repository).setTaskCompleted(1L, true)
    }
}
