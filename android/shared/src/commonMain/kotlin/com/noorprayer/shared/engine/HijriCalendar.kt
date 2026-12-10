package com.noorprayer.shared.engine

import com.noorprayer.shared.model.HijriDate
import kotlin.math.floor

/**
 * Pure Kotlin Civil/Kuwaiti Algorithmic Hijri Calendar Converter.
 * Supports Arabic, English, and Bengali month names.
 */
object HijriCalendar {

    private val monthsArabic = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val monthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val monthsBn = listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    fun fromGregorian(year: Int, month: Int, day: Int, adjustmentDays: Int = 0): HijriDate {
        val jd = gregorianToJulianDay(year, month, day) + adjustmentDays
        val l0 = jd - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0).toInt()
        val l1 = l0 - 10631 * n + 354
        val j = (floor((10985 - l1) / 5316.0) * floor((50 * l1) / 17719.0) +
                floor(l1 / 5670.0) * floor((43 * l1) / 15238.0)).toInt()
        val l2 = l1 - (floor((30 - j) / 15.0) * floor((17719 * j) / 50.0) +
                floor(j / 16.0) * floor((15238 * j) / 43.0)).toInt() + 29
        val hMonth = floor((24 * l2) / 709.0).toInt()
        val hDay = l2 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30

        val idx = (hMonth - 1).coerceIn(0, 11)
        return HijriDate(
            year = hYear,
            month = hMonth,
            day = hDay,
            monthNameArabic = monthsArabic[idx],
            monthNameEn = monthsEn[idx],
            monthNameBn = monthsBn[idx]
        )
    }

    fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun monthNameEn(month: Int): String = monthsEn[(month - 1).coerceIn(0, 11)]
    fun monthNameBn(month: Int): String = monthsBn[(month - 1).coerceIn(0, 11)]
    fun monthNameArabic(month: Int): String = monthsArabic[(month - 1).coerceIn(0, 11)]
}
