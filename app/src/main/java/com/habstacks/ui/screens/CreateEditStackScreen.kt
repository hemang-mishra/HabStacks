package com.habstacks.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.habstacks.data.Task
import com.habstacks.ui.viewmodels.CreateEditStackViewModel
import com.habstacks.ui.viewmodels.ViewModelFactory
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditStackScreen(
    stackId: String?,
    onNavigateBack: () -> Unit,
    viewModel: CreateEditStackViewModel = viewModel(
        factory = ViewModelFactory.getCreateEditStackViewModelFactory(stackId)
    )
) {
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(stackId) {
        if (stackId != null) {
            viewModel.loadHabitStack(stackId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (stackId == null) "Create Habit Stack" else "Edit Habit Stack") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                viewModel.saveHabitStack()
                                onNavigateBack()
                            }
                        },
                        enabled = uiState.stackName.isNotBlank() && uiState.tasks.isNotEmpty()
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = "Save")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Stack name input
            OutlinedTextField(
                value = uiState.stackName,
                onValueChange = { viewModel.updateStackName(it) },
                label = { Text("Stack Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            // Schedule section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Schedule",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Switch(
                            checked = uiState.scheduling.isEnabled,
                            onCheckedChange = { viewModel.toggleScheduling(it) }
                        )
                    }

                    if (uiState.scheduling.isEnabled) {
                        Spacer(modifier = Modifier.height(16.dp))

                        // Repeat interval
                        Text(
                            text = "Repeat every",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Slider(
                                value = uiState.scheduling.repeatIntervalDays.toFloat(),
                                onValueChange = {
                                    viewModel.updateRepeatInterval(it.toInt().coerceAtLeast(1))
                                },
                                valueRange = 1f..30f,
                                steps = 29,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = if (uiState.scheduling.repeatIntervalDays == 1) "Daily"
                                       else if (uiState.scheduling.repeatIntervalDays == 7) "Weekly"
                                       else "${uiState.scheduling.repeatIntervalDays} days",
                                modifier = Modifier.padding(start = 16.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Time selection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Time of day",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = { viewModel.showTimePicker() }
                            ) {
                                Text(
                                    text = String.format(
                                        "%02d:%02d",
                                        uiState.scheduling.timeHour,
                                        uiState.scheduling.timeMinute
                                    )
                                )
                            }
                        }

                        if (uiState.showTimePicker) {
                            TimePickerDialog(
                                onDismissRequest = { viewModel.dismissTimePicker() },
                                onConfirm = { hour, minute ->
                                    viewModel.updateTime(hour, minute)
                                    viewModel.dismissTimePicker()
                                },
                                initialHour = uiState.scheduling.timeHour,
                                initialMinute = uiState.scheduling.timeMinute
                            )
                        }
                    }
                }
            }

            // Tasks section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tasks",
                            style = MaterialTheme.typography.titleMedium
                        )

                        IconButton(onClick = { viewModel.showAddTaskDialog() }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add Task")
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(uiState.tasks) { index, task ->
                            TaskItem(
                                task = task,
                                onDelete = { viewModel.deleteTask(task) },
                                onEdit = { viewModel.editTask(task) },
                                onMoveUp = { if (index > 0) viewModel.moveTaskUp(index) },
                                onMoveDown = { if (index < uiState.tasks.size - 1) viewModel.moveTaskDown(index) }
                            )
                        }
                    }

                    if (uiState.tasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Add tasks to your habit stack")
                        }
                    }
                }
            }

            if (uiState.showTaskDialog) {
                TaskDialog(
                    task = uiState.editingTask,
                    onDismiss = { viewModel.dismissTaskDialog() },
                    onSave = { title, description ->
                        if (uiState.editingTask != null) {
                            viewModel.updateTask(title, description)
                        } else {
                            viewModel.addTask(title, description)
                        }
                        viewModel.dismissTaskDialog()
                    }
                )
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row {
                IconButton(onClick = onMoveUp) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move Up")
                }

                IconButton(onClick = onMoveDown) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move Down")
                }

                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    task: Task?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Add Task" else "Edit Task") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, description)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    initialHour: Int,
    initialMinute: Int
) {
    var selectedHour by remember { mutableStateOf(initialHour) }
    var selectedMinute by remember { mutableStateOf(initialMinute) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Select time") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Hour picker
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onClick = {
                            selectedHour = (selectedHour + 1) % 24
                        }) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Increase hour")
                        }

                        Text(
                            text = String.format("%02d", selectedHour),
                            style = MaterialTheme.typography.headlineMedium
                        )

                        IconButton(onClick = {
                            selectedHour = if (selectedHour == 0) 23 else selectedHour - 1
                        }) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Decrease hour")
                        }
                    }

                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Minute picker
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(onClick = {
                            selectedMinute = (selectedMinute + 1) % 60
                        }) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Increase minute")
                        }

                        Text(
                            text = String.format("%02d", selectedMinute),
                            style = MaterialTheme.typography.headlineMedium
                        )

                        IconButton(onClick = {
                            selectedMinute = if (selectedMinute == 0) 59 else selectedMinute - 1
                        }) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Decrease minute")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedHour, selectedMinute) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
