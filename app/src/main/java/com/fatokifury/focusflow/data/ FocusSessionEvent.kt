package com.fatokifury.focusflow.data // Or your specific data package

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_events")
data class FocusSessionEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // Auto-generated primary key
    val timestamp: Long // When the focus session event occurred (e.g., completion time)
    // You can add more fields later if needed, e.g., duration, type of session, etc.
)