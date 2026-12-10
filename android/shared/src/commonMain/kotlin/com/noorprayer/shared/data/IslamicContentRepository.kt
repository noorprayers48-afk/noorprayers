package com.noorprayer.shared.data

import com.noorprayer.shared.model.*

/**
 * Verified Islamic repository: Authentic Hadiths, Quran Surahs, Hisn al-Muslim Duas,
 * 99 Names of Allah, and Bangladesh + Worldwide City Presets.
 * Never invents religious verses, Hadiths, or scholarly references.
 */
object IslamicContentRepository {

    val cityPresets: List<CityPreset> = listOf(
        // Bangladesh Major Cities
        CityPreset("dhaka", "Dhaka", "ঢাকা", "Bangladesh", "বাংলাদেশ", 23.8103, 90.4125, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("chattogram", "Chattogram", "চট্টগ্রাম", "Bangladesh", "বাংলাদেশ", 22.3569, 91.7832, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("sylhet", "Sylhet", "সিলেট", "Bangladesh", "বাংলাদেশ", 24.8949, 91.8687, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("rajshahi", "Rajshahi", "রাজশাহী", "Bangladesh", "বাংলাদেশ", 24.3745, 88.6042, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("khulna", "Khulna", "খুলনা", "Bangladesh", "বাংলাদেশ", 22.8456, 89.5403, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("barishal", "Barishal", "বরিশাল", "Bangladesh", "বাংলাদেশ", 22.7010, 90.3535, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("rangpur", "Rangpur", "রংপুর", "Bangladesh", "বাংলাদেশ", 25.7439, 89.2752, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        CityPreset("mymensingh", "Mymensingh", "ময়মনসিংহ", "Bangladesh", "বাংলাদেশ", 24.7471, 90.4203, "Asia/Dhaka", CalculationMethod.ISLAMIC_FOUNDATION_BANGLADESH, AsrMethod.HANAFI),
        // Worldwide Cities
        CityPreset("makkah", "Makkah", "মক্কা", "Saudi Arabia", "সৌদি আরব", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.MAKKAH, AsrMethod.SHAFI_STANDARD),
        CityPreset("madinah", "Madinah", "মদিনা", "Saudi Arabia", "সৌদি আরব", 24.4672, 39.6112, "Asia/Riyadh", CalculationMethod.MAKKAH, AsrMethod.SHAFI_STANDARD),
        CityPreset("riyadh", "Riyadh", "রিয়াদ", "Saudi Arabia", "সৌদি আরব", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.MAKKAH, AsrMethod.SHAFI_STANDARD),
        CityPreset("dubai", "Dubai", "দুবাই", "United Arab Emirates", "সংযুক্ত আরব আমিরাত", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.MWL, AsrMethod.SHAFI_STANDARD),
        CityPreset("cairo", "Cairo", "কায়রো", "Egypt", "মিশর", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT, AsrMethod.SHAFI_STANDARD),
        CityPreset("istanbul", "Istanbul", "ইস্তাম্বুল", "Turkey", "তুরস্ক", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL, AsrMethod.SHAFI_STANDARD),
        CityPreset("kuala_lumpur", "Kuala Lumpur", "কুয়ালালামপুর", "Malaysia", "মালয়েশিয়া", 3.1390, 101.6869, "Asia/Kuala_Lumpur", CalculationMethod.SINGAPORE, AsrMethod.SHAFI_STANDARD),
        CityPreset("jakarta", "Jakarta", "জাকার্তা", "Indonesia", "ইন্দোনেশিয়া", -6.2088, 106.8456, "Asia/Jakarta", CalculationMethod.SINGAPORE, AsrMethod.SHAFI_STANDARD),
        CityPreset("karachi", "Karachi", "করাচি", "Pakistan", "পাকিস্তান", 24.8607, 67.0011, "Asia/Karachi", CalculationMethod.KARACHI, AsrMethod.HANAFI),
        CityPreset("london", "London", "লন্ডন", "United Kingdom", "যুক্তরাজ্য", 51.5072, -0.1276, "Europe/London", CalculationMethod.MWL, AsrMethod.SHAFI_STANDARD),
        CityPreset("new_york", "New York", "নিউ ইয়র্ক", "United States", "যুক্তরাষ্ট্র", 40.7128, -74.0060, "America/New_York", CalculationMethod.ISNA, AsrMethod.SHAFI_STANDARD),
        CityPreset("toronto", "Toronto", "টরন্টো", "Canada", "কানাডা", 43.6532, -79.3832, "America/Toronto", CalculationMethod.ISNA, AsrMethod.SHAFI_STANDARD),
        CityPreset("sydney", "Sydney", "সিডনি", "Australia", "অস্ট্রেলিয়া", -33.8688, 151.2093, "Australia/Sydney", CalculationMethod.MWL, AsrMethod.SHAFI_STANDARD)
    )

    val authenticHadiths: List<HadithReminder> = listOf(
        HadithReminder(
            id = "bukhari_528",
            arabic = "أَرَأَيْتُمْ لَوْ أَنَّ نَهْرًا بِبَابِ أَحَدِكُمْ يَغْتَسِلُ فِيهِ كُلَّ يَوْمٍ خَمْسًا، مَا تَقُولُ ذَلِكَ يُبْقِي مِنْ دَرَنِهِ؟ قَالُوا: لاَ يُبْقِي مِنْ دَرَنِهِ شَيْئًا. قَالَ: فَذَلِكَ مِثْلُ الصَّلَوَاتِ الْخَمْسِ، يَمْحُو اللَّهُ بِهِ الْخَطَايَا",
            english = "Suppose there were a river at the door of one of you in which he bathed five times every day; would any filth remain on him? They said: 'No filth would remain on him.' He said: 'That is the likeness of the five daily prayers, by which Allah erases sins.'",
            bengali = "তোমাদের কারো বাড়ির দরজার সামনে যদি একটি নদী থাকে এবং সে তাতে প্রতিদিন পাঁচবার গোসল করে, তবে কি তার শরীরে কোনো ময়লা অবশিষ্ট থাকবে? সাহাবীগণ বললেন, কোনো ময়লাই অবশিষ্ট থাকবে না। তিনি বললেন, পাঁচ ওয়াক্ত নামাযের দৃষ্টান্তও অনুরূপ; এর মাধ্যমে আল্লাহ গুনাহসমূহ মুছে দেন।",
            narratorEn = "Narrated by Abu Hurairah (RA)",
            narratorBn = "বর্ণনায়: আবু হুরায়রা (রা.)",
            referenceEn = "Sahih al-Bukhari 528; Sahih Muslim 667",
            referenceBn = "সহীহ বুখারী ৫২৮; সহীহ মুসলিম ৬৬৭",
            contextNoteEn = "Authentic Hadith encouraging mindfulness and spiritual purification before standing for the five daily prayers.",
            contextNoteBn = "পাঁচ ওয়াক্ত নামাযের পূর্বে আত্মিক পবিত্রতা ও মনোযোগের গুরুত্ব স্মরণ করিয়ে দেওয়া সহীহ হাদীস।"
        ),
        HadithReminder(
            id = "bukhari_527",
            arabic = "سَأَلْتُ النَّبِيَّ صلى الله عليه وسلم أَيُّ الْعَمَلِ أَحَبُّ إِلَى اللَّهِ؟ قَالَ: الصَّلاَةُ عَلَى وَقْتِهَا",
            english = "I asked the Prophet (peace be upon him): 'Which deed is most beloved to Allah?' He replied: 'Prayer at its appointed time.'",
            bengali = "আমি নবী করীম (সা.)-কে জিজ্ঞাসা করলাম, আল্লাহর কাছে সবচেয়ে প্রিয় আমল কোনটি? তিনি বললেন: 'যথাসময়ে নামায আদায় করা।'",
            narratorEn = "Narrated by Abdullah ibn Mas'ud (RA)",
            narratorBn = "বর্ণনায়: আব্দুল্লাহ ইবনে মাসউদ (রা.)",
            referenceEn = "Sahih al-Bukhari 527; Sahih Muslim 85",
            referenceBn = "সহীহ বুখারী ৫২৭; সহীহ মুসলিম ৮৫",
            contextNoteEn = "A concise reminder on honoring the exact appointed window of each prayer.",
            contextNoteBn = "নির্ধারিত ওয়াক্ত অনুযায়ী যথাসময়ে সালাত আদায়ের ফজিলত।"
        ),
        HadithReminder(
            id = "bukhari_648",
            arabic = "صَلاَةُ الْجَمَاعَةِ تَفْضُلُ صَلاَةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً",
            english = "Prayer offered in congregation is twenty-seven degrees superior in reward to prayer offered alone.",
            bengali = "জামাতে আদায় করা নামায একাকী আদায় করা নামাযের চেয়ে সাতাশ গুণ বেশি মর্যাদাপূর্ণ।",
            narratorEn = "Narrated by Abdullah ibn Umar (RA)",
            narratorBn = "বর্ণনায়: আব্দুল্লাহ ইবনে উমর (রা.)",
            referenceEn = "Sahih al-Bukhari 645; Sahih Muslim 650",
            referenceBn = "সহীহ বুখারী ৬৪৫; সহীহ মুসলিম ৬৫০",
            contextNoteEn = "Preparing early allows believers to make Wudu calmly and reach the congregation.",
            contextNoteBn = "ওয়াক্তের আগে প্রস্তুতি নিলে শান্তভাবে ওযু করে জামাতে শরিক হওয়া সহজ হয়।"
        ),
        HadithReminder(
            id = "muslim_656",
            arabic = "مَنْ صَلَّى الْعِشَاءَ فِي جَمَاعَةٍ فَكَأَنَّمَا قَامَ نِصْفَ اللَّيْلِ، وَمَنْ صَلَّى الصُّبْحَ فِي جَمَاعَةٍ فَكَأَنَّمَا صَلَّى اللَّيْلَ كُلَّهُ",
            english = "Whoever prays Isha in congregation, it is as if he stood in prayer for half of the night; and whoever prays Fajr in congregation, it is as if he prayed the entire night.",
            bengali = "যে ব্যক্তি এশার নামায জামাতে আদায় করল, সে যেন অর্ধেক রাত ইবাদতে কাটাল; আর যে ফজরের নামায জামাতে আদায় করল, সে যেন সারা রাত নামায পড়ল।",
            narratorEn = "Narrated by Uthman ibn Affan (RA)",
            narratorBn = "বর্ণনায়: উসমান ইবনে আফফান (রা.)",
            referenceEn = "Sahih Muslim 656",
            referenceBn = "সহীহ মুসলিম ৬৫৬",
            contextNoteEn = "Encouraging steadfastness in Fajr and Isha prayers.",
            contextNoteBn = "ফজর ও এশার নামাযে নিয়মিত হওয়ার উৎসাহমূলক সহীহ হাদীস।"
        ),
        HadithReminder(
            id = "bukhari_574",
            arabic = "مَنْ صَلَّى الْبَرْدَيْنِ دَخَلَ الْجَنَّةَ",
            english = "Whoever prays the two cool prayers (Fajr and Asr) regularly will enter Paradise.",
            bengali = "যে ব্যক্তি দুই শীতল সময়ের নামায (ফজর ও আসর) নিয়মিত আদায় করবে, সে জান্নাতে প্রবেশ করবে।",
            narratorEn = "Narrated by Abu Musa al-Ash'ari (RA)",
            narratorBn = "বর্ণনায়: আবু মূসা আল-আশআরী (রা.)",
            referenceEn = "Sahih al-Bukhari 574; Sahih Muslim 635",
            referenceBn = "সহীহ বুখারী ৫৭৪; সহীহ মুসলিম ৬৩৫",
            contextNoteEn = "Fajr and Asr occur during the peaceful transitions of dawn and late afternoon.",
            contextNoteBn = "ফজর ও আসরের ওয়াক্ত দিনের দুই প্রশান্ত পরিবর্তনকাল।"
        ),
        HadithReminder(
            id = "muslim_223",
            arabic = "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ",
            english = "Purity is half of faith, and Alhamdulillah (praise be to Allah) fills the scale.",
            bengali = "পবিত্রতা ঈমানের অর্ধেক, এবং 'আলহামদুলিল্লাহ' মীযানের পাল্লা পূর্ণ করে দেয়।",
            narratorEn = "Narrated by Abu Malik al-Ash'ari (RA)",
            narratorBn = "বর্ণনায়: আবু মালেক আল-আশআরী (রা.)",
            referenceEn = "Sahih Muslim 223",
            referenceBn = "সহীহ মুসলিম ২২৩",
            contextNoteEn = "A reminder to perform Wudu with care before the call to prayer.",
            contextNoteBn = "আযানের পূর্বে যত্নসহকারে ওযু সম্পন্ন করার স্মরণিকা।"
        )
    )

    fun hadithForPrayer(prayer: PrayerName, dayOfYear: Int): HadithReminder {
        if (authenticHadiths.isEmpty()) {
            return HadithReminder(
                id = "fallback",
                arabic = "",
                english = "Prayer time is approaching. Prepare calmly with Wudu and presence of heart.",
                bengali = "নামাযের সময় নিকটবর্তী। ওযু ও প্রশান্ত হৃদয়ে প্রস্তুতি নিন।",
                narratorEn = "Prayer Reminder",
                narratorBn = "নামাযের স্মরণিকা",
                referenceEn = "General Islamic Reminder",
                referenceBn = "সাধারণ ইসলামিক স্মরণিকা",
                contextNoteEn = "Simple reminder shown when Hadith text is unavailable.",
                contextNoteBn = "হাদীস অনুপলব্ধ থাকলে সাধারণ স্মরণিকা দেখানো হয়।"
            )
        }
        val idx = (prayer.ordinal + dayOfYear) % authenticHadiths.size
        return authenticHadiths[idx]
    }

    val dailyDuas: List<DailyDua> = listOf(
        DailyDua(
            id = "waking_up",
            titleEn = "Upon Waking Up",
            titleBn = "ঘুম থেকে জাগার দোয়া",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Alhamdu lillahil-ladhi ahyana ba'da ma amatana wa ilayhin-nushur",
            english = "All praise is for Allah who gave us life after having taken it from us and unto Him is the resurrection.",
            bengali = "সকল প্রশংসা সেই আল্লাহর জন্য, যিনি আমাদেরকে মৃত্যুর (নিদ্রার) পর জীবিত করলেন এবং তাঁরই দিকে আমাদের পুনরুত্থান।",
            reference = "Sahih al-Bukhari 6312"
        ),
        DailyDua(
            id = "entering_masjid",
            titleEn = "Entering the Masjid",
            titleBn = "মসজিদে প্রবেশের দোয়া",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allahummaftah li abwaba rahmatik",
            english = "O Allah, open for me the gates of Your mercy.",
            bengali = "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাসমূহ খুলে দিন।",
            reference = "Sahih Muslim 713"
        ),
        DailyDua(
            id = "leaving_masjid",
            titleEn = "Leaving the Masjid",
            titleBn = "মসজিদ থেকে বের হওয়ার দোয়া",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            transliteration = "Allahumma inni as'aluka min fadlik",
            english = "O Allah, indeed I ask You from Your bounty.",
            bengali = "হে আল্লাহ! নিশ্চয়ই আমি আপনার অনুগ্রহ প্রার্থনা করছি।",
            reference = "Sahih Muslim 713"
        ),
        DailyDua(
            id = "morning_evening",
            titleEn = "Morning & Evening Protection",
            titleBn = "সকাল ও সন্ধ্যার নিরাপত্তা দোয়া",
            arabic = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-Sami'ul-'Alim",
            english = "In the name of Allah with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, the All-Knowing.",
            bengali = "আল্লাহর নামে (শুরু করছি), যাঁর নামের বরকতে আসমান ও জমিনের কোনো কিছুই কোনো ক্ষতি করতে পারে না; তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
            reference = "Sunan Abi Dawud 5088; Jami' at-Tirmidhi 3388"
        ),
        DailyDua(
            id = "before_sleep",
            titleEn = "Before Sleeping",
            titleBn = "ঘুমানোর পূর্বের দোয়া",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya",
            english = "In Your name, O Allah, I die and I live.",
            bengali = "হে আল্লাহ! আপনার নামেই আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনার নামেই জীবিত হই।",
            reference = "Sahih al-Bukhari 6324"
        ),
        DailyDua(
            id = "knowledge",
            titleEn = "Seeking Beneficial Knowledge",
            titleBn = "জ্ঞান বৃদ্ধির দোয়া",
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma",
            english = "My Lord, increase me in knowledge.",
            bengali = "হে আমার প্রতিপালক! আমার জ্ঞান বৃদ্ধি করে দিন।",
            reference = "Quran 20:114"
        )
    )

    val quranSurahs: List<QuranSurah> = listOf(
        QuranSurah(
            number = 1,
            nameArabic = "سُورَةُ الْفَاتِحَةِ",
            nameEn = "Al-Fatihah (The Opening)",
            nameBn = "সূরা আল-ফাতিহা (সূচনা)",
            revelationPlaceEn = "Makkan",
            revelationPlaceBn = "মক্কী",
            ayahs = listOf(
                QuranAyah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "পরম করুণাময়, অসীম দয়ালু আল্লাহর নামে।"),
                QuranAyah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "All praise is due to Allah, Lord of the worlds.", "সকল প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।"),
                QuranAyah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", "পরম করুণাময়, অসীম দয়ালু,"),
                QuranAyah(4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense.", "প্রতিদান দিবসের মালিক।"),
                QuranAyah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", "আমরা কেবল আপনারই ইবাদত করি এবং আপনারই নিকট সাহায্য প্রার্থনা করি।"),
                QuranAyah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path —", "আমাদেরকে সরল পথ প্রদর্শন করুন—"),
                QuranAyah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have earned anger or of those who are astray.", "তাদের পথ, যাদেরকে আপনি অনুগ্রহ করেছেন; তাদের পথ নয়, যারা ক্রোধের পাত্র হয়েছে এবং যারা পথভ্রষ্ট হয়েছে।")
            )
        ),
        QuranSurah(
            number = 2,
            nameArabic = "آيَةُ الْكُرْسِيِّ (٢:٢٥٥)",
            nameEn = "Ayat al-Kursi (Quran 2:255)",
            nameBn = "আয়াতুল কুরসী (সূরা বাকারা ২:২৫৫)",
            revelationPlaceEn = "Madinan",
            revelationPlaceBn = "মাদানী",
            ayahs = listOf(
                QuranAyah(
                    255,
                    "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                    "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is presently before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
                    "আল্লাহ—তিনি ব্যতীত কোনো সত্য উপাস্য নেই। তিনি চিরঞ্জীব, সর্বসত্তার ধারক। তাঁকে তন্দ্রা ও নিদ্রা স্পর্শ করে না। আসমান ও জমিনে যা কিছু আছে সবই তাঁর। এমন কে আছে যে তাঁর অনুমতি ব্যতীত তাঁর নিকট সুপারিশ করবে? তাদের সম্মুখে ও পশ্চাতে যা কিছু আছে সবই তিনি জানেন। তাঁর জ্ঞান থেকে তারা কোনো কিছুই আয়ত্ত করতে পারে না, তবে তিনি যা ইচ্ছা করেন। তাঁর কুরসী আসমান ও জমিনকে পরিবেষ্টন করে আছে। আর সেগুলোর রক্ষণাবেক্ষণ তাঁকে ক্লান্ত করে না। তিনি সুউচ্চ, সুমহান।"
                )
            )
        ),
        QuranSurah(
            number = 112,
            nameArabic = "سُورَةُ الْإِخْلَاصِ",
            nameEn = "Al-Ikhlas (Sincerity)",
            nameBn = "সূরা আল-ইখলাস",
            revelationPlaceEn = "Makkan",
            revelationPlaceBn = "মক্কী",
            ayahs = listOf(
                QuranAyah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, 'He is Allah, [who is] One,'", "বলুন, তিনি আল্লাহ, একক-অদ্বিতীয়।"),
                QuranAyah(2, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge.", "আল্লাহ অমুখাপেক্ষী (সকলে তাঁর মুখাপেক্ষী)।"),
                QuranAyah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "তিনি কাউকে জন্ম দেননি এবং তাঁকেও জন্ম দেওয়া হয়নি।"),
                QuranAyah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.", "এবং তাঁর সমতুল্য কেউ নেই।")
            )
        ),
        QuranSurah(
            number = 113,
            nameArabic = "سُورَةُ الْفَلَقِ",
            nameEn = "Al-Falaq (Daybreak)",
            nameBn = "সূরা আল-ফালাক",
            revelationPlaceEn = "Makkan",
            revelationPlaceBn = "মক্কী",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, 'I seek refuge in the Lord of daybreak'", "বলুন, আমি আশ্রয় প্রার্থনা করছি উষার প্রতিপালকের,"),
                QuranAyah(2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "তিনি যা সৃষ্টি করেছেন তার অনিষ্ট হতে,"),
                QuranAyah(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "এবং অন্ধকার রাতের অনিষ্ট হতে যখন তা গভীর হয়,"),
                QuranAyah(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots", "এবং গ্রন্থিতে ফুঁৎকারকারিণীদের অনিষ্ট হতে,"),
                QuranAyah(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.", "এবং হিংসুকের অনিষ্ট হতে যখন সে হিংসা করে।")
            )
        ),
        QuranSurah(
            number = 114,
            nameArabic = "سُورَةُ النَّاسِ",
            nameEn = "An-Nas (Mankind)",
            nameBn = "সূরা আন-নাস",
            revelationPlaceEn = "Makkan",
            revelationPlaceBn = "মক্কী",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, 'I seek refuge in the Lord of mankind,'", "বলুন, আমি আশ্রয় প্রার্থনা করছি মানুষের প্রতিপালকের,"),
                QuranAyah(2, "مَلِكِ النَّاسِ", "The Sovereign of mankind,", "মানুষের অধিপতির,"),
                QuranAyah(3, "إِلَٰهِ النَّاسِ", "The God of mankind,", "মানুষের উপাস্যের,"),
                QuranAyah(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer", "আত্মগোপনকারী কুমন্ত্রণাদাতার অনিষ্ট হতে,"),
                QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers [evil] into the breasts of mankind —", "যে মানুষের অন্তরে কুমন্ত্রণা দেয়,"),
                QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.", "জিন ও মানুষের মধ্য থেকে।")
            )
        )
    )

    val allahNames99: List<AllahName> = listOf(
        AllahName(1, "الرَّحْمَنُ", "Ar-Rahman", "The Most Merciful", "পরম করুণাময়"),
        AllahName(2, "الرَّحِيمُ", "Ar-Rahim", "The Bestower of Mercy", "অসীম দয়ালু"),
        AllahName(3, "الْمَلِكُ", "Al-Malik", "The King and Owner of Dominion", "সর্বময় অধিপতি"),
        AllahName(4, "الْقُدُّوسُ", "Al-Quddus", "The Absolutely Pure", "মহাপবিত্র"),
        AllahName(5, "السَّلاَمُ", "As-Salam", "The Source of Peace", "শান্তিদাতা"),
        AllahName(6, "الْمُؤْمِنُ", "Al-Mu'min", "The Giver of Security", "নিরাপত্তা ও ঈমানদাতা"),
        AllahName(7, "الْمُهَيْمِنُ", "Al-Muhaymin", "The Guardian and Overseer", "মহা তত্ত্বাবধায়ক"),
        AllahName(8, "الْعَزِيزُ", "Al-Aziz", "The All-Mighty", "সর্বশক্তিমান"),
        AllahName(9, "الْجَبَّارُ", "Al-Jabbar", "The Compeller and Restorer", "মহা প্রতাপশালী"),
        AllahName(10, "الْمُتَكَبِّرُ", "Al-Mutakabbir", "The Supreme, The Majestic", "সর্বশ্রেষ্ঠ গৌরবের অধিকারী"),
        AllahName(11, "الْخَالِقُ", "Al-Khaliq", "The Creator", "সৃষ্টিকর্তা"),
        AllahName(12, "الْبَارِئُ", "Al-Bari", "The Evolver", "নিখুঁত উদ্ভাবক"),
        AllahName(13, "الْمُصَوِّرُ", "Al-Musawwir", "The Fashioner", "আকৃতিদানকারী"),
        AllahName(14, "الْغَفَّارُ", "Al-Ghaffar", "The Constant Forgiver", "মহা ক্ষমাশীল"),
        AllahName(15, "الْقَهَّارُ", "Al-Qahhar", "The All-Subduing", "সর্ববিজয়ী পরাক্রমশালী"),
        AllahName(16, "الْوَهَّابُ", "Al-Wahhab", "The Supreme Bestower", "মহান দাতা"),
        AllahName(17, "الرَّزَّاقُ", "Ar-Razzaq", "The Provider", "রিযিকদাতা"),
        AllahName(18, "الْفَتَّاحُ", "Al-Fattah", "The Opener and Judge", "মহা বিজয় ও কল্যাণ দ্বার উন্মোচনকারী"),
        AllahName(19, "اَلْعَلِيْمُ", "Al-'Alim", "The All-Knowing", "সর্বজ্ঞ"),
        AllahName(20, "الْقَابِضُ", "Al-Qabid", "The Withholder", "সংকোচনকারী"),
        AllahName(21, "الْبَاسِطُ", "Al-Basit", "The Extender", "সম্প্রসারণকারী"),
        AllahName(22, "الْخَافِضُ", "Al-Khafid", "The Reducer", "অবনতকারী"),
        AllahName(23, "الرَّافِعُ", "Ar-Rafi'", "The Exalter", "উন্নীতকারী"),
        AllahName(24, "الْمُعِزُّ", "Al-Mu'izz", "The Honourer", "সম্মানদাতা"),
        AllahName(25, "المُذِلُّ", "Al-Mudhill", "The Dishonourer", "অপমানকারী"),
        AllahName(26, "السَّمِيعُ", "As-Sami'", "The All-Hearing", "সর্বশ্রোতা"),
        AllahName(27, "الْبَصِيرُ", "Al-Basir", "The All-Seeing", "সর্বদ্রষ্টা"),
        AllahName(28, "الْحَكَمُ", "Al-Hakam", "The Impartial Judge", "মহান বিচারক"),
        AllahName(29, "الْعَدْلُ", "Al-'Adl", "The Utterly Just", "পরম ন্যায়পরায়ণ"),
        AllahName(30, "اللَّطِيفُ", "Al-Latif", "The Subtle One", "সূক্ষ্মদর্শী ও পরম স্নেহশীল"),
        AllahName(31, "الْخَبِيرُ", "Al-Khabir", "The All-Aware", "সর্ববিষয়ে অবহিত"),
        AllahName(32, "الْحَلِيمُ", "Al-Halim", "The Most Forbearing", "পরম সহনশীল"),
        AllahName(33, "الْعَظِيمُ", "Al-'Azim", "The Magnificent", "সুমহান"),
        AllahName(34, "الْغَفُورُ", "Al-Ghafur", "The Great Forgiver", "পরম ক্ষমাশীল"),
        AllahName(35, "الشَّكُورُ", "Ash-Shakur", "The Most Appreciative", "গুণগ্রাহী"),
        AllahName(36, "الْعَلِيُّ", "Al-'Aliyy", "The Most High", "সর্বোচ্চ"),
        AllahName(37, "الْكَبِيرُ", "Al-Kabir", "The Most Great", "মহানতম"),
        AllahName(38, "الْحَفِيظُ", "Al-Hafiz", "The Preserver", "মহা রক্ষাকারী"),
        AllahName(39, "المُقيِت", "Al-Muqit", "The Sustainer", "সংরক্ষণ ও রিযিকদাতা"),
        AllahName(40, "الْحسِيبُ", "Al-Hasib", "The Reckoner", "হিসাব গ্রহণকারী"),
        AllahName(41, "الْجَلِيلُ", "Al-Jalil", "The Majestic", "মহা মহিমান্বিত"),
        AllahName(42, "الْكَرِيمُ", "Al-Karim", "The Most Generous", "মহান দাতা ও সম্মানিত"),
        AllahName(43, "الرَّقِيبُ", "Ar-Raqib", "The Watchful", "সদা পর্যবেক্ষণকারী"),
        AllahName(44, "الْمُجِيبُ", "Al-Mujib", "The Responsive", "দোয়া কবুলকারী"),
        AllahName(45, "الْوَاسِعُ", "Al-Wasi'", "The All-Encompassing", "সর্বব্যাপী ও প্রাচুর্যময়"),
        AllahName(46, "الْحَكِيمُ", "Al-Hakim", "The All-Wise", "মহাপ্রজ্ঞাময়"),
        AllahName(47, "الْوَدُودُ", "Al-Wadud", "The Most Loving", "পরম স্নেহময়"),
        AllahName(48, "الْمَجِيدُ", "Al-Majid", "The Glorious", "মহা গৌরবান্বিত"),
        AllahName(49, "الْبَاعِثُ", "Al-Ba'ith", "The Resurrector", "পুনরুত্থানকারী"),
        AllahName(50, "الشَّهِيدُ", "Ash-Shahid", "The All-Witnessing", "সর্বসাক্ষী"),
        AllahName(51, "الْحَقُّ", "Al-Haqq", "The Absolute Truth", "পরম সত্য"),
        AllahName(52, "الْوَكِيلُ", "Al-Wakil", "The Trustee", "সর্বোত্তম কর্মবিধায়ক"),
        AllahName(53, "الْقَوِيُّ", "Al-Qawiyy", "The All-Strong", "সর্বশক্তিমান"),
        AllahName(54, "الْمَتِينُ", "Al-Matin", "The Firm, The Steadfast", "সুদৃঢ় ক্ষমতার অধিকারী"),
        AllahName(55, "الْوَلِيُّ", "Al-Waliyy", "The Protecting Associate", "অভিভাবক ও সাহায্যকারী"),
        AllahName(56, "الْحَمِيدُ", "Al-Hamid", "The Praiseworthy", "সর্বপ্রশংসিত"),
        AllahName(57, "الْمُحْصِي", "Al-Muhsi", "The All-Enumerating", "সর্বকিছুর হিসাব সংরক্ষণকারী"),
        AllahName(58, "الْمُبْدِئُ", "Al-Mubdi", "The Originator", "প্রথমবার সৃষ্টিকারী"),
        AllahName(59, "الْمُعِيدُ", "Al-Mu'id", "The Restorer", "পুনঃসৃষ্টিকারী"),
        AllahName(60, "الْمُحْيِي", "Al-Muhyi", "The Giver of Life", "জীবনদাতা"),
        AllahName(61, "اَلْمُمِيتُ", "Al-Mumit", "The Creator of Death", "মৃত্যুদাতা"),
        AllahName(62, "الْحَيُّ", "Al-Hayy", "The Ever-Living", "চিরঞ্জীব"),
        AllahName(63, "الْقَيُّومُ", "Al-Qayyum", "The Sustainer of All", "সর্বসত্তার ধারক"),
        AllahName(64, "الْوَاجِدُ", "Al-Wajid", "The Perceiver", "অভাবমুক্ত ও সর্বপ্রাপ্ত"),
        AllahName(65, "الْمَاجِدُ", "Al-Majid", "The Illustrious", "মহান মর্যাদাবান"),
        AllahName(66, "الْواحِدُ", "Al-Wahid", "The One", "একক"),
        AllahName(67, "اَلاَحَدُ", "Al-Ahad", "The Unique, The Only One", "এক ও অদ্বিতীয়"),
        AllahName(68, "الصَّمَدُ", "As-Samad", "The Eternal Refuge", "অমুখাপেক্ষী ও চিরস্থায়ী আশ্রয়"),
        AllahName(69, "الْقَادِرُ", "Al-Qadir", "The Capable", "সর্বশক্তিমান"),
        AllahName(70, "الْمُقْتَدِرُ", "Al-Muqtadir", "The Omnipotent", "নিরঙ্কুশ ক্ষমতাবান"),
        AllahName(71, "الْمُقَدِّمُ", "Al-Muqaddim", "The Expediter", "অগ্রবর্তীকারী"),
        AllahName(72, "الْمُؤَخِّرُ", "Al-Mu'akhkhir", "The Delayer", "পশ্চাদ্বর্তীকারী"),
        AllahName(73, "الأوَّلُ", "Al-Awwal", "The First", "অনাদি প্রথম"),
        AllahName(74, "الآخِرُ", "Al-Akhir", "The Last", "অনন্ত সর্বশেষ"),
        AllahName(75, "الظَّاهِرُ", "Az-Zahir", "The Manifest", "সুস্পষ্টভাবে প্রকাশমান"),
        AllahName(76, "الْبَاطِنُ", "Al-Batin", "The Hidden One", "অন্তর্নিহিত ও গুপ্ত"),
        AllahName(77, "الْوَالِي", "Al-Wali", "The Governor", "একচ্ছত্র অধিপতি"),
        AllahName(78, "الْمُتَعَالِي", "Al-Muta'ali", "The Self Exalted", "সর্বোচ্চ মর্যাদাসম্পন্ন"),
        AllahName(79, "الْبَرُّ", "Al-Barr", "The Source of Goodness", "পরম কল্যাণময়"),
        AllahName(80, "التَّوَابُ", "At-Tawwab", "The Ever-Pardoning", "তওবা কবুলকারী"),
        AllahName(81, "الْمُنْتَقِمُ", "Al-Muntaqim", "The Avenger", "ন্যায়সঙ্গত প্রতিশোধ গ্রহণকারী"),
        AllahName(82, "العَفُوُّ", "Al-'Afuww", "The Pardoner", "মার্জনা ও পাপ মোচনকারী"),
        AllahName(83, "الرَّؤُوفُ", "Ar-Ra'uf", "The Most Kind", "পরম স্নেহশীল"),
        AllahName(84, "مَالِكُ الْمُلْكِ", "Malik-ul-Mulk", "Master of the Kingdom", "সকল সাম্রাজ্যের অধিপতি"),
        AllahName(85, "ذُو الْجَلاَلِ وَالإِكْرَامِ", "Dhul-Jalali wal-Ikram", "Possessor of Glory and Honour", "মহিমা ও সম্মানের অধিকারী"),
        AllahName(86, "الْمُقْسِطُ", "Al-Muqsit", "The Equitable", "ন্যায়বিচার প্রতিষ্ঠাকারী"),
        AllahName(87, "الْجَامِعُ", "Al-Jami'", "The Gatherer", "সমবেতকারী"),
        AllahName(88, "الْغَنِيُّ", "Al-Ghaniyy", "The Self-Sufficient", "পরম অভাবমুক্ত"),
        AllahName(89, "الْمُغْنِي", "Al-Mughni", "The Enricher", "সচ্ছলতাদানকারী"),
        AllahName(90, "اَلْمَانِعُ", "Al-Mani'", "The Withholder", "প্রতিরোধকারী"),
        AllahName(91, "الضَّارَّ", "Ad-Darr", "The Distresser", "ক্ষতির ক্ষমতাধারী"),
        AllahName(92, "النَّافِعُ", "An-Nafi'", "The Propitious", "কল্যাণকারী"),
        AllahName(93, "النُّورُ", "An-Nur", "The Light", "আলো ও জ্যোতি"),
        AllahName(94, "الْهَادِي", "Al-Hadi", "The Guide", "পথপ্রদর্শক"),
        AllahName(95, "الْبَدِيعُ", "Al-Badi'", "The Incomparable Originator", "অভিনব স্রষ্টা"),
        AllahName(96, "الْبَاقِي", "Al-Baqi", "The Ever-Surviving", "চিরস্থায়ী"),
        AllahName(97, "الْوَارِثُ", "Al-Warith", "The Inheritor", "সর্বশেষ উত্তরাধিকারী"),
        AllahName(98, "الرَّشِيدُ", "Ar-Rashid", "The Guide to the Right Path", "সঠিক পথের দিশারী"),
        AllahName(99, "الصَّبُورُ", "As-Sabur", "The Patient", "পরম ধৈর্যশীল")
    )
}
