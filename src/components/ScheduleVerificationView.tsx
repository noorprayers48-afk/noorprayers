import React, { useState } from 'react';
import { AlertTriangle, CheckCircle2, Code2, RefreshCw, ShieldCheck, WifiOff } from 'lucide-react';
import { CALCULATION_METHODS, formatPrayerClock } from '../core/prayerEngine';
import type { UILocaleStrings } from '../core/strings';
import type {
  DailyPrayerSchedule,
  RollingScheduleBundle,
  ScheduledWebAlarmStatus,
  TimetableVerificationReport,
  UserSettings,
} from '../core/types';

interface ScheduleVerificationViewProps {
  settings: UserSettings;
  strings: UILocaleStrings;
  todaySchedule: DailyPrayerSchedule;
  tomorrowSchedule: DailyPrayerSchedule;
  rollingBundle: RollingScheduleBundle;
  verificationReport: TimetableVerificationReport;
  alarmStatuses: ScheduledWebAlarmStatus[];
  isVerifying: boolean;
  onVerifyNow: () => void;
  onRecalculateAlarms: () => void;
  onOpenNativeStudio: () => void;
}

const OBLIGATORY: Array<'FAJR' | 'DHUHR' | 'ASR' | 'MAGHRIB' | 'ISHA'> = [
  'FAJR',
  'DHUHR',
  'ASR',
  'MAGHRIB',
  'ISHA',
];

