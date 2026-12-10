import type { AdhanPhraseLine, AuthenticAdhanVoice } from './types';

export const DEFAULT_STANDARD_VOICE_ID = 'nasser_al_qatami';
export const DEFAULT_FAJR_VOICE_ID = 'mishary_al_afasy_fajr';
export const CUSTOM_VERIFIED_VOICE_ID = 'user_custom_verified';

/**
 * Verified catalog of authentic human-recorded Arabic Adhan recordings
 * released under Public Domain Mark 1.0 (https://creativecommons.org/publicdomain/mark/1.0/).
 */
export const ADHAN_VOICES: AuthenticAdhanVoice[] = [
  {
    id: 'nasser_al_qatami',
    muadhdhinNameEn: 'Sheikh Nasser Al-Qatami',
    muadhdhinNameBn: 'শায়খ নাসের আল-কাতামি',
    titleEn: 'Complete Arabic Adhan (Standard)',
    titleBn: 'পূর্ণাঙ্গ আরবি আযান (সাধারণ)',
    durationSeconds: 145,
    isFajrSpecific: false,
    includesAsSalatuKhayrunMinanNawm: false,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: '/audio/adhan/nasser_al_qatami_adhan.mp3',
    localFileName: 'nasser_al_qatami_adhan.mp3',
    expectedBytes: 1158044,
  },
  {
    id: 'majed_al_hamathani',
    muadhdhinNameEn: 'Sheikh Majed Al-Hamathani',
    muadhdhinNameBn: 'শায়খ মাজেদ আল-হামাথানি',
    titleEn: 'Complete Arabic Adhan (Standard)',
    titleBn: 'পূর্ণাঙ্গ আরবি আযান (সাধারণ)',
    durationSeconds: 219,
    isFajrSpecific: false,
    includesAsSalatuKhayrunMinanNawm: false,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: null,
    localFileName: 'majed_al_hamathani_adhan.mp3',
    expectedBytes: 1851436,
  },
  {
    id: 'ahmed_al_imadi',
    muadhdhinNameEn: 'Sheikh Ahmed Al-Imadi',
    muadhdhinNameBn: 'শায়খ আহমেদ আল-ইমাদি',
    titleEn: 'Complete Arabic Adhan (Standard)',
    titleBn: 'পূর্ণাঙ্গ আরবি আযান (সাধারণ)',
    durationSeconds: 179,
    isFajrSpecific: false,
    includesAsSalatuKhayrunMinanNawm: false,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: null,
    localFileName: 'ahmed_al_imadi_adhan.mp3',
    expectedBytes: 2969750,
  },
  {
    id: 'mokhtar_hadj_slimane',
    muadhdhinNameEn: 'Mokhtar Hadj Slimane',
    muadhdhinNameBn: 'মোখতার হাজ স্লিমানে',
    titleEn: 'Complete Arabic Adhan (Standard)',
    titleBn: 'পূর্ণাঙ্গ আরবি আযান (সাধারণ)',
    durationSeconds: 195,
    isFajrSpecific: false,
    includesAsSalatuKhayrunMinanNawm: false,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: null,
    localFileName: 'mokhtar_hadj_slimane_adhan.mp3',
    expectedBytes: 3218790,
  },
  {
    id: 'mishary_al_afasy_fajr',
    muadhdhinNameEn: 'Sheikh Mishary Rashid Al-Afasy',
    muadhdhinNameBn: 'শায়খ মিশারি রশিদ আল-আফাসি',
    titleEn: 'Complete Fajr Adhan (As-Salatu Khayrun Minan-Nawm)',
    titleBn: 'পূর্ণাঙ্গ ফজরের আযান (আস-সালাতু খাইরুম মিনান নাওম)',
    durationSeconds: 188,
    isFajrSpecific: true,
    includesAsSalatuKhayrunMinanNawm: true,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: '/audio/adhan/mishary_al_afasy_fajr_adhan.mp3',
    localFileName: 'mishary_al_afasy_fajr_adhan.mp3',
    expectedBytes: 3106934,
  },
  {
    id: 'mishary_al_afasy_fajr_dua',
    muadhdhinNameEn: 'Sheikh Mishary Rashid Al-Afasy',
    muadhdhinNameBn: 'শায়খ মিশারি রশিদ আল-আফাসি',
    titleEn: 'Complete Fajr Adhan with Post-Adhan Dua',
    titleBn: 'পূর্ণাঙ্গ ফজরের আযান ও আযানের দোয়া',
    durationSeconds: 212,
    isFajrSpecific: true,
    includesAsSalatuKhayrunMinanNawm: true,
    licenseName: 'Public Domain Mark 1.0',
    licenseUrl: 'https://creativecommons.org/publicdomain/mark/1.0/',
    bundledPublicPath: null,
    localFileName: 'mishary_al_afasy_fajr_dua_adhan.mp3',
    expectedBytes: 3495897,
  },
];

