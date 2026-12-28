package com.projeto180.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!Storage.alarmsEnabled(context)) return
        val index = intent.getIntExtra("index", -1)
        if (index !in RoutineData.tasks.indices) return

        val task = RoutineData.tasks[index]
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "projeto180_reminders"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Lembretes do Projeto 180", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Avisos dos horários da sua rotina"
                enableVibration(true)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }

        val openApp = PendingIntent.getActivity(
            context, 900, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val workout = RoutineData.workoutFor(today)
        val content = if (index == 10 && workout == null) {
            "Hoje é recuperação. Caminhada leve ou descanso; cuide do sono e da alimentação."
        } else if (index == 10 && workout != null) {
            "Treino ${workout.code}: ${workout.focus}. Abra o app para conferir os exercícios."
        } else task.detail

        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("${task.time} • ${task.title}")
            .setContentText(content)
            .setStyle(Notification.BigTextStyle().bigText("$content\n\nPOR QUÊ? ${task.reason}"))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        manager.notify(100 + index, notification)

        scheduleNext(context, index)
    }

    private fun scheduleNext(context: Context, index: Int) {
        val task = RoutineData.tasks[index]
        val parts = task.time.split(":")
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            set(Calendar.MINUTE, parts[1].toInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis

        val pending = PendingIntent.getBroadcast(
            context, index,
            Intent(context, AlarmReceiver::class.java).putExtra("index", index),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) return
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
            else manager.setExact(AlarmManager.RTC_WAKEUP, next, pending)
        } catch (_: SecurityException) {
            // O usuário pode revogar a permissão de alarmes exatos nas configurações do Android.
        }
    }
}
