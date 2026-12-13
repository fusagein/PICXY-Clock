package com.monoclock.app.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.monoclock.app.R
import com.monoclock.app.data.ClockStorage

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmScheduler.ensureNotificationChannel(context)

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        val wakeLock = try {
            pm.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "MonoClock:AlertWakeLock"
            ).apply { acquire(8_000L) }
        } catch (_: Exception) {
            pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MonoClock:AlertPartialWake")
                .apply { acquire(8_000L) }
        }

        try {
            val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, 0)
            val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
            val isTimer = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TIMER, false)

            if (!isTimer) {
                val storage = ClockStorage(context)
                val alarms = storage.loadAlarms()
                val matched = alarms.find { it.id == alarmId }
                if (matched != null) {
                    if (matched.repeatDays.isNotEmpty()) {
                        AlarmScheduler.schedule(context, matched)
                    } else {
                        val updated = alarms.map { if (it.id == alarmId) it.copy(enabled = false) else it }
                        storage.saveAlarms(updated)
                    }
                }
            }

            val fullScreenIntent = Intent(context, AlarmAlertActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NO_USER_ACTION
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                putExtra(AlarmScheduler.EXTRA_IS_TIMER, isTimer)
            }
            val fullScreenPending = PendingIntent.getActivity(
                context,
                alarmId + 10000,
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, AlarmScheduler.CHANNEL_ID)
                .setSmallIcon(if (isTimer) R.drawable.ic_tabler_hourglass else R.drawable.ic_tabler_alarm)
                .setContentTitle(if (isTimer) "PICXY Clock Timer" else "PICXY Clock Alarm")
                .setContentText(label)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(true)
                .setFullScreenIntent(fullScreenPending, true)
                .setContentIntent(fullScreenPending)
                .build()

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(alarmId + 20000, notification)

            try {
                context.startActivity(fullScreenIntent)
            } catch (_: Exception) {
                // Full-screen intent notification triggers automatically on lock screen
            }
        } finally {
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }
}
