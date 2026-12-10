package com.noorprayer.android.verification

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.android.notifications.NotificationHelper
import com.noorprayer.shared.engine.ScheduleGenerator
import com.noorprayer.shared.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Compares locally calculated prayer times against the trusted AlAdhan timetable API
 * when network connectivity is available.
 * Never silently modifies prayer times if sources disagree; alerts the user instead.
 */
object TrustedTimetableVerifier {

    suspend fun verifyTodaySchedule(
        context: Context,
        settings: UserSettings,
        todaySchedule: DailyPrayerSchedule
    ): TimetableVerificationReport = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!isOnline(context)) {
            return@withContext TimetableVerificationReport(
                status = VerificationSourceStatus.OFFLINE_CACHED,
                calculationSourceName = "Local Astronomical Solar Engine (${settings.calculationMethod.id.uppercase()})",
                trustedSourceName = "AlAdhan Timetable API",
                lastCheckedEpochMillis = now,
                lastSuccessfulUpdateMillis = now,
                summaryMessageEn = "Offline mode: using cached coordinates and local solar engine.",
                summaryMessageBn = "অফলাইন মোড: সংরক্ষিত অবস্থান ও সোলার ইঞ্জিনে সময় গণনা হয়েছে।"
            )
        }

        val methodId = mapToAlAdhanMethod(settings.calculationMethod)
        val school = if (settings.asrMethod == AsrMethod.HANAFI) 1 else 0
        val dateStr = String.format(
            Locale.US,
            "%02d-%02d-%04d",
            todaySchedule.day,
            todaySchedule.month,
            todaySchedule.year
        )

        val urlString = "https://api.aladhan.com/v1/timings/$dateStr" +
            "?latitude=${settings.location.latitude}" +
            "&longitude=${settings.location.longitude}" +
            "&method=$methodId" +
            "&school=$school"

        return@withContext try {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val timings = json.getJSONObject("data").getJSONObject("timings")

            val trustedMap = mapOf(
                PrayerName.FAJR to timings.getString("Fajr"),
                PrayerName.DHUHR to timings.getString("Dhuhr"),
                PrayerName.ASR to timings.getString("Asr"),
                PrayerName.MAGHRIB to timings.getString("Maghrib"),
                PrayerName.ISHA to timings.getString("Isha")
            )

            val report = ScheduleGenerator.compareWithTrustedTimes(
                localSchedule = todaySchedule,
                trustedTimesHHmm = trustedMap,
                trustedSourceName = "AlAdhan API (Method $methodId)",
                checkedAtMillis = now,
                toleranceMinutes = 3
            )

            if (report.status == VerificationSourceStatus.DISCREPANCY_DETECTED) {
                NotificationHelper.showVerificationDiscrepancyNotification(
                    context = context,
                    report = report,
                    language = settings.language
                )
            }
            report
        } catch (_: Exception) {
            TimetableVerificationReport(
                status = VerificationSourceStatus.OFFLINE_CACHED,
                calculationSourceName = "Local Astronomical Solar Engine (${settings.calculationMethod.id.uppercase()})",
                trustedSourceName = "AlAdhan Timetable API",
                lastCheckedEpochMillis = now,
                lastSuccessfulUpdateMillis = now,
                summaryMessageEn = "Trusted API unreachable; verified local solar schedule remains active.",
                summaryMessageBn = "অনলাইন এপিআই পাওয়া যায়নি; স্থানীয় সোলার সময়সূচি সক্রিয় রয়েছে।"
            )
        }
    }

    private fun mapToAlAdhanMethod(method: CalculationMethod): Int = when (method) {
        CalculationMethod.MWL -> 3
        CalculationMethod.ISNA -> 2
        CalculationMethod.EGYPT -> 5
        CalculationMethod.MAKKAH -> 4
        CalculationMethod.KARACHI, CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH -> 1
        CalculationMethod.SINGAPORE -> 11
        CalculationMethod.TEHRAN -> 7
        CalculationMethod.CUSTOM -> 1
    }

    private fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
