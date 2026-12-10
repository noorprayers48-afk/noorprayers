import type {
  CalculationMethodConfig,
  CalculationMethodId,
  DailyPrayerSchedule,
  HighLatitudeRule,
  HijriDate,
  PrayerName,
  PrayerStatusSnapshot,
  PrayerTimeDiscrepancy,
  PrayerTimeEntry,
  RollingScheduleBundle,
  TimetableVerificationReport,
  UserSettings,
} from './types';

export const CALCULATION_METHODS: Record<CalculationMethodId, CalculationMethodConfig> = {
  ISLAMIC_FOUNDATION_BANGLADESH: {
    id: 'ISLAMIC_FOUNDATION_BANGLADESH',
    labelEn: 'Islamic Foundation Bangladesh (18° / 18°)',
    labelBn: 'ইসলামিক ফাউন্ডেশন বাংলাদেশ (১৮° / ১৮°)',
    fajrAngle: 18.0,
    ishaAngle: 18.0,
  },
  MWL: {
    id: 'MWL',
    labelEn: 'Muslim World League (18° / 17°)',
    labelBn: 'মুসলিম ওয়ার্ল্ড লিগ (১৮° / ১৭°)',
    fajrAngle: 18.0,
    ishaAngle: 17.0,
  },
  ISNA: {
    id: 'ISNA',
    labelEn: 'ISNA North America (15° / 15°)',
    labelBn: 'ইসনা উত্তর আমেরিকা (১৫° / ১৫°)',
    fajrAngle: 15.0,
    ishaAngle: 15.0,
  },
  EGYPT: {
    id: 'EGYPT',
    labelEn: 'Egyptian General Authority (19.5° / 17.5°)',
    labelBn: 'মিশরীয় সাধারণ কর্তৃপক্ষ (১৯.৫° / ১৭.৫°)',
    fajrAngle: 19.5,
    ishaAngle: 17.5,
  },
  MAKKAH: {
    id: 'MAKKAH',
    labelEn: 'Umm al-Qura University, Makkah (18.5° / 90m)',
    labelBn: 'উম্মুল কুরা বিশ্ববিদ্যালয়, মক্কা (১৮.৫° / ৯০মি)',
    fajrAngle: 18.5,
    ishaAngle: 0,
    ishaMinutesAfterMaghrib: 90,
  },
  KARACHI: {
    id: 'KARACHI',
    labelEn: 'Univ. of Islamic Sciences, Karachi (18° / 18°)',
    labelBn: 'করাচি ইসলামিক সায়েন্সেস (১৮° / ১৮°)',
    fajrAngle: 18.0,
    ishaAngle: 18.0,
  },
  SINGAPORE: {
    id: 'SINGAPORE',
    labelEn: 'MUIS Singapore & Southeast Asia (20° / 18°)',
    labelBn: 'মুইস সিঙ্গাপুর ও দক্ষিণ-পূর্ব এশিয়া (২০° / ১৮°)',
    fajrAngle: 20.0,
    ishaAngle: 18.0,
  },
  TEHRAN: {
    id: 'TEHRAN',
    labelEn: 'Inst. of Geophysics, Tehran (17.7° / 14°)',
    labelBn: 'তেহরান ইনস্টিটিউট (১৭.৭° / ১৪°)',
    fajrAngle: 17.7,
    ishaAngle: 14.0,
    maghribAngle: 4.5,
  },
  CUSTOM: {
    id: 'CUSTOM',
    labelEn: 'Custom Twilight Angles',
    labelBn: 'কাস্টম অ্যাঙ্গেল',
    fajrAngle: 18.0,
    ishaAngle: 18.0,
  },
};

const DTR = Math.PI / 180.0;
const RTD = 180.0 / Math.PI;

function fixAngle(a: number): number {
  const res = a - 360.0 * Math.floor(a / 360.0);
  return res < 0 ? res + 360.0 : res;
}

function fixHour(a: number): number {
  const res = a - 24.0 * Math.floor(a / 24.0);
  return res < 0 ? res + 24.0 : res;
}

function toJulianDay(year: number, month: number, day: number): number {
  let y = year;
  let m = month;
  if (m <= 2) {
    y -= 1;
    m += 12;
  }
  const a = Math.floor(y / 100.0);
  const b = 2.0 - a + Math.floor(a / 4.0);
  return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
}

