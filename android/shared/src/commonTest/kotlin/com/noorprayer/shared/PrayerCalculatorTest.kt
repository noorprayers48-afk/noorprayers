package com.noorprayer.shared

import com.noorprayer.shared.data.AdhanCatalog
import com.noorprayer.shared.data.IslamicContentRepository
import com.noorprayer.shared.engine.HijriCalendar
import com.noorprayer.shared.engine.QiblaCalculator
import com.noorprayer.shared.engine.ScheduleGenerator
import com.noorprayer.shared.engine.SolarPrayerCalculator
import com.noorprayer.shared.model.*
import org.junit.Assert.*
import org.junit.Test

class PrayerCalculatorTest {

    @Test
    fun dhakaPrayerTimesOrderAndReasonableRanges() {
        val settings = UserSettings(
            calculationMethod = CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH,
            asrMethod = AsrMethod.HANAFI
        )
        val schedule = SolarPrayerCalculator.calculateDailySchedule(
            year = 2026,
            month = 3,
            day = 15,
            latitude = 23.8103,
            longitude = 90.4125,
            timezoneOffsetHours = 6.0,
            dayStartEpochMillis = 0L,
            settings = settings
        )

        val fajr = schedule.entryFor(PrayerName.FAJR)
        val sunrise = schedule.entryFor(PrayerName.SUNRISE)
        val dhuhr = schedule.entryFor(PrayerName.DHUHR)
        val asr = schedule.entryFor(PrayerName.ASR)
        val maghrib = schedule.entryFor(PrayerName.MAGHRIB)
        val isha = schedule.entryFor(PrayerName.ISHA)

        assertTrue(fajr.epochMillis < sunrise.epochMillis)
        assertTrue(sunrise.epochMillis < dhuhr.epochMillis)
        assertTrue(dhuhr.epochMillis < asr.epochMillis)
        assertTrue(asr.epochMillis < maghrib.epochMillis)
        assertTrue(maghrib.epochMillis < isha.epochMillis)

        // Dhaka mid-March Fajr ~04:45-05:05, Maghrib ~18:00-18:15
        assertTrue(fajr.hour in 4..5)
        assertTrue(maghrib.hour in 17..18)
    }

    @Test
    fun hanafiAsrIsLaterThanShafiAsr() {
        val shafiSettings = UserSettings(asrMethod = AsrMethod.SHAFI_STANDARD)
        val hanafiSettings = UserSettings(asrMethod = AsrMethod.HANAFI)

        val shafi = SolarPrayerCalculator.calculateDailySchedule(
            2026, 6, 15, 23.8103, 90.4125, 6.0, 0L, shafiSettings
        ).entryFor(PrayerName.ASR)
        val hanafi = SolarPrayerCalculator.calculateDailySchedule(
            2026, 6, 15, 23.8103, 90.4125, 6.0, 0L, hanafiSettings
        ).entryFor(PrayerName.ASR)

        assertTrue(hanafi.epochMillis > shafi.epochMillis)
    }

    @Test
    fun qiblaBearingFromDhakaIsWestNorthwest() {
        val bearing = QiblaCalculator.calculateBearingDegrees(23.8103, 90.4125)
        // Dhaka to Makkah is ~277 degrees
        assertTrue(bearing in 270.0..285.0)
    }

    @Test
    fun hijriDateConversionProducesValidMonthAndYear() {
        val hijri = HijriCalendar.fromGregorian(2026, 3, 15)
        assertEquals(1447, hijri.year)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
    }

    @Test
    fun all99NamesAndAuthenticHadithsLoaded() {
        assertEquals(99, IslamicContentRepository.allahNames99.size)
        assertTrue(IslamicContentRepository.authenticHadiths.isNotEmpty())
        assertTrue(IslamicContentRepository.quranSurahs.size >= 5)
    }

    @Test
    fun authenticAdhanCatalogAndFajrWordingAreValid() {
        assertTrue(AdhanCatalog.voices.size >= 6)
        assertTrue(AdhanCatalog.voices.any { !it.isFajrSpecific && it.bundledRawName != null })
        assertTrue(AdhanCatalog.voices.any { it.isFajrSpecific && it.includesAsSalatuKhayrunMinanNawm && it.bundledRawName != null })
        assertTrue(AdhanCatalog.voices.all { it.durationSeconds >= 120 && it.licenseName == "Public Domain Mark 1.0" })

        val seq = AdhanCatalog.authenticAdhanSequence
        assertEquals(8, seq.size)
        val fajrLine = seq.firstOrNull { it.fajrOnly }
        assertNotNull(fajrLine)
        assertEquals(2, fajrLine!!.repetitions)
        assertTrue(fajrLine.transliteration.contains("As-Salatu Khayrun Minan-Nawm"))

        val notif = PrayerNotificationSettings()
        assertEquals("mishary_al_afasy_fajr", notif.voiceIdFor(PrayerName.FAJR))
        assertEquals("nasser_al_qatami", notif.voiceIdFor(PrayerName.DHUHR))
    }

    @Test
    fun rolling30DayGeneratorAndDiscrepancyAlertWorkCorrectly() {
        val settings = UserSettings()
        val inputs = (0 until 30).map { offset ->
            ScheduleGenerator.DayInput(2026, 3, 1 + (offset % 28), 6.0, offset * 86_400_000L)
        }
        val bundle = ScheduleGenerator.buildRolling30Days(inputs, settings, 12345L)
        assertEquals(30, bundle.nextThirtyDays.size)
        assertEquals(7, bundle.nextSevenDays.size)
        assertNotNull(bundle.today)
        assertNotNull(bundle.tomorrow)

        val today = bundle.today!!
        val matchedMap = mapOf(
            PrayerName.FAJR to "${today.entryFor(PrayerName.FAJR).hour}:${today.entryFor(PrayerName.FAJR).minute}",
            PrayerName.DHUHR to "${today.entryFor(PrayerName.DHUHR).hour}:${today.entryFor(PrayerName.DHUHR).minute}",
            PrayerName.ASR to "${today.entryFor(PrayerName.ASR).hour}:${today.entryFor(PrayerName.ASR).minute}",
            PrayerName.MAGHRIB to "${today.entryFor(PrayerName.MAGHRIB).hour}:${today.entryFor(PrayerName.MAGHRIB).minute}",
            PrayerName.ISHA to "${today.entryFor(PrayerName.ISHA).hour}:${today.entryFor(PrayerName.ISHA).minute}"
        )
        val okReport = ScheduleGenerator.compareWithTrustedTimes(today, matchedMap, "AlAdhan", 999L)
        assertEquals(VerificationSourceStatus.VERIFIED_MATCH, okReport.status)

        val skewedMap = matchedMap + (PrayerName.FAJR to "03:00")
        val diffReport = ScheduleGenerator.compareWithTrustedTimes(today, skewedMap, "AlAdhan", 999L)
        assertEquals(VerificationSourceStatus.DISCREPANCY_DETECTED, diffReport.status)
        assertEquals(1, diffReport.discrepancies.size)
    }
}
