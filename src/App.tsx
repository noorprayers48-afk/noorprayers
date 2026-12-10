import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { AlertTriangle, BookOpen, Clock, Compass, Settings, ShieldCheck, Volume2, X } from 'lucide-react';
import { HomeDashboardView } from './components/HomeDashboardView';
import { QiblaCompassView } from './components/QiblaCompassView';
import { IslamicFeaturesView } from './components/IslamicFeaturesView';
import { SettingsView } from './components/SettingsView';
import { NativeCodeStudioView } from './components/NativeCodeStudioView';
import { ScheduleVerificationView } from './components/ScheduleVerificationView';
import {
  ADHAN_VOICES,
  CUSTOM_VERIFIED_VOICE_ID,
  DEFAULT_FAJR_VOICE_ID,
  DEFAULT_STANDARD_VOICE_ID,
  findAdhanVoiceById,
} from './core/adhanCatalog';
import {
  downloadAndVerifyAdhan,
  getAllAdhanStatuses,
  removeOfflineAdhan,
  resolvePlayableAdhanUrl,
  verifyAndSaveCustomAdhanFile,
} from './core/adhanAudioStorage';
import { CITY_PRESETS, getHadithForPrayer } from './core/islamicContent';
import {
  buildRolling30DaysSchedule,
  compareWithTrustedTimetable,
  formatPrayerClock,
  mapMethodToAlAdhanId,
  resolvePrayerStatus,
  toHijriDate,
} from './core/prayerEngine';
import { getStrings } from './core/strings';
import type {
  AdhanDownloadStatus,
  AuthenticAdhanVoice,
  CityPreset,
  HadithReminder,
  PrayerName,
  RollingScheduleBundle,
  ScheduledWebAlarmStatus,
  TimetableVerificationReport,
  UserSettings,
} from './core/types';

type NavTab = 'prayers' | 'verify' | 'qibla' | 'islamic' | 'settings' | 'studio';

const STORAGE_KEY_SETTINGS = 'noor_prayer_settings_v1';
const STORAGE_KEY_TASBEEH = 'noor_prayer_tasbeeh_v1';
const STORAGE_KEY_ROLLING_30D = 'noor_prayer_rolling_30d_v1';
const STORAGE_KEY_VERIFY = 'noor_prayer_verify_v1';

const DEFAULT_SETTINGS: UserSettings = {
  language: 'en',
  themeMode: 'system',
  location: {
    latitude: 23.8103,
    longitude: 90.4125,
    cityName: 'Dhaka',
    countryName: 'Bangladesh',
    timezoneOffsetHours: 6,
    timezoneId: 'Asia/Dhaka',
    isGps: false,
  },
  calculationMethod: 'ISLAMIC_FOUNDATION_BANGLADESH',
  customFajrAngle: 18,
  customIshaAngle: 18,
  asrMethod: 'HANAFI',
  highLatitudeRule: 'MIDDLE_OF_THE_NIGHT',
  adjustments: { FAJR: 0, SUNRISE: 0, DHUHR: 0, ASR: 0, MAGHRIB: 0, ISHA: 0 },
  notifications: {
    adhanEnabled: { FAJR: true, DHUHR: true, ASR: true, MAGHRIB: true, ISHA: true },
    prePrayerReminderEnabled: true,
    prePrayerMinutesBefore: 5,
    upcomingNotificationEnabled: true,
    arrivingNotificationEnabled: true,
    dailyReminderEnabled: true,
    selectedAdhanVoiceId: DEFAULT_STANDARD_VOICE_ID,
    selectedFajrVoiceId: DEFAULT_FAJR_VOICE_ID,
    volumePercent: 90,
    vibrateEnabled: true,
  },
  use24HourFormat: false,
};

