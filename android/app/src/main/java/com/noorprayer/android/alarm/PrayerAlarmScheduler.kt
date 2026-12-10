package com.noorprayer.android.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.shared.model.*
import java.util.Calendar
import java.util.TimeZone

/**
 * Deterministic AlarmManager scheduler for all 5 daily prayers,
 * 5-minute pre-prayer Hadith reminders, midnight rollover, and alarm verification audit.
 */
object PrayerAlarmScheduler {

    private val obligatoryPrayers = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )

    fun canScheduleExact(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun rescheduleAll(context: Context, settings: UserSettings): AlarmScheduleAudit {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllPrayerAlarms(context, alarmManager)

        val now = System.currentTimeMillis()
        val exactAllowed = canScheduleExact(context)

        val todaySchedule = SettingsDataStore.computeScheduleForDay(settings, 0)
        val tomorrowSchedule = SettingsDataStore.computeScheduleForDay(settings, 1)

        // Schedule today and tomorrow to guarantee uninterrupted 24h+ coverage without duplicate request codes
        val schedules = listOf(0 to todaySchedule, 1 to tomorrowSchedule)
        for ((dayOffset, schedule) in schedules) {
            for (prayer in obligatoryPrayers) {
                val entry = schedule.entryFor(prayer)
                if (entry.epochMillis > now) {
                    val prayerIntent = buildPendingIntent(
                        context = context,
                        action = PrayerAlarmReceiver.ACTION_PRAYER_TIME,
                        prayer = prayer,
                        requestCode = requestCodeFor(PrayerAlarmReceiver.ACTION_PRAYER_TIME, prayer, dayOffset)
                    )
                    scheduleAlarmCompat(alarmManager, entry.epochMillis, prayerIntent, exactAllowed)
                }

                if (settings.notifications.prePrayerReminderEnabled) {
                    val preMillis = entry.epochMillis - settings.notifications.prePrayerMinutesBefore * 60_000L
                    if (preMillis > now) {
                        val preIntent = buildPendingIntent(
                            context = context,
                            action = PrayerAlarmReceiver.ACTION_PRE_PRAYER_HADITH,
                            prayer = prayer,
                            requestCode = requestCodeFor(PrayerAlarmReceiver.ACTION_PRE_PRAYER_HADITH, prayer, dayOffset)
                        )
                        scheduleAlarmCompat(alarmManager, preMillis, preIntent, exactAllowed)
                    }
                }
            }
        }

        // Schedule daily midnight rollover refresh (00:01 local city timezone)
        scheduleMidnightRollover(context, alarmManager, settings, now)

        if (settings.notifications.dailyReminderEnabled) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
            }
            val dailyIntent = PendingIntent.getBroadcast(
                context,
                9001,
                Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = PrayerAlarmReceiver.ACTION_DAILY_REMINDER
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, dailyIntent)
        }

        return auditScheduledAlarms(context, settings, now, todaySchedule, tomorrowSchedule, exactAllowed)
    }

    fun auditScheduledAlarms(
        context: Context,
        settings: UserSettings,
        now: Long = System.currentTimeMillis(),
        todaySchedule: DailyPrayerSchedule = SettingsDataStore.computeScheduleForDay(settings, 0),
        tomorrowSchedule: DailyPrayerSchedule = SettingsDataStore.computeScheduleForDay(settings, 1),
        exactAllowed: Boolean = canScheduleExact(context)
    ): AlarmScheduleAudit {
        val infos = obligatoryPrayers.map { prayer ->
            val todayEntry = todaySchedule.entryFor(prayer)
            val useTomorrow = todayEntry.epochMillis <= now
            val targetEntry = if (useTomorrow) tomorrowSchedule.entryFor(prayer) else todayEntry
            val dayOffset = if (useTomorrow) 1 else 0
            val reqCode = requestCodeFor(PrayerAlarmReceiver.ACTION_PRAYER_TIME, prayer, dayOffset)

            val existing = PendingIntent.getBroadcast(
                context,
                reqCode,
                Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = PrayerAlarmReceiver.ACTION_PRAYER_TIME
                    putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, prayer.name)
                },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )

            ScheduledPrayerAlarmInfo(
                prayer = prayer,
                triggerEpochMillis = targetEntry.epochMillis,
                isScheduled = existing != null,
                isExact = exactAllowed,
                requestCode = reqCode
            )
        }

        val allScheduled = infos.all { it.isScheduled }
        val status = when {
            allScheduled && exactAllowed -> AlarmAuditStatus.ALL_FIVE_EXACT_SCHEDULED
            allScheduled -> AlarmAuditStatus.ALL_FIVE_INEXACT_FALLBACK
            else -> AlarmAuditStatus.PARTIAL_OR_MISSING
        }

        return AlarmScheduleAudit(
            status = status,
            canScheduleExact = exactAllowed,
            lastAuditedEpochMillis = now,
            prayerAlarms = infos,
            duplicatesPrevented = true
        )
    }

    private fun scheduleMidnightRollover(
        context: Context,
        alarmManager: AlarmManager,
        settings: UserSettings,
        now: Long
    ) {
        val tz = TimeZone.getTimeZone(settings.location.timezoneId)
        val cal = Calendar.getInstance(tz).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= now) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        val midnightIntent = PendingIntent.getBroadcast(
            context,
            9002,
            Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_MIDNIGHT_REFRESH
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, midnightIntent)
    }

    /**
     * Developer Test Mode: Schedules a simulated pre-prayer Hadith in 2s
     * and simulated short Adhan prayer arrival in 7s (works with screen locked).
     */
    fun triggerTestSimulation(context: Context, prayer: PrayerName = PrayerName.DHUHR) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val exactAllowed = canScheduleExact(context)
        val now = System.currentTimeMillis()

        val hadithIntent = buildPendingIntent(
            context, PrayerAlarmReceiver.ACTION_PRE_PRAYER_HADITH, prayer, 9901
        )
        val adhanIntent = buildPendingIntent(
            context, PrayerAlarmReceiver.ACTION_PRAYER_TIME, prayer, 9902
        )

        scheduleAlarmCompat(alarmManager, now + 2_000L, hadithIntent, exactAllowed)
        scheduleAlarmCompat(alarmManager, now + 7_000L, adhanIntent, exactAllowed)
    }

    fun cancelAllPrayerAlarms(context: Context, alarmManager: AlarmManager) {
        for (dayOffset in 0..1) {
            for (prayer in obligatoryPrayers) {
                val pIntent = buildPendingIntent(
                    context, PrayerAlarmReceiver.ACTION_PRAYER_TIME, prayer,
                    requestCodeFor(PrayerAlarmReceiver.ACTION_PRAYER_TIME, prayer, dayOffset)
                )
                alarmManager.cancel(pIntent)
                pIntent.cancel()

                val hIntent = buildPendingIntent(
                    context, PrayerAlarmReceiver.ACTION_PRE_PRAYER_HADITH, prayer,
                    requestCodeFor(PrayerAlarmReceiver.ACTION_PRE_PRAYER_HADITH, prayer, dayOffset)
                )
                alarmManager.cancel(hIntent)
                hIntent.cancel()
            }
        }
    }

    private fun scheduleAlarmCompat(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        exactAllowed: Boolean
    ) {
        if (exactAllowed) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun buildPendingIntent(
        context: Context,
        action: String,
        prayer: PrayerName,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            this.action = action
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER, prayer.name)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCodeFor(action: String, prayer: PrayerName, dayOffset: Int): Int {
        val base = if (action == PrayerAlarmReceiver.ACTION_PRAYER_TIME) 1000 else 2000
        return base + dayOffset * 100 + prayer.ordinal
    }
}
