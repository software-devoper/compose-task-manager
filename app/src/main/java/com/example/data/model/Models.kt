package com.example.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
enum class Priority {
    HIGH, MEDIUM, LOW
}

@Serializable
enum class Category {
    WORK, STUDY, PERSONAL, HEALTH, OTHER
}

@Serializable
enum class RecurrenceType {
    NONE, DAILY, WEEKLY, MONTHLY
}

data class Task(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: Category = Category.OTHER,
    val priority: Priority = Priority.LOW,
    val dueDate: Long = 0L, // Timestamp
    val dueTime: String = "", // e.g., "14:30"
    val reminderMinutesBefore: Int = 0,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val subTasks: List<SubTask> = emptyList(),
    val tags: List<String> = emptyList(),
    @get:PropertyName("isCompleted")
    @PropertyName("isCompleted")
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class SubTask(
    val id: String = "",
    val title: String = "",
    @get:PropertyName("isCompleted")
    @PropertyName("isCompleted")
    val isCompleted: Boolean = false
)

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val profileImage: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
