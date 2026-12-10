package com.noorprayer.android.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.noorprayer.android.MainActivity
import com.noorprayer.android.alarm.PrayerAlarmReceiver
import com.noorprayer.shared.i18n.stringsFor
import com.noorprayer.shared.model.*

object NotificationHelper {

    const val CHANNEL_ADHAN = "noor_prayer_adhan"
    const val CHANNEL_HADITH = "noor_prayer_hadith"
    const val CHANNEL_DAILY = "noor_prayer_daily"
    const val CHANNEL_VERIFICATION = "noor_prayer_verification"

    const val NOTIF_ID_ADHAN = 1001
    const val NOTIF_ID_HADITH = 1002
    const val NOTIF_ID_DAILY = 1003
    const val NOTIF_ID_VERIFICATION = 1004

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            "Prayer Times & Short Adhan",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when each daily prayer time arrives and plays short Adhan."
            setSound(null, null) // Audio is managed by AdhanPlaybackService MediaPlayer
        }

        val hadithChannel = NotificationChannel(
            CHANNEL_HADITH,
            "Pre-Prayer Hadith Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Shows an authentic Hadith reminder 5 minutes before prayer."
        }

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY,
            "Daily Islamic Reminder",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Daily Dua and spiritual remembrance."
        }

        val verifyChannel = NotificationChannel(
            CHANNEL_VERIFICATION,
            "Prayer Timetable Verification",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifies when calculated prayer times differ from external timetable sources."
        }

        manager.createNotificationChannel(adhanChannel)
        manager.createNotificationChannel(hadithChannel)
        manager.createNotificationChannel(dailyChannel)
        manager.createNotificationChannel(verifyChannel)
    }

    fun buildAdhanPlaybackNotification(
        context: Context,
        prayer: PrayerName,
        language: AppLanguage,
        cityName: String
    ) = run {
        val strings = stringsFor(language)
        val openAppIntent = PendingIntent.getActivity(
            context,
            10,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            11,
            Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_STOP_ADHAN
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("${strings.prayerLabel(prayer)} — ${strings.adhanPlayingTitle}")
            .setContentText(cityName)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openAppIntent)
            .addAction(android.R.drawable.ic_media_pause, strings.stopAdhanAction, stopIntent)
            .setAutoCancel(true)
            .build()
    }

    fun showPrayerArrivingSilentNotification(
        context: Context,
        prayer: PrayerName,
        language: AppLanguage,
        cityName: String
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val strings = stringsFor(language)
        val openIntent = PendingIntent.getActivity(
            context, 20, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(strings.prayerLabel(prayer))
            .setContentText(cityName)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIF_ID_ADHAN, notif)
    }

    fun showPrePrayerHadithNotification(
        context: Context,
        prayer: PrayerName,
        hadith: HadithReminder,
        minutesBefore: Int,
        language: AppLanguage
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val strings = stringsFor(language)
        val prayerTitle = strings.prayerLabel(prayer)
        val translation = if (language == AppLanguage.BENGALI) hadith.bengali else hadith.english
        val ref = if (language == AppLanguage.BENGALI) hadith.referenceBn else hadith.referenceEn

        val body = buildString {
            if (hadith.arabic.isNotBlank()) {
                append(hadith.arabic)
                append("\n\n")
            }
            append(translation)
            append("\n— ")
            append(ref)
        }

        val openIntent = PendingIntent.getActivity(
            context, 21, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_HADITH)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("$prayerTitle (${minutesBefore}m) — ${strings.prePrayerHadithTitle}")
            .setContentText(translation)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_HADITH, notif)
    }

    fun showDailyReminderNotification(
        context: Context,
        dua: DailyDua,
        language: AppLanguage
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val title = if (language == AppLanguage.BENGALI) dua.titleBn else dua.titleEn
        val body = if (language == AppLanguage.BENGALI) dua.bengali else dua.english

        val notif = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${dua.arabic}\n\n$body\n(${dua.reference})"))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_DAILY, notif)
    }

    fun showVerificationDiscrepancyNotification(
        context: Context,
        report: TimetableVerificationReport,
        language: AppLanguage
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        val title = if (language == AppLanguage.BENGALI) {
            "নামাযের সময়সূচিতে পার্থক্য পাওয়া গেছে"
        } else {
            "Prayer Timetable Discrepancy Detected"
        }
        val body = if (language == AppLanguage.BENGALI) report.summaryMessageBn else report.summaryMessageEn
        val openIntent = PendingIntent.getActivity(
            context, 25, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_VERIFICATION)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_VERIFICATION, notif)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
