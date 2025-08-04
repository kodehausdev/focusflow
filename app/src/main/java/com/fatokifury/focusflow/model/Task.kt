package com.fatokifury.focusflow.model

data class UtilityTask(
    val id: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)
