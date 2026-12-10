package com.noorprayer.shared.engine

import com.noorprayer.shared.model.*
import kotlin.math.*

/**
 * Pure Kotlin Astronomical Solar Prayer-Time Engine.
 * Based on Jean Meeus solar position algorithms & PrayTimes methodology.
 * Zero Android/iOS dependencies so it compiles identically in KMP / Swift bridging.
 */
object SolarPrayerCalculator {

    private const val DTR = PI / 180.0
    private const val RTD = 180.0 / PI

    fun calculateDailySchedule(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timezoneOffsetHours: Double,
        dayStartEpochMillis: Long,
        settings: UserSettings
    ): DailyPrayerSchedule {
        val julianDay = toJulianDay(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = 5.0
        var sunrise = 6.0
        var dhuhr = 12.0
        var asr = 15.0
        var sunset = 18.0
        var isha = 19.5

        val fajrAngle = if (settings.calculationMethod == CalculationMethod.CUSTOM) {
            settings.customFajrAngle
        } else {
            settings.calculationMethod.fajrAngle
        }

        val ishaAngle = if (settings.calculationMethod == CalculationMethod.CUSTOM) {
            settings.customIshaAngle
        } else {
            settings.calculationMethod.ishaAngle
        }

        // Two refinement iterations for high astronomical accuracy
        repeat(2) {
            val tFajr = fajr / 24.0
            val tSunrise = sunrise / 24.0
            val tDhuhr = dhuhr / 24.0
            val tAsr = asr / 24.0
            val tSunset = sunset / 24.0
            val tIsha = isha / 24.0

            dhuhr = computeMidDay(julianDay + tDhuhr)
            sunrise = computeSunAngleTime(julianDay + tSunrise, latitude, 0.833, isMorning = true)
            sunset = computeSunAngleTime(julianDay + tSunset, latitude, 0.833, isMorning = false)

            fajr = computeSunAngleTime(julianDay + tFajr, latitude, fajrAngle, isMorning = true)
            asr = computeAsrTime(julianDay + tAsr, latitude, settings.asrMethod.shadowFactor)

            isha = if (settings.calculationMethod.ishaMinutesAfterMaghrib != null) {
                sunset + (settings.calculationMethod.ishaMinutesAfterMaghrib / 60.0)
            } else {
                computeSunAngleTime(julianDay + tIsha, latitude, ishaAngle, isMorning = false)
            }
        }

        // Convert solar UTC hours to local wall-clock hours
        val tzShift = timezoneOffsetHours - longitude / 15.0
        fajr += tzShift
        sunrise += tzShift
        dhuhr += tzShift
        asr += tzShift
        var maghrib = sunset + tzShift
        isha += tzShift

        if (settings.calculationMethod.maghribAngle > 0.0) {
            val maghribSolar = computeSunAngleTime(
                julianDay + sunset / 24.0,
                latitude,
                settings.calculationMethod.maghribAngle,
                isMorning = false
            )
            maghrib = maghribSolar + tzShift
        }

        // High-latitude fallback adjustment when twilight angles never intersect
        val nightDuration = timeDiff(maghrib, sunrise)
        if (fajr.isNaN() || timeDiff(fajr, sunrise) > nightPortion(fajrAngle, nightDuration, settings.highLatitudeRule)) {
            if (settings.highLatitudeRule != HighLatitudeRule.NONE) {
                fajr = sunrise - nightPortion(fajrAngle, nightDuration, settings.highLatitudeRule)
            }
        }
        if (isha.isNaN() || timeDiff(maghrib, isha) > nightPortion(ishaAngle, nightDuration, settings.highLatitudeRule)) {
            if (settings.highLatitudeRule != HighLatitudeRule.NONE && settings.calculationMethod.ishaMinutesAfterMaghrib == null) {
                isha = maghrib + nightPortion(ishaAngle, nightDuration, settings.highLatitudeRule)
            }
        }

        // Apply manual adjustments (in minutes)
        val fajrMin = roundMinutes(fajr * 60.0) + settings.adjustments.fajrMinutes
        val sunriseMin = roundMinutes(sunrise * 60.0) + settings.adjustments.sunriseMinutes
        val dhuhrMin = roundMinutes(dhuhr * 60.0) + settings.adjustments.dhuhrMinutes
        val asrMin = roundMinutes(asr * 60.0) + settings.adjustments.asrMinutes
        val maghribMin = roundMinutes(maghrib * 60.0) + settings.adjustments.maghribMinutes
        val ishaMin = roundMinutes(isha * 60.0) + settings.adjustments.ishaMinutes

        val entries = listOf(
            buildEntry(PrayerName.FAJR, fajrMin, dayStartEpochMillis),
            buildEntry(PrayerName.SUNRISE, sunriseMin, dayStartEpochMillis),
            buildEntry(PrayerName.DHUHR, dhuhrMin, dayStartEpochMillis),
            buildEntry(PrayerName.ASR, asrMin, dayStartEpochMillis),
            buildEntry(PrayerName.MAGHRIB, maghribMin, dayStartEpochMillis),
            buildEntry(PrayerName.ISHA, ishaMin, dayStartEpochMillis)
        )

        // Sehri ends at Fajr start (with optional 0-minute offset; users may adjust Fajr manually)
        val fajrEntry = entries.first { it.prayer == PrayerName.FAJR }
        val maghribEntry = entries.first { it.prayer == PrayerName.MAGHRIB }

        return DailyPrayerSchedule(
            year = year,
            month = month,
            day = day,
            timezoneOffsetHours = timezoneOffsetHours,
            methodUsed = settings.calculationMethod,
            asrMethodUsed = settings.asrMethod,
            entries = entries,
            sehriEnd = fajrEntry,
            iftarTime = maghribEntry
        )
    }

    fun resolveStatus(
        nowEpochMillis: Long,
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule
    ): PrayerStatusSnapshot {
        val fajr = todaySchedule.entryFor(PrayerName.FAJR)
        val sunrise = todaySchedule.entryFor(PrayerName.SUNRISE)
        val dhuhr = todaySchedule.entryFor(PrayerName.DHUHR)
        val asr = todaySchedule.entryFor(PrayerName.ASR)
        val maghrib = todaySchedule.entryFor(PrayerName.MAGHRIB)
        val isha = todaySchedule.entryFor(PrayerName.ISHA)
        val tomorrowFajr = tomorrowSchedule.entryFor(PrayerName.FAJR)

        return when {
            nowEpochMillis < fajr.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.ISHA,
                nextPrayer = PrayerName.FAJR,
                nextPrayerTime = fajr,
                remainingMillis = fajr.epochMillis - nowEpochMillis,
                isSunriseWindow = false
            )
            nowEpochMillis < sunrise.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.FAJR,
                nextPrayer = PrayerName.SUNRISE,
                nextPrayerTime = sunrise,
                remainingMillis = sunrise.epochMillis - nowEpochMillis,
                isSunriseWindow = false
            )
            nowEpochMillis < dhuhr.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = null,
                nextPrayer = PrayerName.DHUHR,
                nextPrayerTime = dhuhr,
                remainingMillis = dhuhr.epochMillis - nowEpochMillis,
                isSunriseWindow = true
            )
            nowEpochMillis < asr.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.DHUHR,
                nextPrayer = PrayerName.ASR,
                nextPrayerTime = asr,
                remainingMillis = asr.epochMillis - nowEpochMillis,
                isSunriseWindow = false
            )
            nowEpochMillis < maghrib.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.ASR,
                nextPrayer = PrayerName.MAGHRIB,
                nextPrayerTime = maghrib,
                remainingMillis = maghrib.epochMillis - nowEpochMillis,
                isSunriseWindow = false
            )
            nowEpochMillis < isha.epochMillis -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.MAGHRIB,
                nextPrayer = PrayerName.ISHA,
                nextPrayerTime = isha,
                remainingMillis = isha.epochMillis - nowEpochMillis,
                isSunriseWindow = false
            )
            else -> PrayerStatusSnapshot(
                currentPrayer = PrayerName.ISHA,
                nextPrayer = PrayerName.FAJR,
                nextPrayerTime = tomorrowFajr,
                remainingMillis = (tomorrowFajr.epochMillis - nowEpochMillis).coerceAtLeast(0L),
                isSunriseWindow = false
            )
        }
    }

    private fun buildEntry(
        prayer: PrayerName,
        totalMinutesRaw: Int,
        dayStartEpochMillis: Long
    ): PrayerTimeEntry {
        val wrapped = ((totalMinutesRaw % 1440) + 1440) % 1440
        val hour = wrapped / 60
        val minute = wrapped % 60
        val epoch = dayStartEpochMillis + totalMinutesRaw * 60_000L
        return PrayerTimeEntry(prayer = prayer, hour = hour, minute = minute, epochMillis = epoch)
    }

    private fun toJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * DTR) + 0.020 * sin(2 * g * DTR))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cos(e * DTR) * sin(l * DTR), cos(l * DTR)) * RTD / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = asin(sin(e * DTR) * sin(l * DTR)) * RTD
        return Pair(decl, eqTime)
    }

    private fun computeMidDay(jd: Double): Double {
        val (_, eqTime) = sunPosition(jd)
        return fixHour(12.0 - eqTime)
    }

    private fun computeSunAngleTime(
        jd: Double,
        latitude: Double,
        angle: Double,
        isMorning: Boolean
    ): Double {
        val (decl, _) = sunPosition(jd)
        val noon = computeMidDay(jd)
        val numerator = -sin(angle * DTR) - sin(decl * DTR) * sin(latitude * DTR)
        val denominator = cos(decl * DTR) * cos(latitude * DTR)
        val cosVal = numerator / denominator
        if (cosVal < -1.0 || cosVal > 1.0) return Double.NaN
        val t = acos(cosVal) * RTD / 15.0
        return if (isMorning) noon - t else noon + t
    }

    private fun computeAsrTime(jd: Double, latitude: Double, shadowFactor: Int): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -atan(1.0 / (shadowFactor + tan(abs(latitude - decl) * DTR))) * RTD
        return computeSunAngleTime(jd, latitude, angle, isMorning = false)
    }

    private fun nightPortion(angle: Double, nightHours: Double, rule: HighLatitudeRule): Double {
        return when (rule) {
            HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> nightHours * 0.5
            HighLatitudeRule.SEVENTH_OF_THE_NIGHT -> nightHours / 7.0
            HighLatitudeRule.TWILIGHT_ANGLE -> (angle / 60.0) * nightHours
            HighLatitudeRule.NONE -> nightHours * 0.5
        }
    }

    private fun timeDiff(t1: Double, t2: Double): Double = fixHour(t2 - t1)

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun roundMinutes(minutes: Double): Int = round(minutes).toInt()
}
