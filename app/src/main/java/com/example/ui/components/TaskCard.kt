package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Priority
import com.example.data.model.RecurrenceType
import com.example.data.model.Task
import com.example.ui.theme.HighPriority
import com.example.ui.theme.LowPriority
import com.example.ui.theme.MediumPriority
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    task: Task,
    onToggleCompletion: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (task.priority) {
        Priority.HIGH -> HighPriority
        Priority.MEDIUM -> MediumPriority
        Priority.LOW -> LowPriority
    }

    val containerColor = if (task.isCompleted) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val contentAlpha = if (task.isCompleted) 0.6f else 1f

    var countdownText by remember(task.dueDate, task.dueTime) {
        mutableStateOf("")
    }

    if (!task.isCompleted) {
        LaunchedEffect(task.dueDate, task.dueTime) {
            while (true) {
                countdownText = getCountdownString(task.dueDate, task.dueTime)
                delay(1000L)
            }
        }
    }

    val finalBorderColor = if (task.isCompleted) {
        if (com.example.ui.theme.LocalIsDark.current) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.8f)
    } else {
        priorityColor.copy(alpha = 0.35f)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        borderColor = finalBorderColor
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleCompletion,
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .then(
                            if (task.isCompleted) {
                                Modifier.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            } else {
                                Modifier.border(2.dp, priorityColor.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitleText = buildString {
                    append(task.dueTime)
                    append(" • ")
                    append(task.category.name.lowercase().replaceFirstChar { it.uppercase() })
                    append(" • ")
                    append(task.priority.name.lowercase().replaceFirstChar { it.uppercase() })
                    if (task.recurrenceType != RecurrenceType.NONE) {
                        append(" • 🔁 ")
                        append(task.recurrenceType.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                )

                if (task.subTasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val completedCount = task.subTasks.count { it.isCompleted }
                    val totalCount = task.subTasks.size
                    val progressFraction = completedCount.toFloat() / totalCount
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier.width(60.dp).height(4.dp),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                        Text(
                            text = "$completedCount/$totalCount subtasks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                        )
                    }
                }

                if (task.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        task.tags.forEach { tag ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (!task.isCompleted && countdownText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = if (countdownText == "Overdue") {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (countdownText == "Overdue") {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (countdownText == "Overdue") "Overdue" else "Remaining: $countdownText",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (countdownText == "Overdue") {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                        }
                    }
                }
            }

            if (!task.isCompleted) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (com.example.ui.theme.LocalIsDark.current) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, if (com.example.ui.theme.LocalIsDark.current) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.8f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Reminders",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

fun getExactDueTimeInMillis(dueDate: Long, dueTime: String): Long {
    return com.example.util.DateTimeUtils.getExactDueTimeInMillis(dueDate, dueTime)
}

fun getCountdownString(dueDate: Long, dueTime: String): String {
    val targetTime = getExactDueTimeInMillis(dueDate, dueTime)
    val now = System.currentTimeMillis()
    val difference = targetTime - now
    if (difference <= 0) {
        return "Overdue"
    }

    val seconds = (difference / 1000) % 60
    val minutes = (difference / (1000 * 60)) % 60
    val hours = (difference / (1000 * 60 * 60)) % 24
    val days = difference / (1000 * 60 * 60 * 24)

    return buildString {
        if (days > 0) append("${days}d ")
        if (hours > 0 || days > 0) append("${hours}h ")
        if (minutes > 0 || hours > 0 || days > 0) append("${minutes}m ")
        append("${seconds}s")
    }
}
