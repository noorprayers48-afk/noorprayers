package com.noorprayer.android.worker

import android.content.Context
import androidx.work.*
import com.noorprayer.android.alarm.PrayerAlarmScheduler
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.android.verification.TrustedTimetableVerifier
import com.noorprayer.android.widget.NoorPrayerWidget
import java.util.concurrent.TimeUnit

/**
 * WorkManager periodic daily refresh job:
 * 1. Recomputes the 30-day rolling schedule from cached GPS/manual location & settings.
 * 2. Cancels outdated alarms and schedules fresh exact alarms for all 5 daily prayers.
 * 3. Compares today's calculated timetable against AlAdhan API when online (notifying on disagreement).
 * 4. Updates the Home Screen Glance Widget.
 */
class DailyPrayerRefreshWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val store = SettingsDataStore(applicationContext)
            val settings = store.getCurrentSettings()

            val today = SettingsDataStore.computeScheduleForDay(settings, 0)
            // Always prepare 30-day rolling schedule offline
            SettingsDataStore.computeRolling30Days(settings)

            // Reschedule all 5 prayer alarms & cancel outdated ones
            PrayerAlarmScheduler.rescheduleAll(applicationContext, settings)

            // Verify against trusted timetable API when network is available
            val report = TrustedTimetableVerifier.verifyTodaySchedule(applicationContext, settings, today)
            store.saveVerificationReport(report)

            NoorPrayerWidget.updateWidgets(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "noor_prayer_daily_refresh_work"

        fun schedulePeriodicDailyRefresh(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyPrayerRefreshWorker>(24, TimeUnit.HOURS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun runImmediateRefresh(context: Context) {
            val request = OneTimeWorkRequestBuilder<DailyPrayerRefreshWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "noor_prayer_immediate_refresh",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
