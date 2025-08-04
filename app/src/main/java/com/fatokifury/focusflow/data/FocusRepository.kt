package com.fatokifury.focusflow.data // Or com.fatokifury.focusflow.repository

import kotlinx.coroutines.flow.Flow

// Repository that provides an abstraction layer over data sources.
class FocusRepository(private val focusSessionEventDao: FocusSessionEventDao) {

    // Expose a Flow of all events from the DAO
    val allFocusEvents: Flow<List<FocusSessionEvent>> = focusSessionEventDao.getAllEvents()

    // Function to insert a new event
    suspend fun insertFocusEvent(event: FocusSessionEvent) {
        focusSessionEventDao.insertEvent(event)
    }

    // Function to get a specific event by ID (example)
    suspend fun getEventById(id: Long): FocusSessionEvent? {
        return focusSessionEventDao.getEventById(id)
    }

    // Function to delete all events (example)
    suspend fun deleteAllEvents() {
        focusSessionEventDao.deleteAllEvents()
    }

    // You can add more complex logic here later, e.g., fetching from network,
    // combining data sources, etc.
}