package com.noorprayer.android.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.noorprayer.android.audio.AdhanPlaybackService
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.android.notifications.NotificationHelper
import com.noorprayer.android.widget.NoorPrayerWidget
import com.noorprayer.shared.data.IslamicContentRepository
import com.noorprayer.shared.model.PrayerName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val action = intent.action ?: return pendingResult.finish()

        if (action == ACTION_STOP_ADHAN) {
            AdhanPlaybackService.stopAdhan(context)
            pendingResult.finish()
            return
        }

        val prayerStr = intent.getStringExtra(EXTRA_PRAYER) ?: PrayerName.DHUHR.name
        val prayer = runCatching { PrayerName.valueOf(prayerStr) }.getOrDefault(PrayerName.DHUHR)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = SettingsDataStore(context.applicationContext)
                val settings = store.getCurrentSettings()
                val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

                when (action) {
                    ACTION_PRAYER_TIME -> {
                        if (settings.notifications.isAdhanEnabled(prayer)) {
                            AdhanPlaybackService.startAdhan(context.applicationContext, prayer, settings)
                        } else if (settings.notifications.arrivingNotificationEnabled) {
                            NotificationHelper.showPrayerArrivingSilentNotification(
                                context.applicationContext,
                                prayer,
                                settings.language,
                                settings.location.cityName
                            )
                        }
                        PrayerAlarmScheduler.rescheduleAll(context.applicationContext, settings)
                        NoorPrayerWidget.updateWidgets(context.applicationContext)
                    }

                    ACTION_PRE_PRAYER_HADITH -> {
                        if (settings.notifications.prePrayerReminderEnabled &&
                            settings.notifications.upcomingNotificationEnabled
                        ) {
                            val hadith = IslamicContentRepository.hadithForPrayer(prayer, dayOfYear)
                            NotificationHelper.showPrePrayerHadithNotification(
                                context = context.applicationContext,
                                prayer = prayer,
                                hadith = hadith,
                                minutesBefore = settings.notifications.prePrayerMinutesBefore,
                                language = settings.language
                            )
                        }
                    }

                    ACTION_DAILY_REMINDER -> {
                        if (settings.notifications.dailyReminderEnabled) {
                            val duas = IslamicContentRepository.dailyDuas
                            val dua = duas[dayOfYear % duas.size]
                            NotificationHelper.showDailyReminderNotification(
                                context.applicationContext,
                                dua,
                                settings.language
                            )
                        }
                        PrayerAlarmScheduler.rescheduleAll(context.applicationContext, settings)
                    }

                    ACTION_MIDNIGHT_REFRESH -> {
                        val today = SettingsDataStore.computeScheduleForDay(settings, 0)
                        SettingsDataStore.computeRolling30Days(settings)
                        PrayerAlarmScheduler.rescheduleAll(context.applicationContext, settings)
                        store.markOfflineScheduleUpdated()
                        com.noorprayer.android.worker.DailyPrayerRefreshWorker.runImmediateRefresh(context.applicationContext)
                        NoorPrayerWidget.updateWidgets(context.applicationContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_PRAYER_TIME = "com.noorprayer.android.ACTION_PRAYER_TIME"
        const val ACTION_PRE_PRAYER_HADITH = "com.noorprayer.android.ACTION_PRE_PRAYER_HADITH"
        const val ACTION_DAILY_REMINDER = "com.noorprayer.android.ACTION_DAILY_REMINDER"
        const val ACTION_MIDNIGHT_REFRESH = "com.noorprayer.android.ACTION_MIDNIGHT_REFRESH"
        const val ACTION_STOP_ADHAN = "com.noorprayer.android.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER = "extra_prayer"
    }
}