function sunPosition(jd: number): { decl: number; eqTime: number } {
  const d = jd - 2451545.0;
  const g = fixAngle(357.529 + 0.98560028 * d);
  const q = fixAngle(280.459 + 0.98564736 * d);
  const l = fixAngle(q + 1.915 * Math.sin(g * DTR) + 0.020 * Math.sin(2 * g * DTR));
  const e = 23.439 - 0.00000036 * d;
  const ra = Math.atan2(Math.cos(e * DTR) * Math.sin(l * DTR), Math.cos(l * DTR)) * RTD / 15.0;
  const eqTime = q / 15.0 - fixHour(ra);
  const decl = Math.asin(Math.sin(e * DTR) * Math.sin(l * DTR)) * RTD;
  return { decl, eqTime };
}

function computeMidDay(jd: number): number {
  const { eqTime } = sunPosition(jd);
  return fixHour(12.0 - eqTime);
}

function computeSunAngleTime(jd: number, latitude: number, angle: number, isMorning: boolean): number {
  const { decl } = sunPosition(jd);
  const noon = computeMidDay(jd);
  const numerator = -Math.sin(angle * DTR) - Math.sin(decl * DTR) * Math.sin(latitude * DTR);
  const denominator = Math.cos(decl * DTR) * Math.cos(latitude * DTR);
  const cosVal = numerator / denominator;
  if (cosVal < -1.0 || cosVal > 1.0) return Number.NaN;
  const t = Math.acos(cosVal) * RTD / 15.0;
  return isMorning ? noon - t : noon + t;
}

function computeAsrTime(jd: number, latitude: number, shadowFactor: number): number {
  const { decl } = sunPosition(jd);
  const angle = -Math.atan(1.0 / (shadowFactor + Math.tan(Math.abs(latitude - decl) * DTR))) * RTD;
  return computeSunAngleTime(jd, latitude, angle, false);
}

function nightPortion(angle: number, nightHours: number, rule: HighLatitudeRule): number {
  switch (rule) {
    case 'MIDDLE_OF_THE_NIGHT':
      return nightHours * 0.5;
    case 'SEVENTH_OF_THE_NIGHT':
      return nightHours / 7.0;
    case 'TWILIGHT_ANGLE':
      return (angle / 60.0) * nightHours;
    default:
      return nightHours * 0.5;
  }
}

function buildEntry(prayer: PrayerName, totalMinutesRaw: number, dayStartEpochMillis: number): PrayerTimeEntry {
  const wrapped = ((totalMinutesRaw % 1440) + 1440) % 1440;
  return {
    prayer,
    hour: Math.floor(wrapped / 60),
    minute: wrapped % 60,
    epochMillis: dayStartEpochMillis + totalMinutesRaw * 60_000,
  };
}

