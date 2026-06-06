package com.example.ui.task

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Task
import com.example.data.repository.TaskRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    val tasks: StateFlow<List<Task>> = repository.getTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(task: Task, context: Context) {
        viewModelScope.launch {
            val generatedId = repository.addTask(task)
            NotificationHelper.scheduleTaskNotification(context, task.copy(id = generatedId))
        }
    }

    fun updateTask(task: Task, context: Context) {
        viewModelScope.launch {
            repository.updateTask(task)
            if (task.isCompleted) {
                NotificationHelper.cancelNotification(context, task.id)
            } else {
                NotificationHelper.scheduleTaskNotification(context, task)
            }
        }
    }

    fun deleteTask(taskId: String, context: Context) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            NotificationHelper.cancelNotification(context, taskId)
        }
    }

    fun toggleTaskCompletion(task: Task, context: Context) {
        val willBeCompleted = !task.isCompleted
        if (willBeCompleted && task.recurrenceType != com.example.data.model.RecurrenceType.NONE) {
            val nextDueDate = calculateNextDueDate(task.dueDate, task.recurrenceType)
            val nextTask = task.copy(
                id = "",
                dueDate = nextDueDate,
                isCompleted = false,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            viewModelScope.launch {
                addTask(nextTask, context)
                val completedTask = task.copy(
                    isCompleted = true,
                    recurrenceType = com.example.data.model.RecurrenceType.NONE
                )
                updateTask(completedTask, context)
            }
        } else {
            updateTask(task.copy(isCompleted = willBeCompleted), context)
        }
    }

    private fun calculateNextDueDate(currentDueDate: Long, recurrenceType: com.example.data.model.RecurrenceType): Long {
        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = currentDueDate
        }
        when (recurrenceType) {
            com.example.data.model.RecurrenceType.DAILY -> calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            com.example.data.model.RecurrenceType.WEEKLY -> calendar.add(java.util.Calendar.DAY_OF_YEAR, 7)
            com.example.data.model.RecurrenceType.MONTHLY -> calendar.add(java.util.Calendar.MONTH, 1)
            com.example.data.model.RecurrenceType.NONE -> {}
        }
        return calendar.timeInMillis
    }
}
