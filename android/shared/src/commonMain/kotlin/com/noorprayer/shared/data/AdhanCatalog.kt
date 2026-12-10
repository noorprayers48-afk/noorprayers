package com.noorprayer.shared.data

import com.noorprayer.shared.model.AdhanPhraseLine
import com.noorprayer.shared.model.AuthenticAdhanVoice

/**
 * Verified catalog of authentic human-recorded Arabic Adhan voices
 * released under Public Domain Mark 1.0, plus complete Islamic Adhan wording & repetitions.
 */
object AdhanCatalog {

    val voices: List<AuthenticAdhanVoice> = listOf(
        AuthenticAdhanVoice(
            id = "nasser_al_qatami",
            muadhdhinNameEn = "Sheikh Nasser Al-Qatami",
            muadhdhinNameBn = "শায়খ নাসের আল-কাতামি",
            titleEn = "Complete Arabic Adhan (Standard)",
            titleBn = "পূর্ণাঙ্গ আরবি আযান (সাধারণ)",
            durationSeconds = 145,
            isFajrSpecific = false,
            includesAsSalatuKhayrunMinanNawm = false,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Nasser_al_Qatami_Adhan.mp3",
            localFileName = "nasser_al_qatami_adhan.mp3",
            bundledRawName = "nasser_al_qatami_adhan",
            expectedBytes = 1_158_044L
        ),
        AuthenticAdhanVoice(
            id = "majed_al_hamathani",
            muadhdhinNameEn = "Sheikh Majed Al-Hamathani",
            muadhdhinNameBn = "শায়খ মাজেদ আল-হামাথানি",
            titleEn = "Complete Arabic Adhan (Standard)",
            titleBn = "পূর্ণাঙ্গ আরবি আযান (সাধারণ)",
            durationSeconds = 219,
            isFajrSpecific = false,
            includesAsSalatuKhayrunMinanNawm = false,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3",
            localFileName = "majed_al_hamathani_adhan.mp3",
            bundledRawName = null,
            expectedBytes = 1_851_436L
        ),
        AuthenticAdhanVoice(
            id = "ahmed_al_imadi",
            muadhdhinNameEn = "Sheikh Ahmed Al-Imadi",
            muadhdhinNameBn = "শায়খ আহমেদ আল-ইমাদি",
            titleEn = "Complete Arabic Adhan (Standard)",
            titleBn = "পূর্ণাঙ্গ আরবি আযান (সাধারণ)",
            durationSeconds = 179,
            isFajrSpecific = false,
            includesAsSalatuKhayrunMinanNawm = false,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Ahmed_al_Imadi_Adhan.mp3",
            localFileName = "ahmed_al_imadi_adhan.mp3",
            bundledRawName = null,
            expectedBytes = 2_969_750L
        ),
        AuthenticAdhanVoice(
            id = "mokhtar_hadj_slimane",
            muadhdhinNameEn = "Mokhtar Hadj Slimane",
            muadhdhinNameBn = "মোখতার হাজ স্লিমানে",
            titleEn = "Complete Arabic Adhan (Standard)",
            titleBn = "পূর্ণাঙ্গ আরবি আযান (সাধারণ)",
            durationSeconds = 195,
            isFajrSpecific = false,
            includesAsSalatuKhayrunMinanNawm = false,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Mokhtar_Hadj_Slimane_Adhan.mp3",
            localFileName = "mokhtar_hadj_slimane_adhan.mp3",
            bundledRawName = null,
            expectedBytes = 3_218_790L
        ),
        AuthenticAdhanVoice(
            id = "mishary_al_afasy_fajr",
            muadhdhinNameEn = "Sheikh Mishary Rashid Al-Afasy",
            muadhdhinNameBn = "শায়খ মিশারি রশিদ আল-আফাসি",
            titleEn = "Complete Fajr Adhan (As-Salatu Khayrun Minan-Nawm)",
            titleBn = "পূর্ণাঙ্গ ফজরের আযান (আস-সালাতু খাইরুম মিনান নাওম)",
            durationSeconds = 188,
            isFajrSpecific = true,
            includesAsSalatuKhayrunMinanNawm = true,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan.mp3",
            localFileName = "mishary_al_afasy_fajr_adhan.mp3",
            bundledRawName = "mishary_al_afasy_fajr_adhan",
            expectedBytes = 3_106_934L
        ),
        AuthenticAdhanVoice(
            id = "mishary_al_afasy_fajr_dua",
            muadhdhinNameEn = "Sheikh Mishary Rashid Al-Afasy",
            muadhdhinNameBn = "শায়খ মিশারি রশিদ আল-আফাসি",
            titleEn = "Complete Fajr Adhan with Post-Adhan Dua",
            titleBn = "পূর্ণাঙ্গ ফজরের আযান ও আযানের দোয়া",
            durationSeconds = 212,
            isFajrSpecific = true,
            includesAsSalatuKhayrunMinanNawm = true,
            licenseName = "Public Domain Mark 1.0",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            remoteDownloadUrl = "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan_with_Dua.mp3",
            localFileName = "mishary_al_afasy_fajr_dua_adhan.mp3",
            bundledRawName = null,
            expectedBytes = 3_495_897L
        )
    )

