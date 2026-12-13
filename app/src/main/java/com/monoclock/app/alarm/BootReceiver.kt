package com.monoclock.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.monoclock.app.data.ClockStorage

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val storage = ClockStorage(context)
            storage.loadAlarms()
                .filter { it.enabled }
                .forEach { AlarmScheduler.schedule(context, it) }
        }
    }
}
