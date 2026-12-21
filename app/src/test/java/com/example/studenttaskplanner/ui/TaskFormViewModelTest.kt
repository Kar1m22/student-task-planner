package com.example.studenttaskplanner.ui

import com.example.studenttaskplanner.data.local.TaskEntity
import com.example.studenttaskplanner.data.repository.TaskRepository
import com.example.studenttaskplanner.ui.taskform.TaskFormViewModel
import com.example.studenttaskplanner.util.MainDispatcherRule
import com.example.studenttaskplanner.util.fakeTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TaskFormViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository: TaskRepository = mock()

    // ---------- Add mode ----------

    @Test
    fun newTask_isNotInEditMode() {
        val viewModel = TaskFormViewModel(repository, taskId = null)

        assertFalse(viewModel.uiState.value.isEditing)
    }

    @Test
    fun taskIdZero_isTreatedAsNewTask() {
        val viewModel = TaskFormViewModel(repository, taskId = 0L)

        assertFalse(viewModel.uiState.value.isEditing)
    }

    @Test
    fun fieldChanges_updateState() {
        val viewModel = TaskFormViewModel(repository, taskId = null)

        viewModel.onTitleChange("Lab report")
        viewModel.onCourseChange("Electronics")
        viewModel.onDescriptionChange("Chapter 3")
        viewModel.onDueAtEpochMillisChange(123_456L)

        val state = viewModel.uiState.value
        assertEquals("Lab report", state.title)
        assertEquals("Electronics", state.course)
        assertEquals("Chapter 3", state.description)
        assertEquals(123_456L, state.dueAtEpochMillis)
    }

    @Test
    fun saveWithBlankTitle_showsErrorAndDoesNotSave() = runTest {
        val viewModel = TaskFormViewModel(repository, taskId = null)
        var succeeded = false

        viewModel.onTitleChange("   ")
        viewModel.saveTask { succeeded = true }

        assertTrue(viewModel.uiState.value.showTitleError)
        assertFalse(succeeded)
        verify(repository, never()).addTask(any())
    }

    @Test
    fun typingATitle_clearsTheError() {
        val viewModel = TaskFormViewModel(repository, taskId = null)
        viewModel.saveTask { }
        assertTrue(viewModel.uiState.value.showTitleError)

        viewModel.onTitleChange("Now valid")

        assertFalse(viewModel.uiState.value.showTitleError)
    }

    @Test
    fun saveNewTask_trimsFields_andCallsAddTask() = runTest {
        whenever(repository.addTask(any())).thenReturn(1L)
        val viewModel = TaskFormViewModel(repository, taskId = null)
        var succeeded = false

        viewModel.onTitleChange("  Study OS  ")
        viewModel.onCourseChange(" OS ")
        viewModel.onDescriptionChange(" buddy allocator ")
        viewModel.onDueAtEpochMillisChange(5_000L)
        viewModel.saveTask { succeeded = true }

        val captor = argumentCaptor<TaskEntity>()
        verify(repository).addTask(captor.capture())
        val saved = captor.firstValue
        assertEquals(0L, saved.id)
        assertEquals("Study OS", saved.title)
        assertEquals("OS", saved.course)
        assertEquals("buddy allocator", saved.description)
        assertEquals(5_000L, saved.dueAtEpochMillis)
        assertFalse(saved.isCompleted)
        assertTrue(succeeded)
        verify(repository, never()).updateTask(any())
    }

    @Test
    fun deleteOnNewTask_doesNothing() = runTest {
        val viewModel = TaskFormViewModel(repository, taskId = null)
        var deleted = false

        viewModel.deleteTask { deleted = true }

        assertFalse(deleted)
        verify(repository, never()).deleteTask(any())
    }

    // ---------- Edit mode ----------

    @Test
    fun editMode_loadsExistingTaskIntoState() = runTest {
        val existing = fakeTask(
            id = 5, title = "Old title", course = "HPC",
            description = "MPI lab", dueAtEpochMillis = 9_000L,
            isCompleted = true
        )
        whenever(repository.observeTaskById(5L)).thenReturn(flowOf(existing))

        val viewModel = TaskFormViewModel(repository, taskId = 5L)

        val state = viewModel.uiState.value
        assertTrue(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("Old title", state.title)
        assertEquals("HPC", state.course)
        assertEquals("MPI lab", state.description)
        assertEquals(9_000L, state.dueAtEpochMillis)
        assertTrue(state.isCompleted)
    }

    @Test
    fun editMode_missingTask_stopsLoading() = runTest {
        whenever(repository.observeTaskById(8L)).thenReturn(flowOf(null))

        val viewModel = TaskFormViewModel(repository, taskId = 8L)

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("", viewModel.uiState.value.title)
    }

    @Test
    fun editMode_save_updatesKeepingId() = runTest {
        val existing = fakeTask(id = 5, title = "Old", isCompleted = true)
        whenever(repository.observeTaskById(5L)).thenReturn(flowOf(existing))
        val viewModel = TaskFormViewModel(repository, taskId = 5L)
        var succeeded = false

        viewModel.onTitleChange("New title")
        viewModel.saveTask { succeeded = true }

        val captor = argumentCaptor<TaskEntity>()
        verify(repository).updateTask(captor.capture())
        assertEquals(5L, captor.firstValue.id)
        assertEquals("New title", captor.firstValue.title)
        assertTrue(captor.firstValue.isCompleted)
        assertTrue(succeeded)
        verify(repository, never()).addTask(any())
    }

    @Test
    fun editMode_delete_callsRepositoryWithSameId() = runTest {
        val existing = fakeTask(id = 5, title = "Delete me")
        whenever(repository.observeTaskById(5L)).thenReturn(flowOf(existing))
        val viewModel = TaskFormViewModel(repository, taskId = 5L)
        var deleted = false

        viewModel.deleteTask { deleted = true }

        val captor = argumentCaptor<TaskEntity>()
        verify(repository).deleteTask(captor.capture())
        assertEquals(5L, captor.firstValue.id)
        assertEquals("Delete me", captor.firstValue.title)
        assertTrue(deleted)
    }
}
