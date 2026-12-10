import React, { useState } from 'react';
import { Bell, BellOff, ChevronDown, ChevronUp, MapPin, Sunrise, Volume2 } from 'lucide-react';
import { CALCULATION_METHODS, formatCountdown, formatPrayerClock } from '../core/prayerEngine';
import type {
  DailyPrayerSchedule,
  HadithReminder,
  HijriDate,
  PrayerName,
  PrayerStatusSnapshot,
  UserSettings,
} from '../core/types';
import type { UILocaleStrings } from '../core/strings';

interface HomeDashboardViewProps {
  settings: UserSettings;
  strings: UILocaleStrings;
  todaySchedule: DailyPrayerSchedule;
  status: PrayerStatusSnapshot;
  hijriDate: HijriDate;
  prePrayerHadith: HadithReminder;
  isAdhanPlaying: boolean;
  onTogglePrayerAdhan: (prayer: 'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA') => void;
  onTriggerTestSimulation: () => void;
  onStopAdhan: () => void;
  onOpenSettings: () => void;
}

const OBLIGATORY_PRAYERS: Array<'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA'> = [
  'FAJR',
  'DHUHR',
  'ASR',
  'MAGHRIB',
  'ISHA',
];

export const HomeDashboardView: React.FC<HomeDashboardViewProps> = ({
  settings,
  strings,
  todaySchedule,
  status,
  hijriDate,
  prePrayerHadith,
  isAdhanPlaying,
  onTogglePrayerAdhan,
  onTriggerTestSimulation,
  onStopAdhan,
  onOpenSettings,
}) => {
  const [hadithExpanded, setHadithExpanded] = useState(false);
  const isBn = settings.language === 'bn';

  const gregorianStr = new Intl.DateTimeFormat(isBn ? 'bn-BD' : 'en-US', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date());

  const sunriseEntry = todaySchedule.entries.find((e) => e.prayer === 'SUNRISE')!;
  const methodCfg = CALCULATION_METHODS[settings.calculationMethod];
  const methodDisplay = isBn ? methodCfg.labelBn : methodCfg.labelEn;
  const asrDisplay =
    settings.asrMethod === 'HANAFI'
      ? isBn
        ? 'হানাফী (২x ছায়া)'
        : 'Hanafi (2x Shadow)'
      : isBn
      ? 'শাফেয়ী / স্ট্যান্ডার্ড (১x)'
      : 'Shafi / Standard (1x)';

  const currentWindowLabel = status.currentPrayer
    ? strings.prayerNames[status.currentPrayer]
    : isBn
    ? 'সূর্যোদয় পরবর্তী'
    : 'Post-Sunrise';

  return (
    <div className="space-y-8">
      {/* Top 2-Column Balanced Grid: Hero Sanctuary Countdown + Five Daily Prayers */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        {/* Left: Dominant Focal Anchor — Sanctuary Countdown & Sunrise */}
        <section className="lg:col-span-7 flex flex-col justify-between rounded-3xl bg-[#064E3B] dark:bg-[#0B2922] text-[#ECFDF5] border border-[#064E3B] dark:border-[#1E4D40] p-6 sm:p-8 shadow-sm">
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#A7F3D0]">
              <button
                onClick={onOpenSettings}
                className="inline-flex items-center gap-1.5 hover:text-[#F5D061] transition-colors cursor-pointer min-h-[40px]"
              >
                <MapPin className="w-3.5 h-3.5 shrink-0" />
                <span>
                  {settings.location.cityName}, {settings.location.countryName}
                </span>
                <span aria-hidden="true">·</span>
                <span>{settings.location.isGps ? 'GPS' : isBn ? 'ম্যানুয়াল' : 'Manual'}</span>
              </button>
              <span className="font-mono-tabular">
                {settings.location.latitude.toFixed(2)}°, {settings.location.longitude.toFixed(2)}°
              </span>
            </div>

            <div className="space-y-1">
              <p className="text-sm text-[#D1FAE5]">{gregorianStr}</p>
              <p className="text-base font-medium text-[#F5D061]">
                {hijriDate.day} {isBn ? hijriDate.monthNameBn : hijriDate.monthNameEn} {hijriDate.year} AH
                <span className="mx-2 text-[#A7F3D0]/60" aria-hidden="true">
                  ·
                </span>
                <span className="font-arabic text-lg">{hijriDate.monthNameArabic}</span>
              </p>
            </div>
          </div>

          <div className="my-8 py-6 border-y border-white/15 flex flex-col sm:flex-row sm:items-end justify-between gap-6">
            <div>
              <p className="text-xs tracking-wide text-[#A7F3D0]">{strings.nextPrayer}</p>
              <h1 className="font-display text-4xl sm:text-5xl font-semibold text-white mt-1 text-balance">
                {strings.prayerNames[status.nextPrayer]}
              </h1>
              <p className="font-mono-tabular text-xl text-[#F5D061] mt-2">
                {formatPrayerClock(
                  status.nextPrayerTime.hour,
                  status.nextPrayerTime.minute,
                  settings.use24HourFormat
                )}
              </p>
            </div>

            <div className="sm:text-right">
              <p className="text-xs text-[#A7F3D0]">
                {strings.currentPrayer}: {currentWindowLabel}
              </p>
              <p className="font-mono-tabular text-3xl sm:text-4xl font-semibold text-white mt-1">
                -{formatCountdown(status.remainingMillis)}
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-4 text-xs text-[#D1FAE5]">
            <div className="flex items-center gap-2">
              <Sunrise className="w-4 h-4 text-[#F5D061]" />
              <span>
                {strings.sunrise}:{' '}
                <strong className="font-mono-tabular text-white">
                  {formatPrayerClock(sunriseEntry.hour, sunriseEntry.minute, settings.use24HourFormat)}
                </strong>
              </span>
            </div>

            <div className="flex flex-wrap items-center gap-2 text-[#A7F3D0]">
              <span>{methodDisplay}</span>
              <span aria-hidden="true">·</span>
              <span>{asrDisplay}</span>
            </div>
          </div>
        </section>

        {/* Right: Five Daily Prayers + Per-Prayer Automatic Adhan Toggle */}
        <section className="lg:col-span-5 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 flex flex-col justify-between">
          <div>
            <div className="flex items-center justify-between pb-4 border-b border-[#EFECE4] dark:border-[#1E4D40]">
              <h2 className="font-display text-xl font-semibold text-[#0D1F1A] dark:text-[#ECFDF5]">
                {isBn ? 'দৈনিক পাঁচ ওয়াক্ত নামায' : 'Five Daily Prayers'}
              </h2>
              <span className="text-xs text-[#526961] dark:text-[#A7F3D0]">
                {isBn ? 'খাঁটি আযান' : 'Authentic Adhan'}
              </span>
            </div>

            <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32] mt-2">
              {OBLIGATORY_PRAYERS.map((prayer) => {
                const entry = todaySchedule.entries.find((e) => e.prayer === prayer)!;
                const isNext = status.nextPrayer === prayer;
                const isAdhanOn = settings.notifications.adhanEnabled[prayer];

                return (
                  <div
                    key={prayer}
                    className={`flex items-center justify-between py-3.5 px-3 -mx-3 rounded-xl transition-colors ${
                      isNext ? 'bg-[#FAF3DD] dark:bg-[#133D32]' : ''
                    }`}
                  >
                    <div className="min-w-0">
                      <p
                        className={`text-base font-medium ${
                          isNext
                            ? 'text-[#064E3B] dark:text-[#F5D061] font-semibold'
                            : 'text-[#0D1F1A] dark:text-[#ECFDF5]'
                        }`}
                      >
                        {strings.prayerNames[prayer]}
                      </p>
                      <p className="text-xs text-[#526961] dark:text-[#A7F3D0]/80">
                        {isNext
                          ? strings.nextPrayer
                          : isAdhanOn
                          ? isBn
                            ? 'স্বয়ংক্রিয় আযান চালু'
                            : 'Auto Adhan on'
                          : isBn
                          ? 'নীরব নোটিফিকেশন'
                          : 'Silent alert'}
                      </p>
                    </div>

                    <div className="flex items-center gap-3">
                      <span className="font-mono-tabular text-base font-semibold text-[#0D1F1A] dark:text-[#ECFDF5]">
                        {formatPrayerClock(entry.hour, entry.minute, settings.use24HourFormat)}
                      </span>
                      <button
                        type="button"
                        onClick={() => onTogglePrayerAdhan(prayer)}
                        aria-label={`Toggle Adhan for ${prayer}`}
                        className={`min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl transition-colors cursor-pointer ${
                          isAdhanOn
                            ? 'bg-[#064E3B]/10 text-[#064E3B] dark:bg-[#F5D061]/15 dark:text-[#F5D061]'
                            : 'text-[#84968F] hover:bg-black/5 dark:hover:bg-white/5'
                        }`}
                      >
                        {isAdhanOn ? <Bell className="w-4 h-4" /> : <BellOff className="w-4 h-4" />}
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="pt-4 mt-4 border-t border-[#EFECE4] dark:border-[#1E4D40] flex items-center justify-between gap-3">
            <span className="text-xs text-[#526961] dark:text-[#A7F3D0]">
              {isBn
                ? 'সেহরি শেষ: '
                : 'Sehri Ends: '}
              <strong className="font-mono-tabular text-[#0D1F1A] dark:text-white">
                {formatPrayerClock(todaySchedule.sehriEnd.hour, todaySchedule.sehriEnd.minute, settings.use24HourFormat)}
              </strong>
              <span className="mx-1.5" aria-hidden="true">
                ·
              </span>
              {isBn ? 'ইফতার: ' : 'Iftar: '}
              <strong className="font-mono-tabular text-[#0D1F1A] dark:text-white">
                {formatPrayerClock(todaySchedule.iftarTime.hour, todaySchedule.iftarTime.minute, settings.use24HourFormat)}
              </strong>
            </span>
          </div>
        </section>
      </div>

      {/* Second Row: Pre-Prayer Authentic Hadith + Home Screen Widget Preview & Test Mode */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        {/* Authentic Hadith 5 Minutes Before Prayer */}
        <section className="lg:col-span-7 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col justify-between">
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#526961] dark:text-[#A7F3D0]">
              <span className="font-medium text-[#064E3B] dark:text-[#F5D061]">
                {strings.prePrayerHadithTitle}
              </span>
              <span>
                {isBn ? prePrayerHadith.referenceBn : prePrayerHadith.referenceEn}
              </span>
            </div>

            {prePrayerHadith.arabic && (
              <p className="font-arabic text-2xl sm:text-[26px] leading-[1.9] text-right text-[#0D1F1A] dark:text-[#ECFDF5] pt-2">
                {prePrayerHadith.arabic}
              </p>
            )}

            <p className="text-base leading-relaxed text-[#1F352E] dark:text-[#D1FAE5]">
              {isBn ? prePrayerHadith.bengali : prePrayerHadith.english}
            </p>

            <p className="text-xs text-[#526961] dark:text-[#A7F3D0]/80">
              {isBn ? prePrayerHadith.narratorBn : prePrayerHadith.narratorEn}
            </p>

            {hadithExpanded && (
              <p className="text-sm text-[#526961] dark:text-[#A7F3D0] pt-2 border-t border-[#EFECE4] dark:border-[#1E4D40]">
                {isBn ? prePrayerHadith.contextNoteBn : prePrayerHadith.contextNoteEn}
              </p>
            )}
          </div>

          <div className="pt-4">
            <button
              type="button"
              onClick={() => setHadithExpanded(!hadithExpanded)}
              className="inline-flex items-center gap-1.5 text-sm font-medium text-[#064E3B] dark:text-[#F5D061] hover:underline cursor-pointer min-h-[40px]"
            >
              <span>{hadithExpanded ? strings.showLess : strings.readMore}</span>
              {hadithExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
            </button>
          </div>
        </section>

        {/* Android Home Widget Preview & Developer Test Mode */}
        <section className="lg:col-span-5 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 flex flex-col justify-between space-y-5">
          <div>
            <h2 className="font-display text-lg font-semibold text-[#0D1F1A] dark:text-[#ECFDF5]">
              {isBn ? 'হোম স্ক্রিন উইজেট প্রিভিউ ও টেস্ট মোড' : 'Home Widget Preview & Test Mode'}
            </h2>
            <p className="text-xs text-[#526961] dark:text-[#A7F3D0] mt-1">
              {isBn
                ? 'ওয়াক্তের ৫ মিনিট পূর্বের হাদীস নোটিফিকেশন এবং নির্বাচিত খাঁটি আরবি আযান তাৎক্ষণিক পরীক্ষা করুন।'
                : 'Simulate the 5-minute pre-prayer Hadith alert and automatic authentic Arabic Adhan playback immediately.'}
            </p>

            {/* Live Glance Widget Preview */}
            <div className="mt-4 rounded-2xl bg-[#064E3B] text-[#ECFDF5] p-4 border border-[#0A684F]">
              <div className="flex items-center justify-between gap-2">
                <div>
                  <p className="text-[11px] text-[#A7F3D0]">{settings.location.cityName}</p>
                  <p className="text-base font-semibold text-[#F5D061]">
                    {strings.prayerNames[status.nextPrayer]} ·{' '}
                    <span className="font-mono-tabular">
                      {formatPrayerClock(
                        status.nextPrayerTime.hour,
                        status.nextPrayerTime.minute,
                        settings.use24HourFormat
                      )}
                    </span>
                  </p>
                </div>
                <span className="font-mono-tabular text-sm font-semibold text-white">
                  -{formatCountdown(status.remainingMillis)}
                </span>
              </div>

              <div className="grid grid-cols-5 gap-1.5 mt-4 pt-3 border-t border-white/15 text-center">
                {OBLIGATORY_PRAYERS.map((p: PrayerName) => {
                  const e = todaySchedule.entries.find((item) => item.prayer === p)!;
                  const active = status.nextPrayer === p;
                  return (
                    <div key={p}>
                      <p className={`text-[10px] ${active ? 'text-[#F5D061] font-semibold' : 'text-[#A7F3D0]'}`}>
                        {strings.prayerNames[p]}
                      </p>
                      <p className={`font-mono-tabular text-[11px] mt-0.5 ${active ? 'text-[#F5D061]' : 'text-white'}`}>
                        {formatPrayerClock(e.hour, e.minute, settings.use24HourFormat).replace(/ (AM|PM)/, '')}
                      </p>
                    </div>
                  );
                })}
              </div>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={onTriggerTestSimulation}
              className="flex-1 min-h-[44px] px-4 py-2.5 rounded-xl bg-[#064E3B] hover:bg-[#053D2E] dark:bg-[#E3B84F] dark:hover:bg-[#D4AF37] text-white dark:text-[#051B16] text-sm font-semibold inline-flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <Volume2 className="w-4 h-4" />
              <span>{isBn ? 'প্রাক-নামায হাদীস ও আযান টেস্ট' : 'Simulate Hadith + Authentic Adhan'}</span>
            </button>
            {isAdhanPlaying && (
              <button
                type="button"
                onClick={onStopAdhan}
                className="min-h-[44px] px-4 py-2.5 rounded-xl border border-[#D4AF37] text-sm font-semibold text-[#064E3B] dark:text-[#F5D061] cursor-pointer"
              >
                {strings.stopAdhanBtn}
              </button>
            )}
          </div>
        </section>
      </div>
    </div>
  );
};
