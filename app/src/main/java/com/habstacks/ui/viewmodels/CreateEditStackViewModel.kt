package com.habstacks.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habstacks.data.HabitStack
import com.habstacks.data.HabitStackRepository
import com.habstacks.data.StackScheduling
import com.habstacks.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*

data class CreateEditStackUiState(
    val stackName: String = "",
    val tasks: List<Task> = emptyList(),
    val scheduling: StackScheduling = StackScheduling(),
    val showTaskDialog: Boolean = false,
    val showTimePicker: Boolean = false,
    val editingTask: Task? = null
)

class CreateEditStackViewModel(
    private val repository: HabitStackRepository,
    private val stackId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEditStackUiState())
    val uiState: StateFlow<CreateEditStackUiState> = _uiState.asStateFlow()

    suspend fun loadHabitStack(id: String) {
        val habitStack = repository.getHabitStackById(id)
        if (habitStack != null) {
            _uiState.update { state ->
                state.copy(
                    stackName = habitStack.name,
                    tasks = habitStack.tasks,
                    scheduling = habitStack.scheduling ?: StackScheduling()
                )
            }
        }
    }

    fun updateStackName(name: String) {
        _uiState.update { it.copy(stackName = name) }
    }

    fun toggleScheduling(enabled: Boolean) {
        _uiState.update { state ->
            val updatedScheduling = state.scheduling.copy(isEnabled = enabled)
            state.copy(scheduling = updatedScheduling)
        }
    }

    fun updateRepeatInterval(days: Int) {
        _uiState.update { state ->
            val updatedScheduling = state.scheduling.copy(repeatIntervalDays = days)
            state.copy(scheduling = updatedScheduling)
        }
    }

    fun updateTime(hour: Int, minute: Int) {
        _uiState.update { state ->
            val updatedScheduling = state.scheduling.copy(timeHour = hour, timeMinute = minute)
            state.copy(scheduling = updatedScheduling)
        }
    }

    fun showTimePicker() {
        _uiState.update { it.copy(showTimePicker = true) }
    }

    fun dismissTimePicker() {
        _uiState.update { it.copy(showTimePicker = false) }
    }

    fun showAddTaskDialog() {
        _uiState.update { it.copy(showTaskDialog = true, editingTask = null) }
    }

    fun editTask(task: Task) {
        _uiState.update { it.copy(showTaskDialog = true, editingTask = task) }
    }

    fun dismissTaskDialog() {
        _uiState.update { it.copy(showTaskDialog = false, editingTask = null) }
    }

    fun addTask(title: String, description: String) {
        val newTask = Task(
            title = title,
            description = description,
            order = _uiState.value.tasks.size
        )

        _uiState.update { state ->
            state.copy(tasks = state.tasks + newTask)
        }
    }

    fun updateTask(title: String, description: String) {
        val editingTask = _uiState.value.editingTask ?: return

        _uiState.update { state ->
            val updatedTasks = state.tasks.map { task ->
                if (task.id == editingTask.id) {
                    task.copy(title = title, description = description)
                } else {
                    task
                }
            }

            state.copy(tasks = updatedTasks)
        }
    }

    fun deleteTask(task: Task) {
        _uiState.update { state ->
            val updatedTasks = state.tasks.filter { it.id != task.id }
                .mapIndexed { index, t -> t.copy(order = index) }

            state.copy(tasks = updatedTasks)
        }
    }

    fun moveTaskUp(index: Int) {
        if (index <= 0) return

        _uiState.update { state ->
            val tasks = state.tasks.toMutableList()
            val task = tasks[index]
            val taskAbove = tasks[index - 1]

            tasks[index] = taskAbove.copy(order = index)
            tasks[index - 1] = task.copy(order = index - 1)

            state.copy(tasks = tasks)
        }
    }

    fun moveTaskDown(index: Int) {
        _uiState.update { state ->
            if (index >= state.tasks.size - 1) return@update state

            val tasks = state.tasks.toMutableList()
            val task = tasks[index]
            val taskBelow = tasks[index + 1]

            tasks[index] = taskBelow.copy(order = index)
            tasks[index + 1] = task.copy(order = index + 1)

            state.copy(tasks = tasks)
        }
    }

    suspend fun saveHabitStack() {
        val currentState = _uiState.value

        val habitStack = HabitStack(
            id = stackId ?: UUID.randomUUID().toString(),
            name = currentState.stackName,
            tasks = currentState.tasks.mapIndexed { index, task -> task.copy(order = index) },
            scheduling = if (currentState.scheduling.isEnabled) currentState.scheduling else null,
            updatedAt = System.currentTimeMillis()
        )

        repository.saveHabitStack(habitStack)
    }
}
