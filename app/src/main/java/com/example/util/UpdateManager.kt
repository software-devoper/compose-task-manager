package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.theme.LocalIsDark
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class AppUpdateInfo(
    val latest_version_code: Long = 0,
    val latest_version_name: String = "",
    val download_url: String = "",
    val is_force_update: Boolean = false,
    val update_notes: String = ""
)

object UpdateManager {
    private const val TAG = "UpdateManager"

    suspend fun fetchUpdateInfo(): AppUpdateInfo? {
        return try {
            val db = FirebaseFirestore.getInstance()
            val document = db.collection("app_config")
                .document("version_info")
                .get()
                .await()
            
            if (document.exists()) {
                val latestCode = document.getLong("latest_version_code") ?: 0L
                val latestName = document.getString("latest_version_name") ?: ""
                val downloadUrl = document.getString("download_url") ?: ""
                val isForceUpdate = document.getBoolean("is_force_update") ?: false
                val updateNotes = document.getString("update_notes") ?: ""
                
                AppUpdateInfo(
                    latest_version_code = latestCode,
                    latest_version_name = latestName,
                    download_url = downloadUrl,
                    is_force_update = isForceUpdate,
                    update_notes = updateNotes
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching update info", e)
            null
        }
    }
}

@Composable
fun UpdateCheckerDialog(
    onDismiss: () -> Unit = {}
) {
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var hasChecked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val info = UpdateManager.fetchUpdateInfo()
        if (info != null && info.latest_version_code > BuildConfig.VERSION_CODE) {
            updateInfo = info
        }
        hasChecked = true
    }

    val info = updateInfo
    if (info != null) {
        UpdateDisplayDialog(
            info = info,
            onDismiss = {
                updateInfo = null
                onDismiss()
            }
        )
    }
}

@Composable
fun UpdateDisplayDialog(
    info: AppUpdateInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {
            if (!info.is_force_update) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !info.is_force_update,
            dismissOnClickOutside = !info.is_force_update,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(
                    color = if (LocalIsDark.current) {
                        Color(0xEE0F172A)
                    } else {
                        Color.White.copy(alpha = 0.88f)
                    },
                    shape = RoundedCornerShape(28.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (LocalIsDark.current) {
                        Color.White.copy(alpha = 0.12f)
                    } else {
                        Color.White.copy(alpha = 0.95f)
                    },
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Decorative pulsing update icon
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF06B6D4).copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(36.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "Update Icon",
                        tint = if (LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "New Update Available!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "v${BuildConfig.VERSION_NAME} ➔ v${info.latest_version_name}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB)
                )

                if (info.update_notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (LocalIsDark.current) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "What's New:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = info.update_notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!info.is_force_update) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Text("Later", fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.download_url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Log.e("UpdateDialog", "Could not launch update URL", e)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (LocalIsDark.current) Color(0xFF06B6D4) else Color(0xFF2563EB),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Update Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