export function findAdhanVoiceById(id: string): AuthenticAdhanVoice {
  return ADHAN_VOICES.find((v) => v.id === id) ?? ADHAN_VOICES[0];
}

export function formatDurationClock(totalSeconds: number): string {
  const m = Math.floor(totalSeconds / 60);
  const s = Math.floor(totalSeconds % 60);
  return `${m}:${String(s).padStart(2, '0')}`;
}

/**
 * Complete authentic Islamic Adhan wording, Sunnah order, and repetitions,
 * preserving the Fajr phrase "As-Salatu Khayrun Minan-Nawm".
 */
export const AUTHENTIC_ADHAN_PHRASES: AdhanPhraseLine[] = [
  {
    order: 1,
    repetitions: 4,
    fajrOnly: false,
    arabic: 'اللَّهُ أَكْبَرُ',
    transliteration: 'Allahu Akbar',
    english: 'Allah is the Greatest',
    bengali: 'আল্লাহ সর্বশ্রেষ্ঠ',
  },
  {
    order: 2,
    repetitions: 2,
    fajrOnly: false,
    arabic: 'أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ',
    transliteration: 'Ash-hadu an la ilaha illallah',
    english: 'I bear witness that there is no deity worthy of worship except Allah',
    bengali: 'আমি সাক্ষ্য দিচ্ছি যে, আল্লাহ ব্যতীত কোনো সত্য উপাস্য নেই',
  },
  {
    order: 3,
    repetitions: 2,
    fajrOnly: false,
    arabic: 'أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ',
    transliteration: 'Ash-hadu anna Muhammadan Rasulullah',
    english: 'I bear witness that Muhammad is the Messenger of Allah',
    bengali: 'আমি সাক্ষ্য দিচ্ছি যে, মুহাম্মদ (সা.) আল্লাহর রাসূল',
  },
  {
    order: 4,
    repetitions: 2,
    fajrOnly: false,
    arabic: 'حَيَّ عَلَى الصَّلَاةِ',
    transliteration: "Hayya 'alas-Salah",
    english: 'Come to prayer',
    bengali: 'নামাযের দিকে এসো',
  },
  {
    order: 5,
    repetitions: 2,
    fajrOnly: false,
    arabic: 'حَيَّ عَلَى الْفَلَاحِ',
    transliteration: "Hayya 'alal-Falah",
    english: 'Come to success',
    bengali: 'কল্যাণের দিকে এসো',
  },
  {
    order: 6,
    repetitions: 2,
    fajrOnly: true,
    arabic: 'الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ',
    transliteration: 'As-Salatu Khayrun Minan-Nawm',
    english: 'Prayer is better than sleep (Fajr Adhan only)',
    bengali: 'ঘুম থেকে নামায উত্তম (শুধুমাত্র ফজরের আযানে)',
  },
  {
    order: 7,
    repetitions: 2,
    fajrOnly: false,
    arabic: 'اللَّهُ أَكْبَرُ',
    transliteration: 'Allahu Akbar',
    english: 'Allah is the Greatest',
    bengali: 'আল্লাহ সর্বশ্রেষ্ঠ',
  },
  {
    order: 8,
    repetitions: 1,
    fajrOnly: false,
    arabic: 'لَا إِلَٰهَ إِلَّا اللَّهُ',
    transliteration: 'La ilaha illallah',
    english: 'There is no deity worthy of worship except Allah',
    bengali: 'আল্লাহ ব্যতীত কোনো সত্য উপাস্য নেই',
  },
];
