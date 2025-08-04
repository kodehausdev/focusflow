package com.fatokifury.focusflow.data // Or your specific data package

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionEventDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE) // Ignore if a new event has the same ID (unlikely with autoGenerate)
    suspend fun insertEvent(event: FocusSessionEvent)

    @Query("SELECT * FROM session_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<FocusSessionEvent>> // Returns a Flow for reactive updates

    @Query("SELECT * FROM session_events WHERE id = :eventId")
    suspend fun getEventById(eventId: Long): FocusSessionEvent? // To get a specific event

    @Query("DELETE FROM session_events")
    suspend fun deleteAllEvents() // Example: To clear all events
}