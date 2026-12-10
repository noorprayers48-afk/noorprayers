package com.noorprayer.shared.engine

import com.noorprayer.shared.model.*
import kotlin.math.abs

/**
 * Pure Kotlin 30-day rolling schedule builder and trusted timetable comparator.
 * Never mutates or silently overwrites calculated prayer times when an external API disagrees.
 */
object ScheduleGenerator {

    private val obligatoryPrayers = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )

    fun buildRolling30Days(
        dayDescriptors: List<DayInput>,
        settings: UserSettings,
        generatedAtMillis: Long
    ): RollingScheduleBundle {
        val schedules = dayDescriptors.map { d ->
            SolarPrayerCalculator.calculateDailySchedule(
                year = d.year,
                month = d.month,
                day = d.day,
                latitude = settings.location.latitude,
                longitude = settings.location.longitude,
                timezoneOffsetHours = d.timezoneOffsetHours,
                dayStartEpochMillis = d.dayStartEpochMillis,
                settings = settings
            )
        }
        return RollingScheduleBundle(
            generatedAtEpochMillis = generatedAtMillis,
            days = schedules
        )
    }

    /**
     * Compares local calculated times against trusted API "HH:mm" strings.
     * Flags discrepancies strictly exceeding [toleranceMinutes] (default 2 min).
     */
    fun compareWithTrustedTimes(
        localSchedule: DailyPrayerSchedule,
        trustedTimesHHmm: Map<PrayerName, String>,
        trustedSourceName: String,
        checkedAtMillis: Long,
        toleranceMinutes: Int = 2
    ): TimetableVerificationReport {
        val discrepancies = mutableListOf<PrayerTimeDiscrepancy>()
        var maxDelta = 0

        for (prayer in obligatoryPrayers) {
            val localEntry = localSchedule.entryFor(prayer)
            val trustedStr = trustedTimesHHmm[prayer] ?: continue
            val parsedMinutes = parseHHmmToMinutes(trustedStr) ?: continue
            val localMinutes = localEntry.hour * 60 + localEntry.minute

            val delta = parsedMinutes - localMinutes
            val absDelta = abs(delta)
            if (absDelta > maxDelta) maxDelta = absDelta

            if (absDelta > toleranceMinutes) {
                discrepancies.add(
                    PrayerTimeDiscrepancy(
                        prayer = prayer,
                        calculatedTime = formatHHmm(localEntry.hour, localEntry.minute),
                        trustedApiTime = formatHHmm(parsedMinutes / 60, parsedMinutes % 60),
                        deltaMinutes = delta
                    )
                )
            }
        }

        return if (discrepancies.isEmpty()) {
            TimetableVerificationReport(
                status = VerificationSourceStatus.VERIFIED_MATCH,
                calculationSourceName = "Local Astronomical Solar Engine (${localSchedule.methodUsed.id.uppercase()})",
                trustedSourceName = trustedSourceName,
                lastCheckedEpochMillis = checkedAtMillis,
                lastSuccessfulUpdateMillis = checkedAtMillis,
                maxDeltaMinutes = maxDelta,
                discrepancies = emptyList(),
                summaryMessageEn = "All five daily prayers match $trustedSourceName within ±$toleranceMinutes min (max delta ${maxDelta}m).",
                summaryMessageBn = "পাঁচ ওয়াক্তের সময়সূচি $trustedSourceName-এর সাথে ±$toleranceMinutes মিনিটের মধ্যে মিলেছে (সর্বোচ্চ পার্থক্য ${maxDelta} মি.)।"
            )
        } else {
            val names = discrepancies.joinToString(", ") { "${it.prayer.name} (${if (it.deltaMinutes > 0) "+" else ""}${it.deltaMinutes}m)" }
            TimetableVerificationReport(
                status = VerificationSourceStatus.DISCREPANCY_DETECTED,
                calculationSourceName = "Local Astronomical Solar Engine (${localSchedule.methodUsed.id.uppercase()})",
                trustedSourceName = trustedSourceName,
                lastCheckedEpochMillis = checkedAtMillis,
                lastSuccessfulUpdateMillis = checkedAtMillis,
                maxDeltaMinutes = maxDelta,
                discrepancies = discrepancies,
                summaryMessageEn = "Sources differ on $names. Calculated times were kept; review method or manual correction.",
                summaryMessageBn = "$names-এ পার্থক্য পাওয়া গেছে। স্বয়ংক্রিয়ভাবে সময় পরিবর্তন করা হয়নি; পদ্ধতি বা সমন্বয় যাচাই করুন।"
            )
        }
    }

    private fun parseHHmmToMinutes(raw: String): Int? {
        val clean = raw.trim().substringBefore(" ")
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    private fun formatHHmm(hour: Int, minute: Int): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    data class DayInput(
        val year: Int,
        val month: Int,
        val day: Int,
        val timezoneOffsetHours: Double,
        val dayStartEpochMillis: Long
    )
}
