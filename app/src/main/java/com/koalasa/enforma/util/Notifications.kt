package com.koalasa.enforma.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.koalasa.enforma.MainActivity
import com.koalasa.enforma.R
import com.koalasa.enforma.data.AppSettings
import com.koalasa.enforma.data.WorkoutRepository
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object ReminderScheduler {
    const val CHANNEL_ID = "enforma_recordatorios"
    const val HYDRATION_CHANNEL_ID = "enforma_hidratacion"
    private const val REQUEST_BASE = 400
    private const val HYDRATION_REQUEST = 900

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de entrenamiento",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Avisos diarios para no saltarte tu sesión"
                enableVibration(true)
            }
            manager?.createNotificationChannel(channel)
            val hydrationChannel = NotificationChannel(
                HYDRATION_CHANNEL_ID,
                "Recordatorios de hidratación",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Avisos periódicos para beber agua"
                enableVibration(true)
            }
            manager?.createNotificationChannel(hydrationChannel)
        }
    }

    fun showTest(context: Context) {
        createChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_dumbbell)
            .setContentTitle("Aviso de prueba")
            .setContentText("Así se verán tus recordatorios de entrenamiento.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(101, notification)
        } catch (_: SecurityException) {
        }
    }

    fun showHydrationTest(context: Context) {
        showHydrationNotification(
            context,
            103,
            "Aviso de hidratación de prueba",
            "Así se verán tus recordatorios para beber agua.",
        )
    }

    internal fun showHydrationNotification(context: Context, id: Int, title: String, text: String) {
        createChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, HYDRATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_dumbbell)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
        }
    }

    fun schedule(context: Context, settings: AppSettings) {
        createChannel(context)
        cancel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        if (settings.remindersEnabled && settings.reminderDays.isNotEmpty()) {
            settings.reminderDays.forEach { dayIndex ->
                if (dayIndex !in 0..6) return@forEach
                val calendar = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, dayIndex + Calendar.MONDAY)
                    set(Calendar.HOUR_OF_DAY, settings.reminderHour.coerceIn(0, 23))
                    set(Calendar.MINUTE, settings.reminderMinute.coerceIn(0, 59))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (calendar.timeInMillis <= now) calendar.add(Calendar.WEEK_OF_YEAR, 1)
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("day", dayIndex)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    REQUEST_BASE + dayIndex,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                try {
                    alarmManager.setInexactRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        AlarmManager.INTERVAL_DAY * 7,
                        pendingIntent,
                    )
                } catch (_: SecurityException) {
                }
            }
        }
        scheduleHydration(context, alarmManager, settings.hydrationReminderMinutes, now)
    }

    private fun scheduleHydration(context: Context, alarmManager: AlarmManager, minutes: Int, now: Long) {
        if (minutes <= 0) return
        val interval = minutes * 60_000L
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            HYDRATION_REQUEST,
            Intent(context, HydrationReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                now + interval,
                interval,
                pendingIntent,
            )
        } catch (_: SecurityException) {
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        (0..6).forEach { dayIndex ->
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_BASE + dayIndex,
                Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarmManager.cancel(pendingIntent)
        }
        val hydrationPendingIntent = PendingIntent.getBroadcast(
            context,
            HYDRATION_REQUEST,
            Intent(context, HydrationReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(hydrationPendingIntent)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.createChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_dumbbell)
            .setContentTitle("¡Hora de ponerse en forma!")
            .setContentText("Tu entrenamiento de hoy te está esperando.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Tu entrenamiento de hoy te está esperando. Diez minutos también cuentan.")
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(100, notification)
        } catch (_: SecurityException) {
        }
    }
}

class HydrationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.showHydrationNotification(
            context.applicationContext,
            102,
            "¡Hora de hidratarte!",
            "Bebe un vaso de agua. Tu cuerpo te lo agradecerá.",
        )
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.LOCKED_BOOT_COMPLETED"
        ) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = WorkoutRepository(context.applicationContext)
                val settings = repository.appData.first().settings
                ReminderScheduler.schedule(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
