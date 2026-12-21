package com.example.studenttaskplanner.ui.tasklist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studenttaskplanner.PlannerApplication
import com.example.studenttaskplanner.core.components.TaskCard
import io.flutter.embedding.android.FlutterActivity

@Composable
fun TaskListScreen(
    onAddTask: () -> Unit,
    onTaskClick: (Long) -> Unit,
    onOpenAgent: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext
            as PlannerApplication

    val viewModel: TaskListViewModel = viewModel(
        factory = TaskListViewModel.provideFactory(
            taskRepository = application.taskRepository
        )
    )

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            Button (
                onClick = onAddTask,
                shape = MaterialTheme.shapes.large,
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 14.dp
                )
            ){
                Text("Add task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "My tasks",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "A little progress, every day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onOpenAgent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("AI Assistant")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    context.startActivity(
                        FlutterActivity
                            .withNewEngine()
                            .build(context)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                   text = "dispatch GPAC app",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant

                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            TaskFilterRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = viewModel::selectFilter
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.tasks.isEmpty()) {
                EmptyTaskList(
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(
                        items = uiState.tasks,
                        key = { task -> task.id }
                    ) { task ->
                        TaskCard(
                            task = task,
                            onTaskClick = {
                                onTaskClick(task.id)
                            },
                            onCompletionChanged = { isCompleted ->
                                viewModel.setTaskCompleted(
                                    taskId = task.id,
                                    isCompleted = isCompleted
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskFilterRow(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskFilter.entries.forEach { filter ->
            val isSelected = filter == selectedFilter

            Button(
                onClick = {
                    onFilterSelected(filter)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            ) {
                Text(
                    text = filter.name.lowercase()
                        .replaceFirstChar { character ->
                            character.uppercase()
                        }
                )
            }
        }
    }
}

@Composable
private fun EmptyTaskList(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No tasks yet",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tap Add task to create your first task.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}