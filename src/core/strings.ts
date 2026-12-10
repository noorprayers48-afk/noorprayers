import type { AppLanguage, PrayerName } from './types';

export interface UILocaleStrings {
  appName: string;
  navPrayers: string;
  navVerify: string;
  navQibla: string;
  navIslamic: string;
  navSettings: string;
  navStudio: string;
  testAdhanBtn: string;
  stopAdhanBtn: string;
  nextPrayer: string;
  currentPrayer: string;
  sunrise: string;
  methodLabel: string;
  asrLabel: string;
  prePrayerHadithTitle: string;
  readMore: string;
  showLess: string;
  qiblaBearing: string;
  distanceToKaaba: string;
  calibrationTitle: string;
  calibrationBody: string;
  privacyTitle: string;
  privacyBody: string;
  prayerNames: Record<PrayerName, string>;
}

const EN: UILocaleStrings = {
  appName: 'Noor Prayer',
  navPrayers: 'Prayers',
  navVerify: 'Verify',
  navQibla: 'Qibla',
  navIslamic: 'Islamic',
  navSettings: 'Settings',
  navStudio: 'Android & iOS',
  testAdhanBtn: 'Test Adhan',
  stopAdhanBtn: 'Stop Adhan',
  nextPrayer: 'Next Prayer',
  currentPrayer: 'Current Window',
  sunrise: 'Sunrise',
  methodLabel: 'Calculation Method',
  asrLabel: 'Asr Juristic',
  prePrayerHadithTitle: 'Hadith Reminder (5 Min Before Prayer)',
  readMore: 'Read More',
  showLess: 'Show Less',
  qiblaBearing: 'Qibla Bearing',
  distanceToKaaba: 'Distance to Kaaba',
  calibrationTitle: 'Sensor Calibration & Manual Fallback',
  calibrationBody:
    'Move your phone in a figure-8 motion away from magnetic cases or metal surfaces. If your browser or device lacks compass sensors, align manually to the exact bearing above.',
  privacyTitle: 'Data & Privacy Policy',
  privacyBody:
    'Noor Prayer stores your settings, Tasbeeh count, and offline prayer schedules locally on your device. Location coordinates are used strictly on-device to calculate prayer times and Qibla direction. Zero personal data is uploaded or sold.',
  prayerNames: {
    FAJR: 'Fajr',
    SUNRISE: 'Sunrise',
    DHUHR: 'Dhuhr',
    ASR: 'Asr',
    MAGHRIB: 'Maghrib',
    ISHA: 'Isha',
  },
};

const BN: UILocaleStrings = {
  appName: 'নূর প্রেয়ার',
  navPrayers: 'নামায',
  navVerify: 'যাচাই',
  navQibla: 'কিবলা',
  navIslamic: 'ইসলামিক',
  navSettings: 'সেটিংস',
  navStudio: 'অ্যান্ড্রয়েড ও iOS',
  testAdhanBtn: 'টেস্ট আযান',
  stopAdhanBtn: 'আযান থামান',
  nextPrayer: 'পরবর্তী ওয়াক্ত',
  currentPrayer: 'চলমান ওয়াক্ত',
  sunrise: 'সূর্যোদয়',
  methodLabel: 'হিসাব পদ্ধতি',
  asrLabel: 'আসর পদ্ধতি',
  prePrayerHadithTitle: 'নামাযের ৫ মিনিট পূর্বের হাদীস',
  readMore: 'আরও পড়ুন',
  showLess: 'সংক্ষেপ করুন',
  qiblaBearing: 'কিবলার দিক',
  distanceToKaaba: 'কাবা শরীফের দূরত্ব',
  calibrationTitle: 'কম্পাস ক্যালিব্রেশন ও ম্যানুয়াল দিক',
  calibrationBody:
    'সঠিক দিকনির্দেশনার জন্য ধাতব বস্তু বা ম্যাগনেটিক কেস থেকে দূরে রেখে ফোনটি ৮ আকৃতিতে ঘোরান। ডিভাইসে কম্পাস সেন্সর না থাকলে উপরের ডিগ্রি অনুযায়ী দিক নির্ধারণ করুন।',
  privacyTitle: 'তথ্য ও গোপনীয়তা নীতি',
  privacyBody:
    'নূর প্রেয়ার আপনার সেটিংস, তাসবীহ ও অফলাইন সময়সূচি শুধুমাত্র আপনার ডিভাইসেই সংরক্ষণ করে। লোকেশন শুধুমাত্র নামাযের সময় ও কিবলার দিক নির্ণয়ে ব্যবহৃত হয়; কোনো ব্যক্তিগত তথ্য সংগ্রহ করা হয় না।',
  prayerNames: {
    FAJR: 'ফজর',
    SUNRISE: 'সূর্যোদয়',
    DHUHR: 'যোহর',
    ASR: 'আসর',
    MAGHRIB: 'মাগরিব',
    ISHA: 'এশা',
  },
};

export function getStrings(lang: AppLanguage): UILocaleStrings {
  return lang === 'bn' ? BN : EN;
}
