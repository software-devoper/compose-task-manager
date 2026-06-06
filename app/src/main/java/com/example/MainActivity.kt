package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.theme.SmartTaskManagerTheme

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.dashboard.MainScreen
import com.example.ui.navigation.Screen
import com.example.ui.task.AddTaskScreen
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Request notification permission at runtime for Android 13+ (Tiramisu+)
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
    }

    // Initialize Firebase safely
    try {
        FirebaseApp.initializeApp(this)
    } catch (e: Exception) {
        // Already initialized or failed
    }

    enableEdgeToEdge()
    setContent {
      val isDarkModeOverride by AuthViewModel.isDarkModeFlow.collectAsState()
      val systemInDark = androidx.compose.foundation.isSystemInDarkTheme()
      val useDarkTheme = isDarkModeOverride ?: systemInDark

      SmartTaskManagerTheme(darkTheme = useDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            // Check for updates on startup
            com.example.util.UpdateCheckerDialog()

            com.example.ui.components.GlassBackground(
                modifier = Modifier.fillMaxSize()
            ) {
                val navController = rememberNavController()
            val authViewModel: AuthViewModel = viewModel()
            val startDestination = remember {
                if (authViewModel.currentUser != null) Screen.Main else Screen.Onboarding
            }

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable<Screen.Onboarding> {
                    com.example.ui.auth.OnboardingScreen(
                        onFinished = { navController.navigate(Screen.Login) }
                    )
                }
                composable<Screen.Login> {
                    LoginScreen(
                        onLoginSuccess = { navController.navigate(Screen.Main) { popUpTo(Screen.Login) { inclusive = true } } },
                        onNavigateToRegister = { navController.navigate(Screen.Register) },
                        onNavigateToForgot = { navController.navigate(Screen.ForgotPassword) }
                    )
                }
                composable<Screen.Register> {
                    RegisterScreen(
                        onRegisterSuccess = { navController.navigate(Screen.Main) { popUpTo(Screen.Register) { inclusive = true } } },
                        onNavigateToLogin = { navController.navigate(Screen.Login) }
                    )
                }
                composable<Screen.ForgotPassword> {
                    com.example.ui.auth.ForgotPasswordScreen(onNavigateBack = { navController.popBackStack() })
                }
                composable<Screen.Main> {
                    MainScreen(
                        onAddTask = { navController.navigate(Screen.AddTask) },
                        onTaskClick = { taskId -> navController.navigate(Screen.TaskDetails(taskId)) },
                        onLogout = { 
                            authViewModel.logout()
                            navController.navigate(Screen.Login) { popUpTo(Screen.Main) { inclusive = true } }
                        }
                    )
                }
                composable<Screen.AddTask> {
                    AddTaskScreen(onNavigateBack = { navController.popBackStack() })
                }
                composable<Screen.TaskDetails> { backStackEntry ->
                    val route = backStackEntry.toRoute<Screen.TaskDetails>()
                    com.example.ui.task.TaskDetailsScreen(
                        taskId = route.taskId,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
        }
      }
    }
  }
}