    fun findById(id: String): AuthenticAdhanVoice =
        voices.firstOrNull { it.id == id } ?: voices.first()

    /**
     * Authentic Islamic Adhan wording, sequence, and exact Sunnah repetitions.
     */
    val authenticAdhanSequence: List<AdhanPhraseLine> = listOf(
        AdhanPhraseLine(
            order = 1,
            repetitions = 4,
            fajrOnly = false,
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            english = "Allah is the Greatest",
            bengali = "আল্লাহ সর্বশ্রেষ্ঠ"
        ),
        AdhanPhraseLine(
            order = 2,
            repetitions = 2,
            fajrOnly = false,
            arabic = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ",
            transliteration = "Ash-hadu an la ilaha illallah",
            english = "I bear witness that there is no deity worthy of worship except Allah",
            bengali = "আমি সাক্ষ্য দিচ্ছি যে, আল্লাহ ব্যতীত কোনো সত্য উপাস্য নেই"
        ),
        AdhanPhraseLine(
            order = 3,
            repetitions = 2,
            fajrOnly = false,
            arabic = "أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
            transliteration = "Ash-hadu anna Muhammadan Rasulullah",
            english = "I bear witness that Muhammad is the Messenger of Allah",
            bengali = "আমি সাক্ষ্য দিচ্ছি যে, মুহাম্মদ (সা.) আল্লাহর রাসূল"
        ),
        AdhanPhraseLine(
            order = 4,
            repetitions = 2,
            fajrOnly = false,
            arabic = "حَيَّ عَلَى الصَّلَاةِ",
            transliteration = "Hayya 'alas-Salah",
            english = "Come to prayer",
            bengali = "নামাযের দিকে এসো"
        ),
        AdhanPhraseLine(
            order = 5,
            repetitions = 2,
            fajrOnly = false,
            arabic = "حَيَّ عَلَى الْفَلَاحِ",
            transliteration = "Hayya 'alal-Falah",
            english = "Come to success",
            bengali = "কল্যাণের দিকে এসো"
        ),
        AdhanPhraseLine(
            order = 6,
            repetitions = 2,
            fajrOnly = true,
            arabic = "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ",
            transliteration = "As-Salatu Khayrun Minan-Nawm",
            english = "Prayer is better than sleep (Fajr Adhan only)",
            bengali = "ঘুম থেকে নামায উত্তম (শুধুমাত্র ফজরের আযানে)"
        ),
        AdhanPhraseLine(
            order = 7,
            repetitions = 2,
            fajrOnly = false,
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            english = "Allah is the Greatest",
            bengali = "আল্লাহ সর্বশ্রেষ্ঠ"
        ),
        AdhanPhraseLine(
            order = 8,
            repetitions = 1,
            fajrOnly = false,
            arabic = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            english = "There is no deity worthy of worship except Allah",
            bengali = "আল্লাহ ব্যতীত কোনো সত্য উপাস্য নেই"
        )
    )
}
