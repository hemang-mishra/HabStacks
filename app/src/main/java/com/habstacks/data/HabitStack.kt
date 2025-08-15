package com.habstacks.data

import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class HabitStack(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tasks: List<Task>,
    val scheduling: StackScheduling? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val order: Int
)

@Serializable
data class StackScheduling(
    val isEnabled: Boolean = false,
    val repeatIntervalDays: Int = 1,
    val timeHour: Int = 9,
    val timeMinute: Int = 0,
    val selectedDays: Set<Int> = emptySet() // 1-7 for Monday-Sunday
)
