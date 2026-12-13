package com.monoclock.app.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.monoclock.app.MainActivity
import com.monoclock.app.data.AlarmItem
import com.monoclock.app.util.TimeFormatters

object AlarmScheduler {

    const val CHANNEL_ID = "monoclock_alarm_channel"
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_ALARM_HOUR = "extra_alarm_hour"
    const val EXTRA_ALARM_MINUTE = "extra_alarm_minute"

    fun ensureNotificationChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MonoClock Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Active alarm and timer alerts"
                enableVibration(true)
                setSound(null, null)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, alarm: AlarmItem) {
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            return
        }
        val triggerAt = TimeFormatters.computeNextAlarmTriggerMillis(
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDays = alarm.repeatDays
        )
        scheduleExact(
            context = context,
            alarmId = alarm.id,
            triggerAtMillis = triggerAt,
            label = alarm.label.ifBlank { "Alarm" },
            hour = alarm.hour,
            minute = alarm.minute
        )
    }

    fun scheduleSnooze(context: Context, alarmId: Int, label: String, minutes: Int = 10) {
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        scheduleExact(
            context = context,
            alarmId = alarmId,
            triggerAtMillis = triggerAt,
            label = if (label.isBlank()) "Snoozed Alarm" else "$label (Snooze)",
            hour = -1,
            minute = -1
        )
    }

    private fun scheduleExact(
        context: Context,
        alarmId: Int,
        triggerAtMillis: Long,
        label: String,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, label)
            putExtra(EXTRA_ALARM_HOUR, hour)
            putExtra(EXTRA_ALARM_MINUTE, minute)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            alarmId + 50000,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            alarmManager.setAlarmClock(info, pendingIntent)
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
