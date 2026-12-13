package com.monoclock.app.alarm

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.monoclock.app.MainActivity
import com.monoclock.app.data.AlarmItem
import com.monoclock.app.util.TimeFormatters

object AlarmScheduler {

    const val CHANNEL_ID = "monoclock_alarm_channel_v2"
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_ALARM_HOUR = "extra_alarm_hour"
    const val EXTRA_ALARM_MINUTE = "extra_alarm_minute"
    const val EXTRA_IS_TIMER = "extra_is_timer"
    const val EXTRA_IS_PREVIEW = "extra_is_preview"
    const val TIMER_ALARM_ID = 990001

    fun ensureNotificationChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PICXY Clock Alarms & Timers",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen alarm and timer alerts"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableVibration(true)
                setBypassDnd(true)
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
            minute = alarm.minute,
            isTimer = false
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
            minute = -1,
            isTimer = false
        )
    }

    fun scheduleTimer(context: Context, durationMs: Long, label: String = "Timer Complete") {
        val triggerAt = System.currentTimeMillis() + durationMs.coerceAtLeast(1000L)
        scheduleExact(
            context = context,
            alarmId = TIMER_ALARM_ID,
            triggerAtMillis = triggerAt,
            label = label,
            hour = -1,
            minute = -1,
            isTimer = true
        )
    }

    fun cancelTimer(context: Context) {
        cancel(context, TIMER_ALARM_ID)
    }

    private fun scheduleExact(
        context: Context,
        alarmId: Int,
        triggerAtMillis: Long,
        label: String,
        hour: Int,
        minute: Int,
        isTimer: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, label)
            putExtra(EXTRA_ALARM_HOUR, hour)
            putExtra(EXTRA_ALARM_MINUTE, minute)
            putExtra(EXTRA_IS_TIMER, isTimer)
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
