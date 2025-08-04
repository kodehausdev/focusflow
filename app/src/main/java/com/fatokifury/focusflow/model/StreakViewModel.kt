package com.fatokifury.focusflow.model // Or wherever your ViewModel is

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fatokifury.focusflow.data.FocusRepository // Adjust import
import com.fatokifury.focusflow.data.FocusSessionEvent // Adjust import
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StreakViewModel(private val repository: FocusRepository) : ViewModel() {

    // Example: Expose a Flow of all events to the UI
    val allFocusEvents: StateFlow<List<FocusSessionEvent>> = repository.allFocusEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Keep active for 5s after last observer
            initialValue = emptyList()
        )

    // Example: Function to add a new focus session event
    fun addFocusSession() {
        viewModelScope.launch {
            val newEvent = FocusSessionEvent(timestamp = System.currentTimeMillis())
            repository.insertFocusEvent(newEvent)
            // You might want to log or handle success/failure here
        }
    }

    // Example: Function to clear all events (for testing or a reset feature)
    fun clearAllSessions() {
        viewModelScope.launch {
            repository.deleteAllEvents()
        }
    }

    // You can add more functions here to interact with the repository
    // based on user actions or other logic.
}

// Factory to create StreakViewModel with repository dependency
class StreakViewModelFactory(private val repository: FocusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StreakViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StreakViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
