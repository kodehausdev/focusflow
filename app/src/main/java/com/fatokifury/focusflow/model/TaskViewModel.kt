package com.fatokifury.focusflow.model // Or your actual package

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Assuming your Task data class is something like this:
data class Task(
    val id: Int,
    val title: String?,
    val description: String,
    val isCompleted: Boolean = false
)

class TaskViewModel : ViewModel() { // If using Hilt: @HiltViewModel constructor(...)

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    // Public immutable StateFlow exposed to the UI
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    // Example: Simple in-memory list for now. Replace with data source (Room, Firebase, etc.)
    private val taskList = mutableListOf<Task>()
    private var nextId = 1

    init {
        addSampleTasks()
    }

    private fun addSampleTasks() {
        viewModelScope.launch {
            listOf(
                Task(id = nextId++, title = "Setup project", description = "Initial project setup", isCompleted = true),
                Task(id = nextId++, title = "Design UI", description = "Create mockups for screens"),
                Task(id = nextId++, title = "Develop Focus Screen", description = "Implement timer and task display")
            ).forEach { taskList.add(it) }
            _tasks.value = ArrayList(taskList) // Emit a new list
        }
    }

    fun addTask(title: String?, description: String) {
        viewModelScope.launch {
            val newTask = Task(id = nextId++, title = title, description = description)
            taskList.add(newTask)
            _tasks.value = ArrayList(taskList) // Emit a new list instance
            // If using a repository:
            // repository.addTask(newTask)
            // _tasks.value = repository.getTasks() // Or update from Flow
        }
    }


    fun toggleTaskCompletion(taskId: Int) {
        viewModelScope.launch {
            val taskIndex = taskList.indexOfFirst { it.id == taskId }
            if (taskIndex != -1) {
                val updatedTask = taskList[taskIndex].copy(isCompleted = !taskList[taskIndex].isCompleted)
                taskList[taskIndex] = updatedTask
                _tasks.value = ArrayList(taskList) // Emit a new list instance
                // If using a repository:
                // repository.updateTask(updatedTask)
                // _tasks.value = repository.getTasks() // Or update from Flow
            }
        }
    }

    fun deleteTask(task: Int) {
        viewModelScope.launch {
            taskList.removeAt(task)
            _tasks.value = ArrayList(taskList) // Emit a new list
            // If using a repository:
            // repository.deleteTask(task)
        }
    }

}