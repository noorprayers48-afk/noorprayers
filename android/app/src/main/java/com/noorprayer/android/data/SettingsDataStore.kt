package com.noorprayer.android.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.noorprayer.shared.engine.SolarPrayerCalculator
import com.noorprayer.shared.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.TimeZone

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_prayer_prefs")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val IS_GPS = booleanPreferencesKey("is_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val CUSTOM_FAJR_ANGLE = doublePreferencesKey("custom_fajr_angle")
        val CUSTOM_ISHA_ANGLE = doublePreferencesKey("custom_isha_angle")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val ADJ_FAJR = intPreferencesKey("adj_fajr")
        val ADJ_SUNRISE = intPreferencesKey("adj_sunrise")
        val ADJ_DHUHR = intPreferencesKey("adj_dhuhr")
        val ADJ_ASR = intPreferencesKey("adj_asr")
        val ADJ_MAGHRIB = intPreferencesKey("adj_maghrib")
        val ADJ_ISHA = intPreferencesKey("adj_isha")
        val ADHAN_FAJR = booleanPreferencesKey("adhan_fajr")
        val ADHAN_DHUHR = booleanPreferencesKey("adhan_dhuhr")
        val ADHAN_ASR = booleanPreferencesKey("adhan_asr")
        val ADHAN_MAGHRIB = booleanPreferencesKey("adhan_maghrib")
        val ADHAN_ISHA = booleanPreferencesKey("adhan_isha")
        val PRE_PRAYER_ENABLED = booleanPreferencesKey("pre_prayer_enabled")
        val PRE_PRAYER_MINUTES = intPreferencesKey("pre_prayer_minutes")
        val UPCOMING_NOTIF = booleanPreferencesKey("upcoming_notif")
        val ARRIVING_NOTIF = booleanPreferencesKey("arriving_notif")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val SELECTED_VOICE_ID = stringPreferencesKey("selected_adhan_voice_id")
        val SELECTED_FAJR_VOICE_ID = stringPreferencesKey("selected_fajr_voice_id")
        val CUSTOM_AUDIO_URI = stringPreferencesKey("custom_audio_uri")
        val VOLUME_PERCENT = intPreferencesKey("volume_percent")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
        val USE_24H = booleanPreferencesKey("use_24h")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val LAST_SUCCESSFUL_UPDATE = longPreferencesKey("last_successful_update")
        val VERIFY_STATUS = stringPreferencesKey("verify_status")
        val VERIFY_TRUSTED_SOURCE = stringPreferencesKey("verify_trusted_source")
        val VERIFY_SUMMARY_EN = stringPreferencesKey("verify_summary_en")
        val VERIFY_SUMMARY_BN = stringPreferencesKey("verify_summary_bn")
        val VERIFY_MAX_DELTA = intPreferencesKey("verify_max_delta")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val default = UserSettings()
        UserSettings(
            language = enumValueOr(prefs[Keys.LANGUAGE], default.language),
            themeMode = enumValueOr(prefs[Keys.THEME_MODE], default.themeMode),
            location = LocationCoordinate(
                latitude = prefs[Keys.LATITUDE] ?: default.location.latitude,
                longitude = prefs[Keys.LONGITUDE] ?: default.location.longitude,
                cityName = prefs[Keys.CITY_NAME] ?: default.location.cityName,
                countryName = prefs[Keys.COUNTRY_NAME] ?: default.location.countryName,
                timezoneId = prefs[Keys.TIMEZONE_ID] ?: TimeZone.getDefault().id,
                isGps = prefs[Keys.IS_GPS] ?: default.location.isGps
            ),
            calculationMethod = enumValueOr(prefs[Keys.CALC_METHOD], default.calculationMethod),
            customFajrAngle = prefs[Keys.CUSTOM_FAJR_ANGLE] ?: default.customFajrAngle,
            customIshaAngle = prefs[Keys.CUSTOM_ISHA_ANGLE] ?: default.customIshaAngle,
            asrMethod = enumValueOr(prefs[Keys.ASR_METHOD], default.asrMethod),
            highLatitudeRule = enumValueOr(prefs[Keys.HIGH_LAT_RULE], default.highLatitudeRule),
            adjustments = ManualAdjustments(
                fajrMinutes = prefs[Keys.ADJ_FAJR] ?: 0,
                sunriseMinutes = prefs[Keys.ADJ_SUNRISE] ?: 0,
                dhuhrMinutes = prefs[Keys.ADJ_DHUHR] ?: 0,
                asrMinutes = prefs[Keys.ADJ_ASR] ?: 0,
                maghribMinutes = prefs[Keys.ADJ_MAGHRIB] ?: 0,
                ishaMinutes = prefs[Keys.ADJ_ISHA] ?: 0
            ),
            notifications = PrayerNotificationSettings(
                adhanEnabled = mapOf(
                    PrayerName.FAJR to (prefs[Keys.ADHAN_FAJR] ?: true),
                    PrayerName.DHUHR to (prefs[Keys.ADHAN_DHUHR] ?: true),
                    PrayerName.ASR to (prefs[Keys.ADHAN_ASR] ?: true),
                    PrayerName.MAGHRIB to (prefs[Keys.ADHAN_MAGHRIB] ?: true),
                    PrayerName.ISHA to (prefs[Keys.ADHAN_ISHA] ?: true)
                ),
                prePrayerReminderEnabled = prefs[Keys.PRE_PRAYER_ENABLED] ?: true,
                prePrayerMinutesBefore = prefs[Keys.PRE_PRAYER_MINUTES] ?: 5,
                upcomingNotificationEnabled = prefs[Keys.UPCOMING_NOTIF] ?: true,
                arrivingNotificationEnabled = prefs[Keys.ARRIVING_NOTIF] ?: true,
                dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
                selectedAdhanVoiceId = prefs[Keys.SELECTED_VOICE_ID] ?: "nasser_al_qatami",
                selectedFajrVoiceId = prefs[Keys.SELECTED_FAJR_VOICE_ID] ?: "mishary_al_afasy_fajr",
                customAudioUri = prefs[Keys.CUSTOM_AUDIO_URI],
                volumePercent = prefs[Keys.VOLUME_PERCENT] ?: 90,
                vibrateEnabled = prefs[Keys.VIBRATE_ENABLED] ?: true
            ),
            use24HourFormat = prefs[Keys.USE_24H] ?: false
        )
    }

    val tasbeehCountFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.TASBEEH_COUNT] ?: 0
    }

    val verificationReportFlow: Flow<TimetableVerificationReport> = context.dataStore.data.map { prefs ->
        TimetableVerificationReport(
            status = enumValueOr(prefs[Keys.VERIFY_STATUS], VerificationSourceStatus.OFFLINE_CACHED),
            trustedSourceName = prefs[Keys.VERIFY_TRUSTED_SOURCE] ?: "AlAdhan Timetable API",
            lastSuccessfulUpdateMillis = prefs[Keys.LAST_SUCCESSFUL_UPDATE] ?: 0L,
            lastCheckedEpochMillis = prefs[Keys.LAST_SUCCESSFUL_UPDATE] ?: 0L,
            maxDeltaMinutes = prefs[Keys.VERIFY_MAX_DELTA] ?: 0,
            summaryMessageEn = prefs[Keys.VERIFY_SUMMARY_EN]
                ?: "Calculated offline from cached location and astronomical solar settings.",
            summaryMessageBn = prefs[Keys.VERIFY_SUMMARY_BN]
                ?: "সংরক্ষিত অবস্থান ও সোলার ইঞ্জিন থেকে অফলাইনে গণনা করা হয়েছে।"
        )
    }

    suspend fun getCurrentSettings(): UserSettings = settingsFlow.first()

    suspend fun saveVerificationReport(report: TimetableVerificationReport) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VERIFY_STATUS] = report.status.name
            prefs[Keys.VERIFY_TRUSTED_SOURCE] = report.trustedSourceName
            prefs[Keys.LAST_SUCCESSFUL_UPDATE] = report.lastSuccessfulUpdateMillis
            prefs[Keys.VERIFY_SUMMARY_EN] = report.summaryMessageEn
            prefs[Keys.VERIFY_SUMMARY_BN] = report.summaryMessageBn
            prefs[Keys.VERIFY_MAX_DELTA] = report.maxDeltaMinutes
        }
    }

    suspend fun markOfflineScheduleUpdated(timestampMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SUCCESSFUL_UPDATE] = timestampMillis
            if (prefs[Keys.VERIFY_STATUS] == null) {
                prefs[Keys.VERIFY_STATUS] = VerificationSourceStatus.OFFLINE_CACHED.name
            }
        }
    }

    suspend fun saveTasbeehCount(count: Int) {
        context.dataStore.edit { it[Keys.TASBEEH_COUNT] = count }
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val current = getCurrentSettings()
        val updated = transform(current)
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = updated.language.name
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.LATITUDE] = updated.location.latitude
            prefs[Keys.LONGITUDE] = updated.location.longitude
            prefs[Keys.CITY_NAME] = updated.location.cityName
            prefs[Keys.COUNTRY_NAME] = updated.location.countryName
            prefs[Keys.TIMEZONE_ID] = updated.location.timezoneId
            prefs[Keys.IS_GPS] = updated.location.isGps
            prefs[Keys.CALC_METHOD] = updated.calculationMethod.name
            prefs[Keys.CUSTOM_FAJR_ANGLE] = updated.customFajrAngle
            prefs[Keys.CUSTOM_ISHA_ANGLE] = updated.customIshaAngle
            prefs[Keys.ASR_METHOD] = updated.asrMethod.name
            prefs[Keys.HIGH_LAT_RULE] = updated.highLatitudeRule.name
            prefs[Keys.ADJ_FAJR] = updated.adjustments.fajrMinutes
            prefs[Keys.ADJ_SUNRISE] = updated.adjustments.sunriseMinutes
            prefs[Keys.ADJ_DHUHR] = updated.adjustments.dhuhrMinutes
            prefs[Keys.ADJ_ASR] = updated.adjustments.asrMinutes
            prefs[Keys.ADJ_MAGHRIB] = updated.adjustments.maghribMinutes
            prefs[Keys.ADJ_ISHA] = updated.adjustments.ishaMinutes
            prefs[Keys.ADHAN_FAJR] = updated.notifications.isAdhanEnabled(PrayerName.FAJR)
            prefs[Keys.ADHAN_DHUHR] = updated.notifications.isAdhanEnabled(PrayerName.DHUHR)
            prefs[Keys.ADHAN_ASR] = updated.notifications.isAdhanEnabled(PrayerName.ASR)
            prefs[Keys.ADHAN_MAGHRIB] = updated.notifications.isAdhanEnabled(PrayerName.MAGHRIB)
            prefs[Keys.ADHAN_ISHA] = updated.notifications.isAdhanEnabled(PrayerName.ISHA)
            prefs[Keys.PRE_PRAYER_ENABLED] = updated.notifications.prePrayerReminderEnabled
            prefs[Keys.PRE_PRAYER_MINUTES] = updated.notifications.prePrayerMinutesBefore
            prefs[Keys.UPCOMING_NOTIF] = updated.notifications.upcomingNotificationEnabled
            prefs[Keys.ARRIVING_NOTIF] = updated.notifications.arrivingNotificationEnabled
            prefs[Keys.DAILY_REMINDER] = updated.notifications.dailyReminderEnabled
            prefs[Keys.SELECTED_VOICE_ID] = updated.notifications.selectedAdhanVoiceId
            prefs[Keys.SELECTED_FAJR_VOICE_ID] = updated.notifications.selectedFajrVoiceId
            if (updated.notifications.customAudioUri != null) {
                prefs[Keys.CUSTOM_AUDIO_URI] = updated.notifications.customAudioUri
            } else {
                prefs.remove(Keys.CUSTOM_AUDIO_URI)
            }
            prefs[Keys.VOLUME_PERCENT] = updated.notifications.volumePercent
            prefs[Keys.VIBRATE_ENABLED] = updated.notifications.vibrateEnabled
            prefs[Keys.USE_24H] = updated.use24HourFormat
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOr(name: String?, fallback: T): T {
        if (name == null) return fallback
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }

    companion object {
        fun computeScheduleForDay(
            settings: UserSettings,
            dayOffset: Int = 0
        ): DailyPrayerSchedule {
            val tz = TimeZone.getTimeZone(settings.location.timezoneId)
            val cal = Calendar.getInstance(tz).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            val offsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0

            return SolarPrayerCalculator.calculateDailySchedule(
                year = year,
                month = month,
                day = day,
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timezoneOffsetHours = offsetHours,
                dayStartEpochMillis = cal.timeInMillis,
                settings = settings
            )
        }

        fun computeRolling30Days(settings: UserSettings): RollingScheduleBundle {
            val tz = TimeZone.getTimeZone(settings.location.timezoneId)
            val inputs = (0 until 30).map { offset ->
                val cal = Calendar.getInstance(tz).apply {
                    add(Calendar.DAY_OF_YEAR, offset)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                com.noorprayer.shared.engine.ScheduleGenerator.DayInput(
                    year = cal.get(Calendar.YEAR),
                    month = cal.get(Calendar.MONTH) + 1,
                    day = cal.get(Calendar.DAY_OF_MONTH),
                    timezoneOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0,
                    dayStartEpochMillis = cal.timeInMillis
                )
            }
            return com.noorprayer.shared.engine.ScheduleGenerator.buildRolling30Days(
                dayDescriptors = inputs,
                settings = settings,
                generatedAtMillis = System.currentTimeMillis()
            )
        }
    }
}
