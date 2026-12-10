package com.noorprayer.shared.model

enum class PrayerName(val isObligatory: Boolean) {
    FAJR(true),
    SUNRISE(false),
    DHUHR(true),
    ASR(true),
    MAGHRIB(true),
    ISHA(true)
}

enum class CalculationMethod(
    val id: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val maghribAngle: Double = 0.0
) {
    ISLAMIC_FOUNDATION_BANGLADESH("ifb", 18.0, 18.0),
    MWL("mwl", 18.0, 17.0),
    ISNA("isna", 15.0, 15.0),
    EGYPT("egypt", 19.5, 17.5),
    MAKKAH("makkah", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
    KARACHI("karachi", 18.0, 18.0),
    SINGAPORE("singapore", 20.0, 18.0),
    TEHRAN("tehran", 17.7, 14.0, maghribAngle = 4.5),
    CUSTOM("custom", 18.0, 18.0)
}

enum class AsrMethod(val shadowFactor: Int) {
    SHAFI_STANDARD(1),
    HANAFI(2)
}

enum class HighLatitudeRule {
    NONE,
    MIDDLE_OF_THE_NIGHT,
    SEVENTH_OF_THE_NIGHT,
    TWILIGHT_ANGLE
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    BENGALI("bn")
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AdhanDownloadStatus {
    BUNDLED_VERIFIED,
    NOT_DOWNLOADED,
    DOWNLOADING,
    VERIFYING,
    DOWNLOADED_VERIFIED,
    VERIFICATION_FAILED
}

data class AuthenticAdhanVoice(
    val id: String,
    val muadhdhinNameEn: String,
    val muadhdhinNameBn: String,
    val titleEn: String,
    val titleBn: String,
    val durationSeconds: Int,
    val isFajrSpecific: Boolean,
    val includesAsSalatuKhayrunMinanNawm: Boolean,
    val licenseName: String,
    val licenseUrl: String,
    val remoteDownloadUrl: String,
    val localFileName: String,
    val bundledRawName: String?,
    val expectedBytes: Long
)

data class AdhanPhraseLine(
    val order: Int,
    val repetitions: Int,
    val fajrOnly: Boolean,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val bengali: String
)

data class LocationCoordinate(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String,
    val timezoneId: String,
    val isGps: Boolean = false
)

data class CityPreset(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val countryEn: String,
    val countryBn: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val recommendedMethod: CalculationMethod,
    val recommendedAsr: AsrMethod
)

data class ManualAdjustments(
    val fajrMinutes: Int = 0,
    val sunriseMinutes: Int = 0,
    val dhuhrMinutes: Int = 0,
    val asrMinutes: Int = 0,
    val maghribMinutes: Int = 0,
    val ishaMinutes: Int = 0
) {
    fun offsetFor(prayer: PrayerName): Int = when (prayer) {
        PrayerName.FAJR -> fajrMinutes
        PrayerName.SUNRISE -> sunriseMinutes
        PrayerName.DHUHR -> dhuhrMinutes
        PrayerName.ASR -> asrMinutes
        PrayerName.MAGHRIB -> maghribMinutes
        PrayerName.ISHA -> ishaMinutes
    }
}

data class PrayerNotificationSettings(
    val adhanEnabled: Map<PrayerName, Boolean> = mapOf(
        PrayerName.FAJR to true,
        PrayerName.DHUHR to true,
        PrayerName.ASR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISHA to true
    ),
    val prePrayerReminderEnabled: Boolean = true,
    val prePrayerMinutesBefore: Int = 5,
    val upcomingNotificationEnabled: Boolean = true,
    val arrivingNotificationEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = true,
    val selectedAdhanVoiceId: String = "nasser_al_qatami",
    val selectedFajrVoiceId: String = "mishary_al_afasy_fajr",
    val customAudioUri: String? = null,
    val volumePercent: Int = 90,
    val vibrateEnabled: Boolean = true
) {
    fun isAdhanEnabled(prayer: PrayerName): Boolean {
        if (!prayer.isObligatory) return false
        return adhanEnabled[prayer] ?: true
    }

    fun voiceIdFor(prayer: PrayerName): String {
        return if (prayer == PrayerName.FAJR) selectedFajrVoiceId else selectedAdhanVoiceId
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val location: LocationCoordinate = LocationCoordinate(
        latitude = 23.8103,
        longitude = 90.4125,
        cityName = "Dhaka",
        countryName = "Bangladesh",
        timezoneId = "Asia/Dhaka",
        isGps = false
    ),
    val calculationMethod: CalculationMethod = CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH,
    val customFajrAngle: Double = 18.0,
    val customIshaAngle: Double = 18.0,
    val asrMethod: AsrMethod = AsrMethod.HANAFI,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT,
    val adjustments: ManualAdjustments = ManualAdjustments(),
    val notifications: PrayerNotificationSettings = PrayerNotificationSettings(),
    val use24HourFormat: Boolean = false
)

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long
)

data class DailyPrayerSchedule(
    val year: Int,
    val month: Int,
    val day: Int,
    val timezoneOffsetHours: Double,
    val methodUsed: CalculationMethod,
    val asrMethodUsed: AsrMethod,
    val entries: List<PrayerTimeEntry>,
    val sehriEnd: PrayerTimeEntry,
    val iftarTime: PrayerTimeEntry
) {
    fun entryFor(prayer: PrayerName): PrayerTimeEntry =
        entries.first { it.prayer == prayer }
}

data class PrayerStatusSnapshot(
    val currentPrayer: PrayerName?,
    val nextPrayer: PrayerName,
    val nextPrayerTime: PrayerTimeEntry,
    val remainingMillis: Long,
    val isSunriseWindow: Boolean
)

data class HijriDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthNameArabic: String,
    val monthNameEn: String,
    val monthNameBn: String
)

data class HadithReminder(
    val id: String,
    val arabic: String,
    val english: String,
    val bengali: String,
    val narratorEn: String,
    val narratorBn: String,
    val referenceEn: String,
    val referenceBn: String,
    val contextNoteEn: String,
    val contextNoteBn: String
)

data class DailyDua(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val bengali: String,
    val reference: String
)

data class AllahName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val bengali: String
)

data class QuranAyah(
    val numberInSurah: Int,
    val arabic: String,
    val english: String,
    val bengali: String
)

data class QuranSurah(
    val number: Int,
    val nameArabic: String,
    val nameEn: String,
    val nameBn: String,
    val revelationPlaceEn: String,
    val revelationPlaceBn: String,
    val ayahs: List<QuranAyah>
)

data class RamadanDayEntry(
    val ramadanDay: Int,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val sehriTime: PrayerTimeEntry,
    val fajrTime: PrayerTimeEntry,
    val iftarTime: PrayerTimeEntry
)