export function calculateDailySchedule(
  year: number,
  month: number,
  day: number,
  dayStartEpochMillis: number,
  settings: UserSettings
): DailyPrayerSchedule {
  const { latitude, longitude, timezoneOffsetHours } = settings.location;
  const methodCfg = CALCULATION_METHODS[settings.calculationMethod];
  const fajrAngle = settings.calculationMethod === 'CUSTOM' ? settings.customFajrAngle : methodCfg.fajrAngle;
  const ishaAngle = settings.calculationMethod === 'CUSTOM' ? settings.customIshaAngle : methodCfg.ishaAngle;
  const shadowFactor = settings.asrMethod === 'HANAFI' ? 2 : 1;

  const jd = toJulianDay(year, month, day) - longitude / (15.0 * 24.0);

  let fajr = 5.0;
  let sunrise = 6.0;
  let dhuhr = 12.0;
  let asr = 15.0;
  let sunset = 18.0;
  let isha = 19.5;

  for (let i = 0; i < 2; i++) {
    dhuhr = computeMidDay(jd + dhuhr / 24.0);
    sunrise = computeSunAngleTime(jd + sunrise / 24.0, latitude, 0.833, true);
    sunset = computeSunAngleTime(jd + sunset / 24.0, latitude, 0.833, false);
    fajr = computeSunAngleTime(jd + fajr / 24.0, latitude, fajrAngle, true);
    asr = computeAsrTime(jd + asr / 24.0, latitude, shadowFactor);
    isha =
      methodCfg.ishaMinutesAfterMaghrib !== undefined
        ? sunset + methodCfg.ishaMinutesAfterMaghrib / 60.0
        : computeSunAngleTime(jd + isha / 24.0, latitude, ishaAngle, false);
  }

  const tzShift = timezoneOffsetHours - longitude / 15.0;
  fajr += tzShift;
  sunrise += tzShift;
  dhuhr += tzShift;
  asr += tzShift;
  let maghrib = sunset + tzShift;
  isha += tzShift;

  if (methodCfg.maghribAngle && methodCfg.maghribAngle > 0) {
    maghrib = computeSunAngleTime(jd + sunset / 24.0, latitude, methodCfg.maghribAngle, false) + tzShift;
  }

  const nightDuration = fixHour(sunrise - maghrib);
  if (
    Number.isNaN(fajr) ||
    fixHour(sunrise - fajr) > nightPortion(fajrAngle, nightDuration, settings.highLatitudeRule)
  ) {
    if (settings.highLatitudeRule !== 'NONE') {
      fajr = sunrise - nightPortion(fajrAngle, nightDuration, settings.highLatitudeRule);
    }
  }
  if (
    (Number.isNaN(isha) ||
      fixHour(isha - maghrib) > nightPortion(ishaAngle, nightDuration, settings.highLatitudeRule)) &&
    methodCfg.ishaMinutesAfterMaghrib === undefined
  ) {
    if (settings.highLatitudeRule !== 'NONE') {
      isha = maghrib + nightPortion(ishaAngle, nightDuration, settings.highLatitudeRule);
    }
  }

  const adj = settings.adjustments;
  const entries: PrayerTimeEntry[] = [
    buildEntry('FAJR', Math.round(fajr * 60) + adj.FAJR, dayStartEpochMillis),
    buildEntry('SUNRISE', Math.round(sunrise * 60) + adj.SUNRISE, dayStartEpochMillis),
    buildEntry('DHUHR', Math.round(dhuhr * 60) + adj.DHUHR, dayStartEpochMillis),
    buildEntry('ASR', Math.round(asr * 60) + adj.ASR, dayStartEpochMillis),
    buildEntry('MAGHRIB', Math.round(maghrib * 60) + adj.MAGHRIB, dayStartEpochMillis),
    buildEntry('ISHA', Math.round(isha * 60) + adj.ISHA, dayStartEpochMillis),
  ];

  return {
    year,
    month,
    day,
    entries,
    sehriEnd: entries[0],
    iftarTime: entries[4],
  };
}

export function resolvePrayerStatus(
  nowEpochMillis: number,
  today: DailyPrayerSchedule,
  tomorrow: DailyPrayerSchedule
): PrayerStatusSnapshot {
  const get = (p: PrayerName, s: DailyPrayerSchedule) => s.entries.find((e) => e.prayer === p)!;
  const fajr = get('FAJR', today);
  const sunrise = get('SUNRISE', today);
  const dhuhr = get('DHUHR', today);
  const asr = get('ASR', today);
  const maghrib = get('MAGHRIB', today);
  const isha = get('ISHA', today);
  const tomorrowFajr = get('FAJR', tomorrow);

  if (nowEpochMillis < fajr.epochMillis) {
    return { currentPrayer: 'ISHA', nextPrayer: 'FAJR', nextPrayerTime: fajr, remainingMillis: fajr.epochMillis - nowEpochMillis, isSunriseWindow: false };
  }
  if (nowEpochMillis < sunrise.epochMillis) {
    return { currentPrayer: 'FAJR', nextPrayer: 'SUNRISE', nextPrayerTime: sunrise, remainingMillis: sunrise.epochMillis - nowEpochMillis, isSunriseWindow: false };
  }
  if (nowEpochMillis < dhuhr.epochMillis) {
    return { currentPrayer: null, nextPrayer: 'DHUHR', nextPrayerTime: dhuhr, remainingMillis: dhuhr.epochMillis - nowEpochMillis, isSunriseWindow: true };
  }
  if (nowEpochMillis < asr.epochMillis) {
    return { currentPrayer: 'DHUHR', nextPrayer: 'ASR', nextPrayerTime: asr, remainingMillis: asr.epochMillis - nowEpochMillis, isSunriseWindow: false };
  }
  if (nowEpochMillis < maghrib.epochMillis) {
    return { currentPrayer: 'ASR', nextPrayer: 'MAGHRIB', nextPrayerTime: maghrib, remainingMillis: maghrib.epochMillis - nowEpochMillis, isSunriseWindow: false };
  }
  if (nowEpochMillis < isha.epochMillis) {
    return { currentPrayer: 'MAGHRIB', nextPrayer: 'ISHA', nextPrayerTime: isha, remainingMillis: isha.epochMillis - nowEpochMillis, isSunriseWindow: false };
  }
  return {
    currentPrayer: 'ISHA',
    nextPrayer: 'FAJR',
    nextPrayerTime: tomorrowFajr,
    remainingMillis: Math.max(0, tomorrowFajr.epochMillis - nowEpochMillis),
    isSunriseWindow: false,
  };
}

