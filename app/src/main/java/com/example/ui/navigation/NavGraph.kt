package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {
    @Serializable
    data object Onboarding : Screen
    @Serializable
    data object Login : Screen
    @Serializable
    data object Register : Screen
    @Serializable
    data object ForgotPassword : Screen
    @Serializable
    data object Main : Screen
    @Serializable
    data object AddTask : Screen
    @Serializable
    data class EditTask(val taskId: String) : Screen
    @Serializable
    data class TaskDetails(val taskId: String) : Screen
    @Serializable
    data object Profile : Screen
    @Serializable
    data object Settings : Screen
}

@Serializable
enum class MainTab {
    HOME, TASKS, STATS, PROFILE
}
