package com.example.studenttaskplanner.ui

import com.example.studenttaskplanner.data.local.TaskEntity
import com.example.studenttaskplanner.data.repository.TaskRepository
import com.example.studenttaskplanner.ui.taskdetails.TaskDetailsEvent
import com.example.studenttaskplanner.ui.taskdetails.TaskDetailsUiState
import com.example.studenttaskplanner.ui.taskdetails.TaskDetailsViewModel
import com.example.studenttaskplanner.util.MainDispatcherRule
import com.example.studenttaskplanner.util.fakeTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository: TaskRepository = mock()

    private fun TestScope.createViewModel(
        taskFlow: Flow<TaskEntity?>
    ): TaskDetailsViewModel {
        whenever(repository.observeTaskById(1L)).thenReturn(taskFlow)
        val viewModel = TaskDetailsViewModel(taskId = 1L, taskRepository = repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        return viewModel
    }

    @Test
    fun beforeFirstEmission_stateIsLoading() = runTest {
        val viewModel = createViewModel(MutableSharedFlow())

        assertEquals(TaskDetailsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun existingTask_givesSuccessState() = runTest {
        val task = fakeTask(1, "Read chapter")
        val viewModel = createViewModel(flowOf(task))

        assertEquals(TaskDetailsUiState.Success(task), viewModel.uiState.value)
    }

    @Test
    fun missingTask_givesTaskNotFound() = runTest {
        val viewModel = createViewModel(flowOf(null))

        assertEquals(TaskDetailsUiState.TaskNotFound, viewModel.uiState.value)
    }

    @Test
    fun setTaskCompleted_callsRepositoryWithTaskId() = runTest {
        val viewModel = createViewModel(flowOf(fakeTask(1)))

        viewModel.setTaskCompleted(true)

        verify(repository).setTaskCompleted(1L, true)
    }

    @Test
    fun deleteTask_deletesAndEmitsTaskDeletedEvent() = runTest {
        val task = fakeTask(1)
        val viewModel = createViewModel(flowOf(task))

        viewModel.deleteTask(task)

        assertEquals(TaskDetailsEvent.TaskDeleted, viewModel.events.first())
        verify(repository).deleteTask(task)
    }
}