function loadInitialSettings(): UserSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEY_SETTINGS);
    if (!raw) return DEFAULT_SETTINGS;
    const parsed = JSON.parse(raw) as Partial<UserSettings>;
    const mergedNotif = {
      ...DEFAULT_SETTINGS.notifications,
      ...(parsed.notifications || {}),
      adhanEnabled: {
        ...DEFAULT_SETTINGS.notifications.adhanEnabled,
        ...(parsed.notifications?.adhanEnabled || {}),
      },
    };
    const validIds = new Set([...ADHAN_VOICES.map((v) => v.id), CUSTOM_VERIFIED_VOICE_ID]);
    if (!validIds.has(mergedNotif.selectedAdhanVoiceId)) {
      mergedNotif.selectedAdhanVoiceId = DEFAULT_STANDARD_VOICE_ID;
    }
    if (!validIds.has(mergedNotif.selectedFajrVoiceId)) {
      mergedNotif.selectedFajrVoiceId = DEFAULT_FAJR_VOICE_ID;
    }
    return {
      ...DEFAULT_SETTINGS,
      ...parsed,
      notifications: mergedNotif,
    };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadInitialReport(): TimetableVerificationReport {
  try {
    const raw = localStorage.getItem(STORAGE_KEY_VERIFY);
    if (raw) return JSON.parse(raw) as TimetableVerificationReport;
  } catch {
    // ignore
  }
  return {
    status: 'OFFLINE_CACHED',
    calculationSourceName: 'Local Astronomical Solar Engine',
    trustedSourceName: 'AlAdhan Timetable API',
    lastCheckedEpochMillis: 0,
    lastSuccessfulUpdateMillis: Date.now(),
    maxDeltaMinutes: 0,
    discrepancies: [],
    summaryMessageEn: 'Calculated automatically offline from cached location and solar engine.',
    summaryMessageBn: 'সংরক্ষিত অবস্থান ও সোলার ইঞ্জিন থেকে স্বয়ংক্রিয়ভাবে গণনা করা হয়েছে।',
  };
}

