package com.example.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.auth.AuthViewModel
import com.example.ui.navigation.MainTab
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onAddTask: () -> Unit,
    onTaskClick: (String) -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    val currentUser = authViewModel.currentUser
    val userName = currentUser?.displayName ?: "Task User"
    val userEmail = currentUser?.email ?: "No email available"
    val userInitials = if (userName.isNotBlank()) {
        try {
            userName.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .map { it.first().uppercase() }
                .joinToString("")
        } catch (e: Exception) {
            "U"
        }
    } else {
        "U"
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .background(
                        color = if (com.example.ui.theme.LocalIsDark.current) {
                            Color(0xCC0F172A)
                        } else {
                            Color.White.copy(alpha = 0.65f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (com.example.ui.theme.LocalIsDark.current) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                NavigationBarItem(
                    selected = selectedTab == MainTab.HOME,
                    onClick = { selectedTab = MainTab.HOME },
                    icon = { 
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        ) 
                    },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        selectedTextColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        indicatorColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4).copy(alpha = 0.15f) else Color(0xFF2563EB).copy(alpha = 0.12f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.TASKS,
                    onClick = { selectedTab = MainTab.TASKS },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = "Tasks") },
                    label = { Text("Tasks", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        selectedTextColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        indicatorColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4).copy(alpha = 0.15f) else Color(0xFF2563EB).copy(alpha = 0.12f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.STATS,
                    onClick = { selectedTab = MainTab.STATS },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Stats") },
                    label = { Text("Stats", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        selectedTextColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        indicatorColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4).copy(alpha = 0.15f) else Color(0xFF2563EB).copy(alpha = 0.12f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == MainTab.PROFILE,
                    onClick = { selectedTab = MainTab.PROFILE },
                    icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Profile") },
                    label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        selectedTextColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        indicatorColor = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4).copy(alpha = 0.15f) else Color(0xFF2563EB).copy(alpha = 0.12f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
            }
        },
        floatingActionButton = {
            val infiniteTransition = rememberInfiniteTransition(label = "FABGlow")
            val glowScale by infiniteTransition.animateFloat(
                initialValue = 0.96f,
                targetValue = 1.16f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "GlowScale"
            )

            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF06B6D4).copy(alpha = 0.45f),
                                        Color(0xFF8B5CF6).copy(alpha = 0.15f),
                                        Color.Transparent
                                    )
                                ),
                                radius = this.size.width * glowScale
                            )
                        }
                )

                FloatingActionButton(
                    onClick = onAddTask,
                    containerColor = Color.Transparent,
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6))
                            ),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.4f),
                            shape = CircleShape
                        ),
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task",
                        modifier = Modifier.size(28.dp),
                        tint = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        com.example.ui.components.GlassBackground(
            modifier = Modifier.padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    MainTab.HOME -> HomeScreen(onTaskClick = onTaskClick, userName = userName)
                    MainTab.TASKS -> TaskListScreen(onTaskClick = onTaskClick)
                    MainTab.STATS -> StatsScreen()
                    MainTab.PROFILE -> ProfileScreen(
                        onLogout = onLogout,
                        userName = userName,
                        userEmail = userEmail,
                        initials = userInitials,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun StatsScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Statistics", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Coming Soon: Visualization of task completion rates and category distribution.")
    }
}

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    userName: String,
    userEmail: String,
    initials: String,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    var profilePhotoUri by remember { mutableStateOf<android.net.Uri?>(authViewModel.currentUser?.photoUrl) }
    
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    var showUpdateCheckingLoader by remember { mutableStateOf(false) }
    var updateInfoState by remember { mutableStateOf<com.example.util.AppUpdateInfo?>(null) }
    var showNoUpdateDialog by remember { mutableStateOf(false) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    val isDarkModeState by AuthViewModel.isDarkModeFlow.collectAsState()
    val isNotificationsEnabled by AuthViewModel.isNotificationsEnabledFlow.collectAsState()
    val isPrivacyMode by AuthViewModel.isPrivacyModeFlow.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val file = java.io.File(context.filesDir, "profile_pic_${System.currentTimeMillis()}.jpg")
                val outputStream = java.io.FileOutputStream(file)
                inputStream?.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                val localUri = android.net.Uri.fromFile(file)
                
                authViewModel.updateProfilePicture(localUri) { success ->
                    if (success) {
                        profilePhotoUri = localUri
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text("Notification Settings", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Manage how you receive updates and task reminders.")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text("Enable Push Notifications", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = isNotificationsEnabled,
                            onCheckedChange = { AuthViewModel.isNotificationsEnabledFlow.value = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAppearanceDialog) {
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            title = { Text("Appearance Settings", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Select your preferred application style and theme:")
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { AuthViewModel.isDarkModeFlow.value = null }
                                .padding(vertical = 8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isDarkModeState == null,
                                onClick = { AuthViewModel.isDarkModeFlow.value = null }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Use System Preference", style = MaterialTheme.typography.bodyLarge)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { AuthViewModel.isDarkModeFlow.value = false }
                                .padding(vertical = 8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isDarkModeState == false,
                                onClick = { AuthViewModel.isDarkModeFlow.value = false }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Light Mode", style = MaterialTheme.typography.bodyLarge)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { AuthViewModel.isDarkModeFlow.value = true }
                                .padding(vertical = 8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isDarkModeState == true,
                                onClick = { AuthViewModel.isDarkModeFlow.value = true }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppearanceDialog = false }) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & Security", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Review your privacy settings and secure data storage options.")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text("Encrypted Local Vault", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = isPrivacyMode,
                            onCheckedChange = { AuthViewModel.isPrivacyModeFlow.value = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showUpdateCheckingLoader) {
        Dialog(
            onDismissRequest = { showUpdateCheckingLoader = false },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(
                        color = if (com.example.ui.theme.LocalIsDark.current) Color(0xEE0F172A) else Color.White.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (com.example.ui.theme.LocalIsDark.current) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Checking...", 
                        style = MaterialTheme.typography.bodyMedium, 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    if (showNoUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showNoUpdateDialog = false },
            title = { Text("No Updates Available", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Your app is currently up to date!")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Current Version: v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (com.example.ui.theme.LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showNoUpdateDialog = false }) {
                    Text("Awesome", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val updateInfoRef = updateInfoState
    if (updateInfoRef != null) {
        com.example.util.UpdateDisplayDialog(
            info = updateInfoRef,
            onDismiss = { updateInfoState = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 8.dp),
            contentAlignment = androidx.compose.ui.Alignment.BottomEnd
        ) {
            Surface(
                modifier = Modifier
                    .size(100.dp)
                    .clickable { imagePickerLauncher.launch("image/*") },
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = androidx.compose.foundation.BorderStroke(4.dp, Color.White),
                tonalElevation = 4.dp
            ) {
                Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                    if (profilePhotoUri != null) {
                        AsyncImage(
                            model = profilePhotoUri,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.CircleShape)
                    .border(2.dp, Color.White, androidx.compose.foundation.shape.CircleShape)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change Profile Picture",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = userName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(text = userEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Account Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                ProfileItem(
                    icon = Icons.Default.Notifications,
                    label = "Notification Settings",
                    onClick = { showNotificationDialog = true }
                )
                ProfileItem(
                    icon = Icons.Default.Contrast,
                    label = "Appearance (Dark Mode)",
                    onClick = { showAppearanceDialog = true }
                )
                ProfileItem(
                    icon = Icons.Default.Security,
                    label = "Privacy & Security",
                    onClick = { showPrivacyDialog = true }
                )
                ProfileItem(
                    icon = Icons.Default.SystemUpdate,
                    label = "Check for Updates",
                    onClick = {
                        coroutineScope.launch {
                            showUpdateCheckingLoader = true
                            try {
                                val info = com.example.util.UpdateManager.fetchUpdateInfo()
                                showUpdateCheckingLoader = false
                                if (info != null && info.latest_version_code > com.example.BuildConfig.VERSION_CODE) {
                                    updateInfoState = info
                                } else {
                                    showNoUpdateDialog = true
                                }
                            } catch (e: Exception) {
                                showUpdateCheckingLoader = false
                                showNoUpdateDialog = true
                            }
                        }
                    }
                )
                ProfileItem(
                    icon = Icons.Default.Share,
                    label = "Share App with Friends",
                    onClick = {
                        coroutineScope.launch {
                            showUpdateCheckingLoader = true
                            try {
                                val info = com.example.util.UpdateManager.fetchUpdateInfo()
                                showUpdateCheckingLoader = false
                                val downloadUrl = info?.download_url?.takeIf { it.isNotBlank() } 
                                    ?: "https://ais-pre-sahjmavz2jkde4u7o34vjr-795512852123.asia-southeast1.run.app"
                                
                                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TITLE, "Smart Task Manager")
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        "Hey! Check out this awesome Smart Task Manager app to stay organized and boost your productivity. Download it here: $downloadUrl"
                                    )
                                }
                                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share App via"))
                            } catch (e: Exception) {
                                showUpdateCheckingLoader = false
                                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TITLE, "Smart Task Manager")
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        "Hey! Check out this awesome Smart Task Manager app to stay organized and boost your productivity. Download it here: https://ais-pre-sahjmavz2jkde4u7o34vjr-795512852123.asia-southeast1.run.app"
                                    )
                                }
                                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share App via"))
                            }
                        }
                    }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Smart Task Manager v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun ProfileItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
    }
}
