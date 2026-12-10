export type PrayerName = 'FAJR' | 'SUNRISE' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA';

export type CalculationMethodId =
  | 'ISLAMIC_FOUNDATION_BANGLADESH'
  | 'MWL'
  | 'ISNA'
  | 'EGYPT'
  | 'MAKKAH'
  | 'KARACHI'
  | 'SINGAPORE'
  | 'TEHRAN'
  | 'CUSTOM';

export type AsrMethod = 'SHAFI_STANDARD' | 'HANAFI';
export type HighLatitudeRule = 'NONE' | 'MIDDLE_OF_THE_NIGHT' | 'SEVENTH_OF_THE_NIGHT' | 'TWILIGHT_ANGLE';
export type AppLanguage = 'en' | 'bn';
export type ThemeMode = 'system' | 'light' | 'dark';
export type AdhanDownloadStatus =
  | 'BUNDLED_VERIFIED'
  | 'NOT_DOWNLOADED'
  | 'DOWNLOADING'
  | 'VERIFYING'
  | 'DOWNLOADED_VERIFIED'
  | 'VERIFICATION_FAILED';

export interface AuthenticAdhanVoice {
  id: string;
  muadhdhinNameEn: string;
  muadhdhinNameBn: string;
  titleEn: string;
  titleBn: string;
  durationSeconds: number;
  isFajrSpecific: boolean;
  includesAsSalatuKhayrunMinanNawm: boolean;
  licenseName: string;
  licenseUrl: string;
  bundledPublicPath: string | null;
  localFileName: string;
  expectedBytes: number;
}

export interface AdhanPhraseLine {
  order: number;
  repetitions: number;
  fajrOnly: boolean;
  arabic: string;
  transliteration: string;
  english: string;
  bengali: string;
}

export interface CalculationMethodConfig {
  id: CalculationMethodId;
  labelEn: string;
  labelBn: string;
  fajrAngle: number;
  ishaAngle: number;
  ishaMinutesAfterMaghrib?: number;
  maghribAngle?: number;
}

export interface CityPreset {
  id: string;
  nameEn: string;
  nameBn: string;
  countryEn: string;
  countryBn: string;
  latitude: number;
  longitude: number;
  timezoneOffsetHours: number;
  timezoneId: string;
  recommendedMethod: CalculationMethodId;
  recommendedAsr: AsrMethod;
}

export interface LocationCoordinate {
  latitude: number;
  longitude: number;
  cityName: string;
  countryName: string;
  timezoneOffsetHours: number;
  timezoneId: string;
  isGps: boolean;
}

export interface ManualAdjustments {
  FAJR: number;
  SUNRISE: number;
  DHUHR: number;
  ASR: number;
  MAGHRIB: number;
  ISHA: number;
}

export interface NotificationSettings {
  adhanEnabled: Record<'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA', boolean>;
  prePrayerReminderEnabled: boolean;
  prePrayerMinutesBefore: number;
  upcomingNotificationEnabled: boolean;
  arrivingNotificationEnabled: boolean;
  dailyReminderEnabled: boolean;
  selectedAdhanVoiceId: string;
  selectedFajrVoiceId: string;
  customVerifiedAudioName?: string;
  volumePercent: number;
  vibrateEnabled: boolean;
}

export interface UserSettings {
  language: AppLanguage;
  themeMode: ThemeMode;
  location: LocationCoordinate;
  calculationMethod: CalculationMethodId;
  customFajrAngle: number;
  customIshaAngle: number;
  asrMethod: AsrMethod;
  highLatitudeRule: HighLatitudeRule;
  adjustments: ManualAdjustments;
  notifications: NotificationSettings;
  use24HourFormat: boolean;
}

export interface PrayerTimeEntry {
  prayer: PrayerName;
  hour: number;
  minute: number;
  epochMillis: number;
}

export interface DailyPrayerSchedule {
  year: number;
  month: number;
  day: number;
  entries: PrayerTimeEntry[];
  sehriEnd: PrayerTimeEntry;
  iftarTime: PrayerTimeEntry;
}

export interface PrayerStatusSnapshot {
  currentPrayer: PrayerName | null;
  nextPrayer: PrayerName;
  nextPrayerTime: PrayerTimeEntry;
  remainingMillis: number;
  isSunriseWindow: boolean;
}

export interface HijriDate {
  year: number;
  month: number;
  day: number;
  monthNameArabic: string;
  monthNameEn: string;
  monthNameBn: string;
}

export interface HadithReminder {
  id: string;
  arabic: string;
  english: string;
  bengali: string;
  narratorEn: string;
  narratorBn: string;
  referenceEn: string;
  referenceBn: string;
  contextNoteEn: string;
  contextNoteBn: string;
}

export interface DailyDua {
  id: string;
  titleEn: string;
  titleBn: string;
  arabic: string;
  transliteration: string;
  english: string;
  bengali: string;
  reference: string;
}

export interface AllahName {
  number: number;
  arabic: string;
  transliteration: string;
  english: string;
  bengali: string;
}

export interface QuranAyah {
  numberInSurah: number;
  arabic: string;
  english: string;
  bengali: string;
}

export interface QuranSurah {
  number: number;
  nameArabic: string;
  nameEn: string;
  nameBn: string;
  revelationPlaceEn: string;
  revelationPlaceBn: string;
  ayahs: QuranAyah[];
}

export type VerificationSourceStatus =
  | 'VERIFIED_MATCH'
  | 'DISCREPANCY_DETECTED'
  | 'OFFLINE_CACHED'
  | 'NOT_YET_VERIFIED';

export interface PrayerTimeDiscrepancy {
  prayer: PrayerName;
  calculatedTime: string;
  trustedApiTime: string;
  deltaMinutes: number;
}

export interface TimetableVerificationReport {
  status: VerificationSourceStatus;
  calculationSourceName: string;
  trustedSourceName: string;
  lastCheckedEpochMillis: number;
  lastSuccessfulUpdateMillis: number;
  maxDeltaMinutes: number;
  discrepancies: PrayerTimeDiscrepancy[];
  summaryMessageEn: string;
  summaryMessageBn: string;
}

export interface RollingScheduleBundle {
  generatedAtEpochMillis: number;
  locationKey: string;
  days: DailyPrayerSchedule[];
}

export interface ScheduledWebAlarmStatus {
  prayer: 'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA';
  targetTimeLabel: string;
  scheduledForTomorrow: boolean;
  isScheduled: boolean;
  timerKey: string;
}