export default function App() {
  const [settings, setSettings] = useState<UserSettings>(loadInitialSettings);
  const [tasbeehCount, setTasbeehCount] = useState<number>(() => {
    try {
      return Number(localStorage.getItem(STORAGE_KEY_TASBEEH) || 0);
    } catch {
      return 0;
    }
  });
  const [activeTab, setActiveTab] = useState<NavTab>('prayers');
  const [nowMillis, setNowMillis] = useState<number>(() => Date.now());
  const [locationNotice, setLocationNotice] = useState<string | null>(null);
  const [isAdhanPlaying, setIsAdhanPlaying] = useState<boolean>(false);
  const [previewVoiceId, setPreviewVoiceId] = useState<string | null>(null);
  const [adhanStatuses, setAdhanStatuses] = useState<Record<string, AdhanDownloadStatus>>({});
  const [adhanFeedback, setAdhanFeedback] = useState<string | null>(null);
  const [isVerifying, setIsVerifying] = useState<boolean>(false);
  const [verificationReport, setVerificationReport] = useState<TimetableVerificationReport>(loadInitialReport);
  const [discrepancyDismissed, setDiscrepancyDismissed] = useState<boolean>(false);
  const [activeSimBanner, setActiveSimBanner] = useState<{
    prayer: PrayerName;
    stage: 'hadith' | 'adhan';
    hadith: HadithReminder;
  } | null>(null);

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const activeObjectUrlRef = useRef<string | null>(null);
  const simTimerRef = useRef<number | null>(null);
  const lastTriggeredKeyRef = useRef<string>('');
  const lastVerifiedSignatureRef = useRef<string>('');

  const todayKey = useMemo(() => {
    const d = new Date(nowMillis);
    return `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`;
  }, [nowMillis]);

  // Persist settings & tasbeeh locally for offline access
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY_SETTINGS, JSON.stringify(settings));
    } catch {
      // ignore storage quota
    }
  }, [settings]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY_TASBEEH, String(tasbeehCount));
    } catch {
      // ignore
    }
  }, [tasbeehCount]);

  // Apply Dark / Light / System theme cleanly via .dark class
  useEffect(() => {
    const media = window.matchMedia('(prefers-color-scheme: dark)');
    const apply = () => {
      const dark =
        settings.themeMode === 'dark' || (settings.themeMode === 'system' && media.matches);
      document.documentElement.classList.toggle('dark', dark);
    };
    apply();
    media.addEventListener('change', apply);
    return () => media.removeEventListener('change', apply);
  }, [settings.themeMode]);

  // 1-second live clock ticker (drives countdown + automatic midnight date rollover)
  useEffect(() => {
    const id = window.setInterval(() => setNowMillis(Date.now()), 1000);
    return () => window.clearInterval(id);
  }, []);

  const strings = getStrings(settings.language);
  const isBn = settings.language === 'bn';

  // Automatic 30-day rolling schedule calculation whenever date, location, timezone, or settings change
  const { rollingBundle, todaySchedule, tomorrowSchedule, status, hijriDate, prePrayerHadith } = useMemo(() => {
    const now = new Date(nowMillis);
    const bundle: RollingScheduleBundle = buildRolling30DaysSchedule(settings, now);
    const today = bundle.days[0];
    const tomorrow = bundle.days[1];
    const currentStatus = resolvePrayerStatus(nowMillis, today, tomorrow);
    const hijri = toHijriDate(now.getFullYear(), now.getMonth() + 1, now.getDate());
    const startOfYear = new Date(now.getFullYear(), 0, 0).getTime();
    const dayOfYear = Math.floor((nowMillis - startOfYear) / 86_400_000);
    const hadith = getHadithForPrayer(currentStatus.nextPrayer, dayOfYear);

    return {
      rollingBundle: bundle,
      todaySchedule: today,
      tomorrowSchedule: tomorrow,
      status: currentStatus,
      hijriDate: hijri,
      prePrayerHadith: hadith,
    };
    // Recompute when day rolls over or settings/location change (not every second unless day changes)
  }, [todayKey, settings, Math.floor(nowMillis / 1000)]);

  // Persist 30-day rolling cache offline whenever bundle updates
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY_ROLLING_30D, JSON.stringify(rollingBundle));
    } catch {
      // ignore quota
    }
  }, [todayKey, settings]);

  // Deterministic 5-prayer alarm/schedule audit (avoids duplicates & tracks today/tomorrow rollover)
  const alarmStatuses: ScheduledWebAlarmStatus[] = useMemo(() => {
    const prayers: Array<'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA'> = [
      'FAJR',
      'DHUHR',
      'ASR',
      'MAGHRIB',
      'ISHA',
    ];
    return prayers.map((p, idx) => {
      const tEntry = todaySchedule.entries.find((e) => e.prayer === p)!;
      const tmEntry = tomorrowSchedule.entries.find((e) => e.prayer === p)!;
      const passedToday = tEntry.epochMillis <= nowMillis;
      const target = passedToday ? tmEntry : tEntry;
      return {
        prayer: p,
        targetTimeLabel: formatPrayerClock(target.hour, target.minute, settings.use24HourFormat),
        scheduledForTomorrow: passedToday,
        isScheduled: true,
        timerKey: `#${(passedToday ? 1100 : 1000) + idx}`,
      };
    });
  }, [todaySchedule, tomorrowSchedule, nowMillis, settings.use24HourFormat]);

  const verifyAgainstTrustedApi = useCallback(async () => {
    setIsVerifying(true);
    try {
      const dd = String(todaySchedule.day).padStart(2, '0');
      const mm = String(todaySchedule.month).padStart(2, '0');
      const yyyy = todaySchedule.year;
      const method = mapMethodToAlAdhanId(settings.calculationMethod);
      const school = settings.asrMethod === 'HANAFI' ? 1 : 0;

      const params = new URLSearchParams({
        lat: String(settings.location.latitude),
        lon: String(settings.location.longitude),
        date: `${dd}-${mm}-${yyyy}`,
        method: String(method),
        school: String(school),
      });

      const res = await fetch(`/api/verify-timetable?${params.toString()}`);
      if (!res.ok) throw new Error('Offline or API unavailable');
      const payload = (await res.json()) as {
        ok: boolean;
        sourceName?: string;
        timings?: Partial<Record<PrayerName, string>>;
      };

      if (!payload.ok || !payload.timings) {
        throw new Error('Invalid API response');
      }

      const report = compareWithTrustedTimetable(
        todaySchedule,
        payload.timings,
        payload.sourceName || 'AlAdhan Timetable API',
        settings.calculationMethod,
        3
      );
      setVerificationReport(report);
      if (report.status === 'DISCREPANCY_DETECTED') {
        setDiscrepancyDismissed(false);
      }
      try {
        localStorage.setItem(STORAGE_KEY_VERIFY, JSON.stringify(report));
      } catch {
        // ignore
      }
    } catch {
      const offlineReport: TimetableVerificationReport = {
        status: 'OFFLINE_CACHED',
        calculationSourceName: `Local Astronomical Solar Engine (${settings.calculationMethod})`,
        trustedSourceName: 'AlAdhan Timetable API',
        lastCheckedEpochMillis: Date.now(),
        lastSuccessfulUpdateMillis: Date.now(),
        maxDeltaMinutes: 0,
        discrepancies: [],
        summaryMessageEn: 'Trusted API unreachable; offline astronomical schedule remains active.',
        summaryMessageBn: 'অনলাইন এপিআই পাওয়া যায়নি; অফলাইন সোলার সময়সূচি সক্রিয় রয়েছে।',
      };
      setVerificationReport(offlineReport);
      try {
        localStorage.setItem(STORAGE_KEY_VERIFY, JSON.stringify(offlineReport));
      } catch {
        // ignore
      }
    } finally {
      setIsVerifying(false);
    }
  }, [todaySchedule, settings.calculationMethod, settings.asrMethod, settings.location.latitude, settings.location.longitude]);

  // Automatically verify once per day or whenever location/method/date changes
  useEffect(() => {
    const sig = `${todayKey}|${settings.location.latitude.toFixed(3)},${settings.location.longitude.toFixed(3)}|${settings.calculationMethod}|${settings.asrMethod}`;
    if (lastVerifiedSignatureRef.current === sig) return;
    lastVerifiedSignatureRef.current = sig;
    verifyAgainstTrustedApi();
  }, [todayKey, settings.location.latitude, settings.location.longitude, settings.calculationMethod, settings.asrMethod, verifyAgainstTrustedApi]);

  useEffect(() => {
    getAllAdhanStatuses()
      .then(setAdhanStatuses)
      .catch(() => {});
  }, []);

  const stopAdhanAudio = useCallback(() => {
    if (simTimerRef.current !== null) {
      window.clearTimeout(simTimerRef.current);
      simTimerRef.current = null;
    }
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
      audioRef.current = null;
    }
    if (activeObjectUrlRef.current) {
      URL.revokeObjectURL(activeObjectUrlRef.current);
      activeObjectUrlRef.current = null;
    }
    setIsAdhanPlaying(false);
    setPreviewVoiceId(null);
  }, []);

  const playAdhanVoice = useCallback(
    async (voiceId: string, isFajrFallback = false) => {
      stopAdhanAudio();
      const resolved = await resolvePlayableAdhanUrl(voiceId, isFajrFallback);
      if (!resolved) {
        setAdhanFeedback(
          isBn
            ? 'যাচাইকৃত আযান অডিও পাওয়া যায়নি। প্রথমে ডাউনলোড ও যাচাই করুন।'
            : 'No verified Adhan recording available. Download and verify first.'
        );
        return;
      }

      if (resolved.revokeAfter) {
        activeObjectUrlRef.current = resolved.url;
      }

      const audio = new Audio(resolved.url);
      audio.volume = Math.max(0.1, Math.min(1, settings.notifications.volumePercent / 100));
      audio.onended = () => {
        if (activeObjectUrlRef.current) {
          URL.revokeObjectURL(activeObjectUrlRef.current);
          activeObjectUrlRef.current = null;
        }
        setIsAdhanPlaying(false);
        setPreviewVoiceId(null);
      };
      audioRef.current = audio;
      setIsAdhanPlaying(true);
      setPreviewVoiceId(voiceId);

      audio.play().catch(() => {
        setIsAdhanPlaying(false);
        setPreviewVoiceId(null);
      });

      if (settings.notifications.vibrateEnabled && navigator.vibrate) {
        navigator.vibrate([300, 150, 300]);
      }
    },
    [isBn, settings.notifications.vibrateEnabled, settings.notifications.volumePercent, stopAdhanAudio]
  );

  const handleDownloadAdhanVoice = async (voice: AuthenticAdhanVoice) => {
    setAdhanFeedback(null);
    const res = await downloadAndVerifyAdhan(voice, (stage) => {
      setAdhanStatuses((prev) => ({ ...prev, [voice.id]: stage }));
    });
    setAdhanStatuses((prev) => ({ ...prev, [voice.id]: res.status }));
    if (res.ok) {
      setAdhanFeedback(
        isBn
          ? `${voice.muadhdhinNameBn}-এর পূর্ণাঙ্গ আযান (${Math.round(res.durationSeconds || voice.durationSeconds)} সে.) যাচাই ও অফলাইনে সংরক্ষিত হয়েছে।`
          : `Verified offline: ${voice.muadhdhinNameEn} (${Math.round(res.durationSeconds || voice.durationSeconds)}s authentic MP3).`
      );
    } else {
      setAdhanFeedback(
        isBn
          ? `অডিও ডাউনলোড বা যাচাই ব্যর্থ হয়েছে: ${res.error || ''}`
          : `Download/verification failed: ${res.error || 'Try again'}`
      );
    }
  };

  const handleRemoveDownloadedVoice = async (voiceId: string) => {
    await removeOfflineAdhan(voiceId);
    const refreshed = await getAllAdhanStatuses();
    setAdhanStatuses(refreshed);
    const removed = findAdhanVoiceById(voiceId);
    setSettings((s) => ({
      ...s,
      notifications: {
        ...s.notifications,
        selectedAdhanVoiceId:
          s.notifications.selectedAdhanVoiceId === voiceId && !removed.bundledPublicPath
            ? DEFAULT_STANDARD_VOICE_ID
            : s.notifications.selectedAdhanVoiceId,
        selectedFajrVoiceId:
          s.notifications.selectedFajrVoiceId === voiceId && !removed.bundledPublicPath
            ? DEFAULT_FAJR_VOICE_ID
            : s.notifications.selectedFajrVoiceId,
      },
    }));
  };

  const handleImportCustomAdhanFile = async (file: File) => {
    setAdhanFeedback(isBn ? 'কাস্টম আযান ফাইল যাচাই হচ্ছে...' : 'Verifying custom Adhan recording...');
    const res = await verifyAndSaveCustomAdhanFile(file);
    if (!res.ok) {
      setAdhanFeedback(
        isBn
          ? `ফাইল যাচাই ব্যর্থ: ${res.error || 'অবৈধ অডিও'}`
          : `Verification failed: ${res.error || 'Invalid audio'}`
      );
      return;
    }
    setSettings((s) => ({
      ...s,
      notifications: {
        ...s.notifications,
        selectedAdhanVoiceId: CUSTOM_VERIFIED_VOICE_ID,
        customVerifiedAudioName: file.name,
      },
    }));
    setAdhanFeedback(
      isBn
        ? `যাচাইকৃত কাস্টম আযান (${Math.round(res.durationSeconds)} সে.) স্থায়ীভাবে সংরক্ষিত হয়েছে।`
        : `Verified custom Adhan (${Math.round(res.durationSeconds)}s) saved permanently.`
    );
  };

  // Automatic web playback when an enabled prayer minute matches live clock
  useEffect(() => {
    const d = new Date(nowMillis);
    const hh = d.getHours();
    const mm = d.getMinutes();
    const dateKey = `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}-${hh}:${mm}`;
    if (lastTriggeredKeyRef.current === dateKey) return;

    for (const p of ['FAJR', 'DHUHR', 'ASR', 'MAGHRIB', 'ISHA'] as const) {
      const entry = todaySchedule.entries.find((e) => e.prayer === p);
      if (entry && entry.hour === hh && entry.minute === mm && d.getSeconds() < 3) {
        lastTriggeredKeyRef.current = dateKey;
        if (settings.notifications.adhanEnabled[p]) {
          const voiceId =
            p === 'FAJR'
              ? settings.notifications.selectedFajrVoiceId
              : settings.notifications.selectedAdhanVoiceId;
          void playAdhanVoice(voiceId, p === 'FAJR');
        }
      }
    }
  }, [nowMillis, todaySchedule, settings, playAdhanVoice]);

  const handleTriggerTestSimulation = () => {
    stopAdhanAudio();
    const targetPrayer = status.nextPrayer === 'SUNRISE' ? 'DHUHR' : status.nextPrayer;
    setActiveSimBanner({
      prayer: targetPrayer,
      stage: 'hadith',
      hadith: prePrayerHadith,
    });

    simTimerRef.current = window.setTimeout(() => {
      setActiveSimBanner((prev) => (prev ? { ...prev, stage: 'adhan' } : null));
      const voiceId =
        targetPrayer === 'FAJR'
          ? settings.notifications.selectedFajrVoiceId
          : settings.notifications.selectedAdhanVoiceId;
      void playAdhanVoice(voiceId, targetPrayer === 'FAJR');
    }, 3500);
  };

  const handleRequestGps = () => {
    if (!navigator.geolocation) {
      setLocationNotice(
        isBn ? 'ব্রাউজার GPS সমর্থন করে না; শহর বেছে নিন।' : 'Geolocation unsupported; choose a city preset.'
      );
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const tzOffset = -new Date().getTimezoneOffset() / 60;
        const tzId = Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC';
        setSettings((s) => ({
          ...s,
          location: {
            latitude: pos.coords.latitude,
            longitude: pos.coords.longitude,
            cityName: isBn ? 'বর্তমান GPS অবস্থান' : 'Current GPS Location',
            countryName: tzId,
            timezoneOffsetHours: tzOffset,
            timezoneId: tzId,
            isGps: true,
          },
        }));
        setLocationNotice(
          isBn
            ? `GPS আপডেট হয়েছে (${pos.coords.latitude.toFixed(2)}°, ${pos.coords.longitude.toFixed(2)}°)`
            : `GPS updated (${pos.coords.latitude.toFixed(2)}°, ${pos.coords.longitude.toFixed(2)}°)`
        );
      },
      () => {
        setLocationNotice(
          isBn
            ? 'GPS অনুমতি পাওয়া যায়নি; তালিকা থেকে শহর নির্বাচন করুন।'
            : 'Location permission declined; select a city manually below.'
        );
      }
    );
  };

  const handleSelectCity = (city: CityPreset) => {
    setSettings((s) => ({
      ...s,
      location: {
        latitude: city.latitude,
        longitude: city.longitude,
        cityName: s.language === 'bn' ? city.nameBn : city.nameEn,
        countryName: s.language === 'bn' ? city.countryBn : city.countryEn,
        timezoneOffsetHours: city.timezoneOffsetHours,
        timezoneId: city.timezoneId,
        isGps: false,
      },
      calculationMethod: city.recommendedMethod,
      asrMethod: city.recommendedAsr,
    }));
    setLocationNotice(null);
  };

  const navItems: Array<{ id: NavTab; label: string; icon: typeof Clock }> = [
    { id: 'prayers', label: strings.navPrayers, icon: Clock },
    { id: 'verify', label: strings.navVerify, icon: ShieldCheck },
    { id: 'qibla', label: strings.navQibla, icon: Compass },
    { id: 'islamic', label: strings.navIslamic, icon: BookOpen },
    { id: 'settings', label: strings.navSettings, icon: Settings },
  ];

  return (
    <div className="min-h-screen flex flex-col bg-[#F7F6F2] text-[#0D1F1A] dark:bg-[#051B16] dark:text-[#ECFDF5] islamic-lattice-bg pb-20 md:pb-8">
      {/* Strict 3-Zone Top Bar Contract (5 single-line nav links) */}
      <header className="sticky top-0 z-30 bg-[#F7F6F2]/90 dark:bg-[#051B16]/90 backdrop-blur-md border-b border-[#E2DDD2] dark:border-[#1E4D40]">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-8">
          <button
            type="button"
            onClick={() => setActiveTab('prayers')}
            className="font-display text-xl font-bold tracking-tight text-[#064E3B] dark:text-[#F5D061] whitespace-nowrap shrink-0 cursor-pointer"
          >
            {strings.appName}
          </button>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
            {navItems.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  className={`py-1.5 border-b-2 transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                    active
                      ? 'border-[#064E3B] text-[#064E3B] dark:border-[#F5D061] dark:text-[#F5D061]'
                      : 'border-transparent text-[#526961] dark:text-[#A7F3D0] hover:text-[#0D1F1A] dark:hover:text-white'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}
          </nav>

          <div className="shrink-0">
            <button
              type="button"
              onClick={isAdhanPlaying ? stopAdhanAudio : handleTriggerTestSimulation}
              className="min-h-[40px] px-4 py-2 rounded-xl bg-[#064E3B] hover:bg-[#053D2E] dark:bg-[#E3B84F] dark:hover:bg-[#D4AF37] text-white dark:text-[#051B16] text-xs font-semibold inline-flex items-center gap-1.5 whitespace-nowrap shrink-0 cursor-pointer transition-colors"
            >
              <Volume2 className="w-3.5 h-3.5" />
              <span>{isAdhanPlaying ? strings.stopAdhanBtn : strings.testAdhanBtn}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 sm:py-8 space-y-6">
        {/* Discrepancy Notification Banner (never silently overwrites prayer times) */}
        {verificationReport.status === 'DISCREPANCY_DETECTED' && !discrepancyDismissed && (
          <div className="rounded-2xl bg-amber-50 dark:bg-amber-950/60 border border-amber-300 dark:border-amber-700 p-4 flex items-start justify-between gap-4">
            <div className="flex items-start gap-3">
              <AlertTriangle className="w-5 h-5 text-amber-700 dark:text-amber-300 shrink-0 mt-0.5" />
              <div className="space-y-1 text-sm">
                <p className="font-semibold text-amber-950 dark:text-amber-100">
                  {isBn
                    ? 'নামাযের সময়সূচি যাচাই সতর্কতা'
                    : 'Prayer Timetable Verification Notice'}
                </p>
                <p className="text-xs text-amber-900 dark:text-amber-200">
                  {isBn ? verificationReport.summaryMessageBn : verificationReport.summaryMessageEn}
                </p>
                <button
                  type="button"
                  onClick={() => setActiveTab('verify')}
                  className="text-xs font-semibold text-[#064E3B] dark:text-[#F5D061] underline cursor-pointer pt-1"
                >
                  {isBn ? 'যাচাই স্ক্রিনে বিস্তারিত দেখুন' : 'Inspect details in Verify screen'}
                </button>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setDiscrepancyDismissed(true)}
              aria-label="Dismiss verification notice"
              className="min-h-[40px] min-w-[40px] flex items-center justify-center rounded-xl hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        )}

        {/* Simulated Pre-Prayer Hadith / Active Short Adhan Notification Banner */}
        {activeSimBanner && (
          <div className="rounded-2xl bg-[#064E3B] text-white border border-[#D4AF37] p-5 flex items-start justify-between gap-4 shadow-md">
            <div className="space-y-2">
              <p className="text-xs font-semibold text-[#F5D061]">
                {activeSimBanner.stage === 'hadith'
                  ? `${strings.prayerNames[activeSimBanner.prayer]} (5m) · ${strings.prePrayerHadithTitle}`
                  : `${strings.prayerNames[activeSimBanner.prayer]} · ${
                      isBn ? 'খাঁটি আরবি আযান বাজছে...' : 'Authentic Arabic Adhan Playing...'
                    }`}
              </p>
              {activeSimBanner.stage === 'hadith' ? (
                <>
                  <p className="font-arabic text-xl text-right">{activeSimBanner.hadith.arabic}</p>
                  <p className="text-sm text-[#ECFDF5]">
                    {isBn ? activeSimBanner.hadith.bengali : activeSimBanner.hadith.english}
                  </p>
                  <p className="text-xs text-[#A7F3D0]">
                    {isBn ? activeSimBanner.hadith.referenceBn : activeSimBanner.hadith.referenceEn}
                  </p>
                </>
              ) : (
                <p className="text-sm text-[#ECFDF5]">
                  {isBn
                    ? `${settings.location.cityName} — ওয়াক্ত শুরু হয়েছে। অ্যান্ড্রয়েড ফোনে এটি AlarmManager ও AdhanPlaybackService-এর মাধ্যমে স্ক্রিন বন্ধ থাকলেও চলে।`
                    : `${settings.location.cityName} — Prayer time arrived. On Android phones, AlarmManager & AdhanPlaybackService play this even when closed or locked.`}
                </p>
              )}
            </div>
            <button
              type="button"
              onClick={() => {
                stopAdhanAudio();
                setActiveSimBanner(null);
              }}
              aria-label="Dismiss simulation banner"
              className="min-h-[40px] min-w-[40px] flex items-center justify-center rounded-xl hover:bg-white/10 cursor-pointer shrink-0"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        )}

        {activeTab === 'prayers' && (
          <HomeDashboardView
            settings={settings}
            strings={strings}
            todaySchedule={todaySchedule}
            status={status}
            hijriDate={hijriDate}
            prePrayerHadith={prePrayerHadith}
            isAdhanPlaying={isAdhanPlaying}
            onTogglePrayerAdhan={(prayer) =>
              setSettings((s) => ({
                ...s,
                notifications: {
                  ...s.notifications,
                  adhanEnabled: {
                    ...s.notifications.adhanEnabled,
                    [prayer]: !s.notifications.adhanEnabled[prayer],
                  },
                },
              }))
            }
            onTriggerTestSimulation={handleTriggerTestSimulation}
            onStopAdhan={stopAdhanAudio}
            onOpenSettings={() => setActiveTab('settings')}
          />
        )}

        {activeTab === 'verify' && (
          <ScheduleVerificationView
            settings={settings}
            strings={strings}
            todaySchedule={todaySchedule}
            tomorrowSchedule={tomorrowSchedule}
            rollingBundle={rollingBundle}
            verificationReport={verificationReport}
            alarmStatuses={alarmStatuses}
            isVerifying={isVerifying}
            onVerifyNow={verifyAgainstTrustedApi}
            onRecalculateAlarms={() => {
              lastVerifiedSignatureRef.current = '';
              setNowMillis(Date.now());
              verifyAgainstTrustedApi();
            }}
            onOpenNativeStudio={() => setActiveTab('studio')}
          />
        )}

        {activeTab === 'qibla' && (
          <QiblaCompassView
            settings={settings}
            strings={strings}
            onOpenLocationSettings={() => setActiveTab('settings')}
          />
        )}

        {activeTab === 'islamic' && (
          <IslamicFeaturesView
            settings={settings}
            tasbeehCount={tasbeehCount}
            onIncrementTasbeeh={() => setTasbeehCount((c) => c + 1)}
            onResetTasbeeh={() => setTasbeehCount(0)}
          />
        )}

        {activeTab === 'settings' && (
          <SettingsView
            settings={settings}
            strings={strings}
            isPreviewPlaying={isAdhanPlaying}
            previewVoiceId={previewVoiceId}
            adhanStatuses={adhanStatuses}
            adhanFeedback={adhanFeedback}
            locationNotice={locationNotice}
            onUpdateSettings={setSettings}
            onSelectCity={handleSelectCity}
            onRequestGps={handleRequestGps}
            onDownloadAdhanVoice={handleDownloadAdhanVoice}
            onRemoveDownloadedVoice={handleRemoveDownloadedVoice}
            onImportCustomAdhanFile={handleImportCustomAdhanFile}
            onPreviewAdhanVoice={(voiceId, isFajr) => void playAdhanVoice(voiceId, !!isFajr)}
            onStopPreview={stopAdhanAudio}
            onTriggerTestSimulation={handleTriggerTestSimulation}
            onOpenNativeStudio={() => setActiveTab('studio')}
          />
        )}

        {activeTab === 'studio' && <NativeCodeStudioView language={settings.language} />}
      </main>

      {/* Quiet Footer with Android & iOS Studio Access */}
      <footer className="max-w-6xl w-full mx-auto px-4 sm:px-6 pt-4 pb-6 flex flex-wrap items-center justify-between gap-4 text-xs text-[#526961] dark:text-[#A7F3D0] border-t border-[#E2DDD2]/70 dark:border-[#1E4D40]/70">
        <span>Noor Prayer · {settings.location.cityName}</span>
        <div className="flex items-center gap-4">
          <button
            type="button"
            onClick={() => setActiveTab('verify')}
            className="hover:underline cursor-pointer"
          >
            {strings.navVerify}
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('studio')}
            className="hover:underline cursor-pointer"
          >
            {strings.navStudio}
          </button>
        </div>
      </footer>

      {/* Mobile Fixed Bottom Navigation Bar (15% Sticky Cap Compliant) */}
      <nav className="md:hidden fixed bottom-0 left-0 right-0 z-40 h-16 bg-white/95 dark:bg-[#051B16]/95 backdrop-blur-md border-t border-[#E2DDD2] dark:border-[#1E4D40] grid grid-cols-5 items-center">
        {navItems.map((item) => {
          const Icon = item.icon;
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setActiveTab(item.id)}
              className={`min-h-[44px] flex flex-col items-center justify-center gap-0.5 text-[10px] font-medium cursor-pointer ${
                active
                  ? 'text-[#064E3B] dark:text-[#F5D061]'
                  : 'text-[#526961] dark:text-[#A7F3D0]/75'
              }`}
            >
              <Icon className="w-5 h-5" />
              <span className="truncate max-w-[68px]">{item.label}</span>
            </button>
          );
        })}
      </nav>
    </div>
  );
}