const HIJRI_AR = ['محرم', 'صفر', 'ربيع الأول', 'ربيع الآخر', 'جمادى الأولى', 'جمادى الآخرة', 'رجب', 'شعبان', 'رمضان', 'شوال', 'ذو القعدة', 'ذو الحجة'];
const HIJRI_EN = ['Muharram', 'Safar', "Rabi' al-Awwal", "Rabi' al-Thani", 'Jumada al-Ula', 'Jumada al-Akhirah', 'Rajab', "Sha'ban", 'Ramadan', 'Shawwal', "Dhu al-Qi'dah", 'Dhu al-Hijjah'];
const HIJRI_BN = ['মুহাররম', 'সফর', 'রবিউল আউয়াল', 'রবিউস সানি', 'জমাদিউল আউয়াল', 'জমাদিউস সানি', 'রজব', 'শাবান', 'রমজান', 'শাওয়াল', 'জিলকদ', 'জিলহজ'];

export function toHijriDate(year: number, month: number, day: number): HijriDate {
  const a = Math.floor((14 - month) / 12);
  const y = year + 4800 - a;
  const m = month + 12 * a - 3;
  const jd = day + Math.floor((153 * m + 2) / 5) + 365 * y + Math.floor(y / 4) - Math.floor(y / 100) + Math.floor(y / 400) - 32045;

  const l0 = jd - 1948440 + 10632;
  const n = Math.floor((l0 - 1) / 10631);
  const l1 = l0 - 10631 * n + 354;
  const j = Math.floor((10985 - l1) / 5316) * Math.floor((50 * l1) / 17719) + Math.floor(l1 / 5670) * Math.floor((43 * l1) / 15238);
  const l2 = l1 - (Math.floor((30 - j) / 15) * Math.floor((17719 * j) / 50) + Math.floor(j / 16) * Math.floor((15238 * j) / 43)) + 29;
  const hMonth = Math.floor((24 * l2) / 709);
  const hDay = l2 - Math.floor((709 * hMonth) / 24);
  const hYear = 30 * n + j - 30;
  const idx = Math.max(0, Math.min(11, hMonth - 1));

  return {
    year: hYear,
    month: hMonth,
    day: hDay,
    monthNameArabic: HIJRI_AR[idx],
    monthNameEn: HIJRI_EN[idx],
    monthNameBn: HIJRI_BN[idx],
  };
}

export const KAABA_LAT = 21.422487;
export const KAABA_LON = 39.826206;

export function calculateQiblaBearing(lat: number, lon: number): number {
  const phi1 = lat * DTR;
  const phi2 = KAABA_LAT * DTR;
  const dLon = (KAABA_LON - lon) * DTR;
  const y = Math.sin(dLon) * Math.cos(phi2);
  const x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLon);
  return ((Math.atan2(y, x) * RTD) + 360.0) % 360.0;
}

