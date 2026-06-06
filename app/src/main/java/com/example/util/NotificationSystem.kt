package com.example.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Task
import java.util.Calendar
import java.util.TimeZone

class TaskNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Task Reminder"
        val description = intent.getStringExtra("description") ?: ""
        val taskId = intent.getStringExtra("taskId") ?: ""

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "task_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Task Reminders", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("taskId", taskId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, taskId.hashCode(), activityIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Draw a beautiful circular gradient logo with checked icon programmatically
        val largeIconBitmap = try {
            val size = 128
            val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            
            // Draw a beautiful gradient background matching the app theme
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
            }
            val gradient = android.graphics.LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                android.graphics.Color.parseColor("#06B6D4"),
                android.graphics.Color.parseColor("#8B5CF6"),
                android.graphics.Shader.TileMode.CLAMP
            )
            paint.shader = gradient
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
            
            // Draw a thick white check icon inside
            paint.shader = null
            paint.color = android.graphics.Color.WHITE
            paint.strokeWidth = 12f
            paint.style = android.graphics.Paint.Style.STROKE
            paint.strokeCap = android.graphics.Paint.Cap.ROUND
            paint.strokeJoin = android.graphics.Paint.Join.ROUND
            
            val path = android.graphics.Path().apply {
                moveTo(size * 0.32f, size * 0.52f)
                lineTo(size * 0.46f, size * 0.66f)
                lineTo(size * 0.72f, size * 0.36f)
            }
            canvas.drawPath(path, paint)
            bitmap
        } catch (e: Exception) {
            null
        }

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Guard against adaptive icon crash
            .setContentTitle(title)
            .setContentText(description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(description))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (largeIconBitmap != null) {
            notificationBuilder.setLargeIcon(largeIconBitmap)
        }

        notificationManager.notify(taskId.hashCode(), notificationBuilder.build())
    }
}

object DateTimeUtils {
    fun getExactDueTimeInMillis(dueDate: Long, dueTime: String): Long {
        // Read year, month, day in UTC to avoid device local offset shifts
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dueDate
        }

        val timeParts = dueTime.split(":")
        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

        val finalCalendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, utcCalendar.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCalendar.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCalendar.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return finalCalendar.timeInMillis
    }
}

object NotificationHelper {
    fun scheduleNotification(context: Context, taskId: String, title: String, description: String, timeInMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskNotificationReceiver::class.java).apply {
            putExtra("taskId", taskId)
            putExtra("title", title)
            putExtra("description", description)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, taskId.hashCode(), intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use Alarm Clock as first choice for perfect immediate delivery without any permission constraints
        try {
            val alarmClockInfo = AlarmManager.AlarmClockInfo(timeInMillis, pendingIntent)
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } catch (e: Exception) {
            // Fallback for secure exact alarm configuration
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                }
            } catch (ex: Exception) {
                // Absolute fallback to normal alarm
                alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        }
    }

    fun cancelNotification(context: Context, taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, taskId.hashCode(), intent, 
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleTaskNotification(context: Context, task: Task) {
        if (task.isCompleted || task.id.isEmpty()) return

        val targetTime = DateTimeUtils.getExactDueTimeInMillis(task.dueDate, task.dueTime)
        val now = System.currentTimeMillis()

        var scheduledTime = targetTime
        var shouldSchedule = false

        if (targetTime > now) {
            shouldSchedule = true
        } else {
            // Check if user set the due time to the current minute (vital for instant testing feedback)
            val nowCalendar = Calendar.getInstance()
            val targetCalendar = Calendar.getInstance().apply { timeInMillis = targetTime }
            
            val isSameMinute = nowCalendar.get(Calendar.YEAR) == targetCalendar.get(Calendar.YEAR) &&
                               nowCalendar.get(Calendar.DAY_OF_YEAR) == targetCalendar.get(Calendar.DAY_OF_YEAR) &&
                               nowCalendar.get(Calendar.HOUR_OF_DAY) == targetCalendar.get(Calendar.HOUR_OF_DAY) &&
                               nowCalendar.get(Calendar.MINUTE) == targetCalendar.get(Calendar.MINUTE)

            if (isSameMinute) {
                // Schedule countdown alarm to go off 3 seconds from now to instantly show visual success
                scheduledTime = now + 3000
                shouldSchedule = true
            }
        }

        if (shouldSchedule) {
            val (motivationalTitle, motivationalDesc) = NotificationMessageGenerator.generateMotivationalNotification(task)
            scheduleNotification(
                context = context,
                taskId = task.id,
                title = motivationalTitle,
                description = motivationalDesc,
                timeInMillis = scheduledTime
            )
        }
    }
}

object NotificationMessageGenerator {
    fun generateMotivationalNotification(task: Task): Pair<String, String> {
        val title = when (task.priority) {
            com.example.data.model.Priority.HIGH -> "⚡ priority focus: ${task.title}"
            com.example.data.model.Priority.MEDIUM -> "🎯 laser lock-in: ${task.title}"
            com.example.data.model.Priority.LOW -> "🌱 gentle win: ${task.title}"
        }

        val templates = when (task.category) {
            com.example.data.model.Category.WORK -> listOf(
                "Let's crush this work milestone! One small step now means total freedom later. 🚀 You've got this!",
                "Success doesn't build itself—but you are building it right now! Let's get this WORK goal checked off. 💼",
                "Ready to rule your workday? Finish this task right now and feel unstoppable! ⭐"
            )
            com.example.data.model.Category.STUDY -> listOf(
                "Level up your mind! 🧠 Taking action on this now is an investment in your wisdom database. Let's study!",
                "Information is power, but actions create brilliance. Let's crush this study session! 📚✨",
                "Lock in, block distractions, and show yourself what you are truly capable of! Let's go! 🎯"
            )
            com.example.data.model.Category.PERSONAL -> listOf(
                "This is your life, your goals, your rules! 🌟 Make yourself proud by finishing this personal win now.",
                "Small daily actions compound into spectacular results. Let's tick this off and build momentum! 💪",
                "Clear task, clear mind, clear path to happiness. Take 2 minutes to lock this in! 🍀"
            )
            com.example.data.model.Category.HEALTH -> listOf(
                "Your health is your greatest wealth! ❤️ This wellness task is a gift to your future self. Let's do it!",
                "Breathe in deep, focus, and let's make this vital health habit happen. You're worth it! 🏃‍♂️🌟",
                "Every positive choice ripples throughout your day. Let's tackle this wellness task with passion! 🔋"
            )
            com.example.data.model.Category.OTHER -> listOf(
                "A clean list makes a massive difference! Let's blow right through this task and feel amazing! 🚀",
                "No hesitation, no procrastination—just pure, satisfying accomplishment! Let's conquer this! ✨",
                "Consistency is your ultimate superpower! Tick this box and watch your motivation soar! 🔥"
            )
        }

        val index = if (task.id.isNotEmpty()) {
            Math.abs(task.id.hashCode()) % templates.size
        } else {
            (0 until templates.size).random()
        }
        val motivationalMsg = templates[index]

        val description = if (task.description.isNotBlank()) {
            "📝 \"${task.description}\"\n\n$motivationalMsg"
        } else {
            motivationalMsg
        }

        return Pair(title, description)
    }
}
