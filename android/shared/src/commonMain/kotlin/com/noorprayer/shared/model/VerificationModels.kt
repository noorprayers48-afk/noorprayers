package com.noorprayer.shared.model

enum class VerificationSourceStatus {
    VERIFIED_MATCH,
    DISCREPANCY_DETECTED,
    OFFLINE_CACHED,
    NOT_YET_VERIFIED
}

enum class AlarmAuditStatus {
    ALL_FIVE_EXACT_SCHEDULED,
    ALL_FIVE_INEXACT_FALLBACK,
    PARTIAL_OR_MISSING
}

data class PrayerTimeDiscrepancy(
    val prayer: PrayerName,
    val calculatedTime: String,
    val trustedApiTime: String,
    val deltaMinutes: Int
)

data class TimetableVerificationReport(
    val status: VerificationSourceStatus = VerificationSourceStatus.NOT_YET_VERIFIED,
    val calculationSourceName: String = "Local Astronomical Solar Engine",
    val trustedSourceName: String = "AlAdhan Timetable API",
    val lastCheckedEpochMillis: Long = 0L,
    val lastSuccessfulUpdateMillis: Long = 0L,
    val maxDeltaMinutes: Int = 0,
    val discrepancies: List<PrayerTimeDiscrepancy> = emptyList(),
    val summaryMessageEn: String = "Pending online verification; offline solar engine active.",
    val summaryMessageBn: String = "অনলাইন যাচাই অপেক্ষমাণ; অফলাইন সোলার ইঞ্জিন সক্রিয়।"
)

data class ScheduledPrayerAlarmInfo(
    val prayer: PrayerName,
    val triggerEpochMillis: Long,
    val isScheduled: Boolean,
    val isExact: Boolean,
    val requestCode: Int
)

data class AlarmScheduleAudit(
    val status: AlarmAuditStatus = AlarmAuditStatus.PARTIAL_OR_MISSING,
    val canScheduleExact: Boolean = true,
    val lastAuditedEpochMillis: Long = 0L,
    val prayerAlarms: List<ScheduledPrayerAlarmInfo> = emptyList(),
    val duplicatesPrevented: Boolean = true
)

data class RollingScheduleBundle(
    val generatedAtEpochMillis: Long,
    val days: List<DailyPrayerSchedule>
) {
    val today: DailyPrayerSchedule? get() = days.getOrNull(0)
    val tomorrow: DailyPrayerSchedule? get() = days.getOrNull(1)
    val nextSevenDays: List<DailyPrayerSchedule> get() = days.take(7)
    val nextThirtyDays: List<DailyPrayerSchedule> get() = days.take(30)
}
