package com.noorprayer.android.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.android.widget.NoorPrayerWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.TimeZone

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = SettingsDataStore(context.applicationContext)
                val settings = store.getCurrentSettings()
                PrayerAlarmScheduler.rescheduleAll(context.applicationContext, settings)
                store.markOfflineScheduleUpdated()
                com.noorprayer.android.worker.DailyPrayerRefreshWorker.schedulePeriodicDailyRefresh(context.applicationContext)
                com.noorprayer.android.worker.DailyPrayerRefreshWorker.runImmediateRefresh(context.applicationContext)
                NoorPrayerWidget.updateWidgets(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class SystemChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = SettingsDataStore(context.applicationContext)
                if (intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
                    val newTz = TimeZone.getDefault().id
                    store.updateSettings { current ->
                        if (current.location.isGps) {
                            current.copy(location = current.location.copy(timezoneId = newTz))
                        } else {
                            current
                        }
                    }
                }
                val settings = store.getCurrentSettings()
                PrayerAlarmScheduler.rescheduleAll(context.applicationContext, settings)
                store.markOfflineScheduleUpdated()
                com.noorprayer.android.worker.DailyPrayerRefreshWorker.runImmediateRefresh(context.applicationContext)
                NoorPrayerWidget.updateWidgets(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