export const ScheduleVerificationView: React.FC<ScheduleVerificationViewProps> = ({
  settings,
  strings,
  todaySchedule,
  tomorrowSchedule,
  rollingBundle,
  verificationReport,
  alarmStatuses,
  isVerifying,
  onVerifyNow,
  onRecalculateAlarms,
  onOpenNativeStudio,
}) => {
  const isBn = settings.language === 'bn';
  const [show30Days, setShow30Days] = useState(false);

  const methodCfg = CALCULATION_METHODS[settings.calculationMethod];
  const methodLabel = isBn ? methodCfg.labelBn : methodCfg.labelEn;
  const lastUpdatedText =
    verificationReport.lastSuccessfulUpdateMillis > 0
      ? new Intl.DateTimeFormat(isBn ? 'bn-BD' : 'en-US', {
          dateStyle: 'medium',
          timeStyle: 'short',
        }).format(new Date(verificationReport.lastSuccessfulUpdateMillis))
      : isBn
      ? 'স্বয়ংক্রিয়ভাবে গণনাকৃত'
      : 'Calculated automatically';

  const statusText = (() => {
    switch (verificationReport.status) {
      case 'VERIFIED_MATCH':
        return isBn ? 'যাচাইকৃত মিল' : 'Verified Match';
      case 'DISCREPANCY_DETECTED':
        return isBn ? 'পার্থক্য শনাক্ত হয়েছে' : 'Discrepancy Detected';
      case 'OFFLINE_CACHED':
        return isBn ? 'অফলাইন ক্যাশড মোড' : 'Offline Cached Engine';
      default:
        return isBn ? 'যাচাই অপেক্ষমাণ' : 'Pending Verification';
    }
  })();

  const displayedDays = show30Days ? rollingBundle.days : rollingBundle.days.slice(0, 7);
  const allFiveScheduled = alarmStatuses.every((a) => a.isScheduled);

  return (
    <div className="space-y-6">
      {/* Top 2-Column Row: Verification Status + Alarm Scheduling Audit */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        <section className="lg:col-span-7 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col justify-between space-y-5">
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2 text-[#064E3B] dark:text-[#F5D061]">
                {verificationReport.status === 'DISCREPANCY_DETECTED' ? (
                  <AlertTriangle className="w-5 h-5 text-amber-600 dark:text-amber-400" />
                ) : verificationReport.status === 'OFFLINE_CACHED' ? (
                  <WifiOff className="w-5 h-5" />
                ) : (
                  <ShieldCheck className="w-5 h-5" />
                )}
                <h1 className="font-display text-2xl font-semibold">
                  {isBn ? 'সময়সূচি যাচাই ও স্বয়ংক্রিয় আপডেট' : 'Prayer Schedule Verification'}
                </h1>
              </div>
              <span className="text-sm font-semibold text-[#064E3B] dark:text-[#F5D061]">
                {statusText}
              </span>
            </div>

            <p className="text-sm leading-relaxed text-[#1F352E] dark:text-[#D1FAE5]">
              {isBn ? verificationReport.summaryMessageBn : verificationReport.summaryMessageEn}
            </p>

            {verificationReport.discrepancies.length > 0 && (
              <div className="rounded-2xl bg-amber-50 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-800/50 p-4 space-y-2">
                <p className="text-xs font-semibold text-amber-900 dark:text-amber-200">
                  {isBn
                    ? 'উৎসের মধ্যে পার্থক্য (স্বয়ংক্রিয়ভাবে সময় পরিবর্তন করা হয়নি):'
                    : 'Source Differences (Calculated Times Preserved):'}
                </p>
                <div className="divide-y divide-amber-200/60 dark:divide-amber-800/40">
                  {verificationReport.discrepancies.map((d) => (
                    <div key={d.prayer} className="py-2 flex items-center justify-between text-xs">
                      <span className="font-medium">{strings.prayerNames[d.prayer]}</span>
                      <span className="font-mono-tabular">
                        {d.calculatedTime} vs {d.trustedApiTime} ({d.deltaMinutes > 0 ? '+' : ''}
                        {d.deltaMinutes}m)
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            )}

            <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32] text-sm pt-2">
              <div className="py-2.5 flex flex-wrap justify-between gap-2">
                <span className="text-[#526961] dark:text-[#A7F3D0]">
                  {isBn ? 'গণনার উৎস' : 'Calculation Source'}
                </span>
                <span className="font-medium">{verificationReport.calculationSourceName}</span>
              </div>
              <div className="py-2.5 flex flex-wrap justify-between gap-2">
                <span className="text-[#526961] dark:text-[#A7F3D0]">{strings.methodLabel}</span>
                <span className="font-medium">{methodLabel}</span>
              </div>
              <div className="py-2.5 flex flex-wrap justify-between gap-2">
                <span className="text-[#526961] dark:text-[#A7F3D0]">
                  {isBn ? 'অবস্থান ও টাইমজোন' : 'Location & Timezone'}
                </span>
                <span className="font-medium">
                  {settings.location.cityName}, {settings.location.countryName} · {settings.location.timezoneId}
                </span>
              </div>
              <div className="py-2.5 flex flex-wrap justify-between gap-2">
                <span className="text-[#526961] dark:text-[#A7F3D0]">
                  {isBn ? 'সর্বশেষ সফল আপডেট' : 'Last Successful Update'}
                </span>
                <span className="font-mono-tabular">{lastUpdatedText}</span>
              </div>
              <div className="py-2.5 flex flex-wrap justify-between gap-2">
                <span className="text-[#526961] dark:text-[#A7F3D0]">
                  {isBn ? 'অফলাইন ক্যাশড সময়সূচি' : 'Offline Rolling Cache'}
                </span>
                <span className="font-mono-tabular">
                  {rollingBundle.days.length} {isBn ? 'দিন প্রস্তুত' : 'days cached'}
                </span>
              </div>
            </div>
          </div>

          <div className="flex flex-wrap gap-3 pt-2">
            <button
              type="button"
              onClick={onVerifyNow}
              disabled={isVerifying}
              className="min-h-[44px] px-5 py-2.5 rounded-xl bg-[#064E3B] hover:bg-[#053D2E] dark:bg-[#E3B84F] dark:hover:bg-[#D4AF37] text-white dark:text-[#051B16] text-sm font-semibold inline-flex items-center gap-2 cursor-pointer disabled:opacity-60 transition-colors"
            >
              <RefreshCw className={`w-4 h-4 ${isVerifying ? 'animate-spin' : ''}`} />
              <span>
                {isVerifying
                  ? isBn
                    ? 'যাচাই চলছে...'
                    : 'Verifying...'
                  : isBn
                  ? 'বিশ্বস্ত এপিআই-এর সাথে যাচাই করুন'
                  : 'Verify Against Trusted API'}
              </span>
            </button>

            <button
              type="button"
              onClick={onOpenNativeStudio}
              className="min-h-[44px] px-4 py-2.5 rounded-xl border border-[#E2DDD2] dark:border-[#1E4D40] text-sm font-medium inline-flex items-center gap-2 hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer"
            >
              <Code2 className="w-4 h-4" />
              <span>{strings.navStudio}</span>
            </button>
          </div>
        </section>

        {/* Alarm Scheduling Verification Audit */}
        <section className="lg:col-span-5 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col justify-between space-y-5">
          <div className="space-y-4">
            <div className="flex items-center justify-between gap-2">
              <h2 className="font-display text-lg font-semibold">
                {isBn ? 'অ্যালার্ম শিডিউলিং অবস্থা' : 'Alarm Scheduling Status'}
              </h2>
              <span className="text-xs font-semibold text-[#064E3B] dark:text-[#F5D061]">
                {allFiveScheduled
                  ? isBn
                    ? '৫টি ওয়াক্তই শিডিউলড'
                    : 'All 5 Prayers Scheduled'
                  : isBn
                  ? 'আংশিক শিডিউলড'
                  : 'Partial'}
              </span>
            </div>

            <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
              {alarmStatuses.map((item) => (
                <div key={item.prayer} className="py-2.5 flex items-center justify-between text-sm">
                  <div>
                    <p className="font-medium">{strings.prayerNames[item.prayer]}</p>
                    <p className="text-xs text-[#526961] dark:text-[#A7F3D0]">
                      {item.scheduledForTomorrow
                        ? isBn
                          ? 'আগামীকালের ওয়াক্ত'
                          : 'Next cycle (Tomorrow)'
                        : isBn
                        ? 'আজকের ওয়াক্ত'
                        : 'Today'}
                      <span className="mx-1.5" aria-hidden="true">
                        ·
                      </span>
                      <span className="font-mono-tabular">{item.timerKey}</span>
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono-tabular font-semibold">{item.targetTimeLabel}</span>
                    <CheckCircle2
                      className={`w-4 h-4 ${
                        item.isScheduled ? 'text-emerald-600 dark:text-[#F5D061]' : 'text-amber-500'
                      }`}
                    />
                  </div>
                </div>
              ))}
            </div>

            <div className="rounded-2xl bg-[#F7F6F2] dark:bg-[#07211B] p-4 text-xs leading-relaxed text-[#526961] dark:text-[#A7F3D0] space-y-1.5">
              <p>
                {isBn
                  ? 'ডুপ্লিকেট প্রতিরোধ: নির্ধারিত রিকোয়েস্ট কোডের মাধ্যমে পুরনো অ্যালার্ম বাতিল করে নতুন অ্যালার্ম সেট করা হয়।'
                  : 'Duplicate Prevention: Outdated alarms are cancelled before scheduling deterministic keys for all 5 prayers.'}
              </p>
              <p>
                {isBn
                  ? 'অ্যান্ড্রয়েড (AlarmManager + WorkManager + BootReceiver) ও iOS (UNUserNotificationCenter 64-queue + BGAppRefreshTask) পৃথকভাবে বাস্তবায়িত।'
                  : 'OS Separation: Android uses AlarmManager + WorkManager + BootReceiver; iOS uses UNUserNotificationCenter (64-item cap) + BGAppRefreshTask.'}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onRecalculateAlarms}
            className="min-h-[44px] w-full rounded-xl border border-[#064E3B] dark:border-[#F5D061] text-[#064E3B] dark:text-[#F5D061] text-sm font-semibold hover:bg-[#064E3B]/5 dark:hover:bg-[#F5D061]/10 transition-colors cursor-pointer"
          >
            {isBn ? 'অ্যালার্ম ও সময়সূচি পুনরায় গণনা করুন' : 'Recalculate & Audit All 5 Alarms'}
          </button>
        </section>
      </div>

      {/* Today vs Tomorrow Schedule Table */}
      <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
        <h2 className="font-display text-xl font-semibold">
          {isBn ? 'আজ ও আগামীকালের নামাযের সময়সূচি' : "Today's & Tomorrow's Prayer Times"}
        </h2>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="border-b border-[#EFECE4] dark:border-[#1E4D40] text-xs text-[#526961] dark:text-[#A7F3D0]">
              <tr>
                <th className="py-2.5 pr-4">{isBn ? 'ওয়াক্ত' : 'Prayer'}</th>
                <th className="py-2.5 pr-4">
                  {isBn ? 'আজ' : 'Today'} ({todaySchedule.year}-{String(todaySchedule.month).padStart(2, '0')}-
                  {String(todaySchedule.day).padStart(2, '0')})
                </th>
                <th className="py-2.5">
                  {isBn ? 'আগামীকাল' : 'Tomorrow'} ({tomorrowSchedule.year}-
                  {String(tomorrowSchedule.month).padStart(2, '0')}-{String(tomorrowSchedule.day).padStart(2, '0')})
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
              {(['FAJR', 'SUNRISE', 'DHUHR', 'ASR', 'MAGHRIB', 'ISHA'] as const).map((p) => {
                const tEntry = todaySchedule.entries.find((e) => e.prayer === p)!;
                const tmEntry = tomorrowSchedule.entries.find((e) => e.prayer === p)!;
                return (
                  <tr key={p}>
                    <td className="py-2.5 pr-4 font-medium">{strings.prayerNames[p]}</td>
                    <td className="py-2.5 pr-4 font-mono-tabular">
                      {formatPrayerClock(tEntry.hour, tEntry.minute, settings.use24HourFormat)}
                    </td>
                    <td className="py-2.5 font-mono-tabular text-[#064E3B] dark:text-[#F5D061] font-semibold">
                      {formatPrayerClock(tmEntry.hour, tmEntry.minute, settings.use24HourFormat)}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      {/* Next 7 Days (Toggleable to Next 30 Days Cached) */}
      <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-display text-xl font-semibold">
              {show30Days
                ? isBn
                  ? 'পরবর্তী ৩০ দিনের প্রস্তুতকৃত সময়সূচি'
                  : 'Next 30 Days Cached Schedule'
                : isBn
                ? 'পরবর্তী ৭ দিনের সময়সূচি'
                : 'Next 7 Days Schedule'}
            </h2>
            <p className="text-xs text-[#526961] dark:text-[#A7F3D0] mt-0.5">
              {isBn
                ? 'লোকেশন, তারিখ বা সেটিংস পরিবর্তনে স্বয়ংক্রিয়ভাবে ৩০ দিনের সময়সূচি পুনর্গণনা হয়।'
                : 'Automatically recalculated for 30 days whenever date, location, timezone, or settings change.'}
            </p>
          </div>

          <div className="flex items-center gap-1 p-1 rounded-xl bg-[#EFECE4] dark:bg-[#07211B]">
            <button
              type="button"
              onClick={() => setShow30Days(false)}
              className={`min-h-[38px] px-3.5 rounded-lg text-xs font-medium cursor-pointer ${
                !show30Days
                  ? 'bg-white dark:bg-[#133D32] text-[#0D1F1A] dark:text-[#F5D061] shadow-sm'
                  : 'text-[#526961] dark:text-[#A7F3D0]'
              }`}
            >
              {isBn ? '৭ দিন' : '7 Days'}
            </button>
            <button
              type="button"
              onClick={() => setShow30Days(true)}
              className={`min-h-[38px] px-3.5 rounded-lg text-xs font-medium cursor-pointer ${
                show30Days
                  ? 'bg-white dark:bg-[#133D32] text-[#0D1F1A] dark:text-[#F5D061] shadow-sm'
                  : 'text-[#526961] dark:text-[#A7F3D0]'
              }`}
            >
              {isBn ? '৩০ দিন' : '30 Days'}
            </button>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="border-b border-[#EFECE4] dark:border-[#1E4D40] text-xs text-[#526961] dark:text-[#A7F3D0]">
              <tr>
                <th className="py-2.5 pr-4">{isBn ? 'তারিখ' : 'Date'}</th>
                {OBLIGATORY.map((p) => (
                  <th key={p} className="py-2.5 pr-3">
                    {strings.prayerNames[p]}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
              {displayedDays.map((daySched, idx) => {
                const dateStr = `${daySched.year}-${String(daySched.month).padStart(2, '0')}-${String(daySched.day).padStart(2, '0')}`;
                return (
                  <tr key={dateStr} className={idx === 0 ? 'bg-[#FAF3DD]/60 dark:bg-[#133D32]/50' : ''}>
                    <td className="py-2.5 pr-4 font-mono-tabular font-medium whitespace-nowrap">
                      {dateStr}
                    </td>
                    {OBLIGATORY.map((p) => {
                      const entry = daySched.entries.find((e) => e.prayer === p)!;
                      return (
                        <td key={p} className="py-2.5 pr-3 font-mono-tabular whitespace-nowrap">
                          {formatPrayerClock(entry.hour, entry.minute, settings.use24HourFormat)}
                        </td>
                      );
                    })}
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
};