export function calculateKaabaDistanceKm(lat: number, lon: number): number {
  const dLat = (KAABA_LAT - lat) * DTR;
  const dLon = (KAABA_LON - lon) * DTR;
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(lat * DTR) * Math.cos(KAABA_LAT * DTR) * Math.sin(dLon / 2) ** 2;
  return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

export function formatPrayerClock(hour: number, minute: number, use24h: boolean): string {
  if (use24h) {
    return `${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`;
  }
  const h12 = hour % 12 === 0 ? 12 : hour % 12;
  const suffix = hour < 12 ? 'AM' : 'PM';
  return `${h12}:${String(minute).padStart(2, '0')} ${suffix}`;
}

export function formatCountdown(millis: number): string {
  const totalSec = Math.max(0, Math.floor(millis / 1000));
  const h = Math.floor(totalSec / 3600);
  const m = Math.floor((totalSec % 3600) / 60);
  const s = totalSec % 60;
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

export function buildRolling30DaysSchedule(settings: UserSettings, baseDate: Date = new Date()): RollingScheduleBundle {
  const start = new Date(baseDate.getFullYear(), baseDate.getMonth(), baseDate.getDate());
  const days: DailyPrayerSchedule[] = [];

  for (let offset = 0; offset < 30; offset++) {
    const d = new Date(start.getTime() + offset * 86_400_000);
    days.push(
      calculateDailySchedule(
        d.getFullYear(),
        d.getMonth() + 1,
        d.getDate(),
        d.getTime(),
        settings
      )
    );
  }

  const locationKey = `${settings.location.latitude.toFixed(3)},${settings.location.longitude.toFixed(3)}|${settings.calculationMethod}|${settings.asrMethod}`;
  return {
    generatedAtEpochMillis: Date.now(),
    locationKey,
    days,
  };
}

export function mapMethodToAlAdhanId(method: CalculationMethodId): number {
  switch (method) {
    case 'MWL':
      return 3;
    case 'ISNA':
      return 2;
    case 'EGYPT':
      return 5;
    case 'MAKKAH':
      return 4;
    case 'KARACHI':
    case 'ISLAMIC_FOUNDATION_BANGLADESH':
      return 1;
    case 'SINGAPORE':
      return 11;
    case 'TEHRAN':
      return 7;
    case 'CUSTOM':
    default:
      return 1;
  }
}

function parseHHmmMinutes(raw: string): number | null {
  const clean = raw.trim().split(' ')[0];
  const [hStr, mStr] = clean.split(':');
  const h = Number(hStr);
  const m = Number(mStr);
  if (!Number.isInteger(h) || !Number.isInteger(m) || h < 0 || h > 23 || m < 0 || m > 59) return null;
  return h * 60 + m;
}

export function compareWithTrustedTimetable(
  localSchedule: DailyPrayerSchedule,
  trustedTimings: Partial<Record<PrayerName, string>>,
  trustedSourceName: string,
  methodId: CalculationMethodId,
  toleranceMinutes = 3
): TimetableVerificationReport {
  const now = Date.now();
  const prayers: Array<'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA'> = ['FAJR', 'DHUHR', 'ASR', 'MAGHRIB', 'ISHA'];
  const discrepancies: PrayerTimeDiscrepancy[] = [];
  let maxDelta = 0;

  for (const p of prayers) {
    const entry = localSchedule.entries.find((e) => e.prayer === p);
    const trustedRaw = trustedTimings[p];
    if (!entry || !trustedRaw) continue;

    const apiMin = parseHHmmMinutes(trustedRaw);
    if (apiMin === null) continue;
    const localMin = entry.hour * 60 + entry.minute;
    const delta = apiMin - localMin;
    const absDelta = Math.abs(delta);
    if (absDelta > maxDelta) maxDelta = absDelta;

    if (absDelta > toleranceMinutes) {
      discrepancies.push({
        prayer: p,
        calculatedTime: `${String(entry.hour).padStart(2, '0')}:${String(entry.minute).padStart(2, '0')}`,
        trustedApiTime: `${String(Math.floor(apiMin / 60)).padStart(2, '0')}:${String(apiMin % 60).padStart(2, '0')}`,
        deltaMinutes: delta,
      });
    }
  }

  const calcName = `Local Astronomical Solar Engine (${methodId})`;

  if (discrepancies.length === 0) {
    return {
      status: 'VERIFIED_MATCH',
      calculationSourceName: calcName,
      trustedSourceName,
      lastCheckedEpochMillis: now,
      lastSuccessfulUpdateMillis: now,
      maxDeltaMinutes: maxDelta,
      discrepancies: [],
      summaryMessageEn: `All five daily prayer times match ${trustedSourceName} within ±${toleranceMinutes} min (max difference ${maxDelta}m).`,
      summaryMessageBn: `পাঁচ ওয়াক্তের সময়সূচি ${trustedSourceName}-এর সাথে ±${toleranceMinutes} মিনিটের মধ্যে মিলেছে (সর্বোচ্চ পার্থক্য ${maxDelta} মি.)।`,
    };
  }

  const summaryList = discrepancies
    .map((d) => `${d.prayer} (${d.deltaMinutes > 0 ? '+' : ''}${d.deltaMinutes}m)`)
    .join(', ');

  return {
    status: 'DISCREPANCY_DETECTED',
    calculationSourceName: calcName,
    trustedSourceName,
    lastCheckedEpochMillis: now,
    lastSuccessfulUpdateMillis: now,
    maxDeltaMinutes: maxDelta,
    discrepancies,
    summaryMessageEn: `Discrepancy detected on ${summaryList}. Calculated prayer times were kept; please review your method or manual correction.`,
    summaryMessageBn: `${summaryList}-এ পার্থক্য পাওয়া গেছে। স্বয়ংক্রিয়ভাবে সময় বদলানো হয়নি; পদ্ধতি বা ম্যানুয়াল সমন্বয় যাচাই করুন।`,
  };
}

