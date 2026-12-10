package com.noorprayer.shared.i18n

import com.noorprayer.shared.model.*

data class AppStrings(
    val appName: String,
    val navHome: String,
    val navQibla: String,
    val navIslamic: String,
    val navSettings: String,
    val nextPrayerLabel: String,
    val currentStatusLabel: String,
    val sunriseTimeLabel: String,
    val calculationMethodLabel: String,
    val exactAlarmWarningTitle: String,
    val exactAlarmWarningBody: String,
    val grantPermissionAction: String,
    val adhanPlayingTitle: String,
    val stopAdhanAction: String,
    val prePrayerHadithTitle: String,
    val readMoreAction: String,
    val testModeTitle: String,
    val triggerTestAdhanAction: String,
    val qiblaDirectionLabel: String,
    val distanceToKaabaLabel: String,
    val calibrationGuideTitle: String,
    val calibrationGuideBody: String,
    val privacyTitle: String,
    val privacyBody: String,
    val navVerify: String,
    val verificationScreenTitle: String,
    val verifyNowAction: String,
    val lastUpdatedLabel: String,
    val verificationStatusLabel: String,
    val alarmStatusLabel: String
) {
    fun prayerLabel(prayer: PrayerName): String = when (this) {
        EnglishStrings -> when (prayer) {
            PrayerName.FAJR -> "Fajr"
            PrayerName.SUNRISE -> "Sunrise"
            PrayerName.DHUHR -> "Dhuhr"
            PrayerName.ASR -> "Asr"
            PrayerName.MAGHRIB -> "Maghrib"
            PrayerName.ISHA -> "Isha"
        }
        else -> when (prayer) {
            PrayerName.FAJR -> "ফজর"
            PrayerName.SUNRISE -> "সূর্যোদয়"
            PrayerName.DHUHR -> "যোহর"
            PrayerName.ASR -> "আসর"
            PrayerName.MAGHRIB -> "মাগরিব"
            PrayerName.ISHA -> "এশা"
        }
    }
}

val EnglishStrings = AppStrings(
    appName = "Noor Prayer",
    navHome = "Prayers",
    navQibla = "Qibla",
    navIslamic = "Islamic",
    navSettings = "Settings",
    nextPrayerLabel = "Next Prayer",
    currentStatusLabel = "Current Prayer",
    sunriseTimeLabel = "Sunrise",
    calculationMethodLabel = "Method",
    exactAlarmWarningTitle = "Exact Alarm Permission Needed",
    exactAlarmWarningBody = "Android restricts exact prayer scheduling without Alarms & Reminders permission. Inexact timing may delay Adhan by several minutes.",
    grantPermissionAction = "Allow Exact Alarms",
    adhanPlayingTitle = "Adhan Calling",
    stopAdhanAction = "Stop Adhan",
    prePrayerHadithTitle = "Hadith Reminder Before Prayer",
    readMoreAction = "Read More",
    testModeTitle = "Developer Test Mode",
    triggerTestAdhanAction = "Simulate Prayer & Adhan",
    qiblaDirectionLabel = "Qibla Bearing",
    distanceToKaabaLabel = "Distance to Kaaba",
    calibrationGuideTitle = "Compass Calibration",
    calibrationGuideBody = "Move your phone in a figure-8 motion away from magnetic cases or metal surfaces for reliable sensor accuracy.",
    privacyTitle = "Data & Privacy Policy",
    privacyBody = "Noor Prayer stores your settings and cached prayer schedules strictly on your device. GPS coordinates are used solely to compute local prayer times and Qibla bearing. No personal data is collected or uploaded.",
    navVerify = "Verify",
    verificationScreenTitle = "Schedule Verification",
    verifyNowAction = "Verify Timetable Now",
    lastUpdatedLabel = "Last Successful Update",
    verificationStatusLabel = "Verification Status",
    alarmStatusLabel = "Alarm Scheduling Status"
)

val BengaliStrings = AppStrings(
    appName = "নূর প্রেয়ার",
    navHome = "নামায",
    navQibla = "কিবলা",
    navIslamic = "ইসলামিক",
    navSettings = "সেটিংস",
    nextPrayerLabel = "পরবর্তী ওয়াক্ত",
    currentStatusLabel = "চলমান ওয়াক্ত",
    sunriseTimeLabel = "সূর্যোদয়",
    calculationMethodLabel = "পদ্ধতি",
    exactAlarmWarningTitle = "সঠিক সময়ের অ্যালার্ম অনুমতি প্রয়োজন",
    exactAlarmWarningBody = "সঠিক সময়ে আযান বাজাতে অ্যান্ড্রয়েডের 'Alarms & Reminders' অনুমতি প্রয়োজন। অনুমতি ছাড়া কয়েক মিনিট বিলম্ব হতে পারে।",
    grantPermissionAction = "অনুমতি দিন",
    adhanPlayingTitle = "আযান চলছে",
    stopAdhanAction = "আযান বন্ধ করুন",
    prePrayerHadithTitle = "নামাযের পূর্বে হাদীস স্মরণিকা",
    readMoreAction = "আরও পড়ুন",
    testModeTitle = "ডেভেলপার টেস্ট মোড",
    triggerTestAdhanAction = "টেস্ট নামায ও আযান চালান",
    qiblaDirectionLabel = "কিবলার দিক",
    distanceToKaabaLabel = "কাবা শরীফের দূরত্ব",
    calibrationGuideTitle = "কম্পাস ক্যালিব্রেশন",
    calibrationGuideBody = "সঠিক দিকনির্দেশনার জন্য ধাতব বস্তু বা ম্যাগনেটিক কেস থেকে দূরে রেখে ফোনটি '8' আকৃতিতে ঘোরান।",
    privacyTitle = "তথ্য ও গোপনীয়তা নীতি",
    privacyBody = "নূর প্রেয়ার আপনার সব সেটিংস ও অফলাইন সময়সূচি শুধুমাত্র আপনার ফোনেই সংরক্ষণ করে। লোকেশন শুধুমাত্র নামাযের সময় ও কিবলার দিক নির্ণয়ে ব্যবহৃত হয়; কোনো ব্যক্তিগত তথ্য সংগ্রহ বা সার্ভারে পাঠানো হয় না।",
    navVerify = "যাচাই",
    verificationScreenTitle = "সময়সূচি যাচাই ও অ্যালার্ম",
    verifyNowAction = "এখনই যাচাই করুন",
    lastUpdatedLabel = "সর্বশেষ সফল আপডেট",
    verificationStatusLabel = "যাচাই অবস্থা",
    alarmStatusLabel = "অ্যালার্ম শিডিউলিং অবস্থা"
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.BENGALI -> BengaliStrings
}
