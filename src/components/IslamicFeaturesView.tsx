import React, { useMemo, useState } from 'react';
import { RotateCcw, Search } from 'lucide-react';
import { ALLAH_NAMES_99, DAILY_DUAS, QURAN_SURAHS } from '../core/islamicContent';
import { calculateDailySchedule, formatPrayerClock, toHijriDate } from '../core/prayerEngine';
import type { UserSettings } from '../core/types';

interface IslamicFeaturesViewProps {
  settings: UserSettings;
  tasbeehCount: number;
  onIncrementTasbeeh: () => void;
  onResetTasbeeh: () => void;
}

type SubTab = 'tasbeeh' | 'dua' | 'names' | 'ramadan' | 'quran';

export const IslamicFeaturesView: React.FC<IslamicFeaturesViewProps> = ({
  settings,
  tasbeehCount,
  onIncrementTasbeeh,
  onResetTasbeeh,
}) => {
  const isBn = settings.language === 'bn';
  const [subTab, setSubTab] = useState<SubTab>('tasbeeh');
  const [tasbeehTarget, setTasbeehTarget] = useState<number>(33);
  const [dhikrIndex, setDhikrIndex] = useState<number>(0);
  const [namesSearch, setNamesSearch] = useState<string>('');
  const [selectedSurahNum, setSelectedSurahNum] = useState<number>(1);

  const dhikrs = [
    { ar: 'سُبْحَانَ اللَّهِ', en: 'SubhanAllah', bn: 'সুবহানাল্লাহ' },
    { ar: 'الْحَمْدُ لِلَّهِ', en: 'Alhamdulillah', bn: 'আলহামদুলিল্লাহ' },
    { ar: 'اللَّهُ أَكْبَرُ', en: 'Allahu Akbar', bn: 'আল্লাহু আকবার' },
    { ar: 'أَسْتَغْفِرُ اللَّهَ', en: 'Astaghfirullah', bn: 'আস্তাগফিরুল্লাহ' },
  ];

  const filteredNames = useMemo(() => {
    const q = namesSearch.trim().toLowerCase();
    if (!q) return ALLAH_NAMES_99;
    return ALLAH_NAMES_99.filter(
      (n) =>
        n.transliteration.toLowerCase().includes(q) ||
        n.english.toLowerCase().includes(q) ||
        n.bengali.includes(q)
    );
  }, [namesSearch]);

  const ramadanSchedule = useMemo(() => {
    const base = new Date();
    base.setHours(0, 0, 0, 0);
    return Array.from({ length: 30 }, (_, idx) => {
      const d = new Date(base.getTime() + idx * 86_400_000);
      const sched = calculateDailySchedule(
        d.getFullYear(),
        d.getMonth() + 1,
        d.getDate(),
        d.getTime(),
        settings
      );
      const hijri = toHijriDate(d.getFullYear(), d.getMonth() + 1, d.getDate());
      return {
        day: idx + 1,
        dateLabel: d.toLocaleDateString(isBn ? 'bn-BD' : 'en-US', { month: 'short', day: 'numeric' }),
        hijriLabel: `${hijri.day} ${isBn ? hijri.monthNameBn : hijri.monthNameEn}`,
        sehri: formatPrayerClock(sched.sehriEnd.hour, sched.sehriEnd.minute, settings.use24HourFormat),
        iftar: formatPrayerClock(sched.iftarTime.hour, sched.iftarTime.minute, settings.use24HourFormat),
      };
    });
  }, [settings, isBn]);

  const activeSurah = QURAN_SURAHS.find((s) => s.number === selectedSurahNum) ?? QURAN_SURAHS[0];

  const tabs: Array<{ id: SubTab; label: string }> = [
    { id: 'tasbeeh', label: isBn ? 'তাসবীহ' : 'Tasbeeh' },
    { id: 'dua', label: isBn ? 'দৈনিক দোয়া' : 'Daily Dua' },
    { id: 'names', label: isBn ? '৯৯ নাম' : '99 Names' },
    { id: 'ramadan', label: isBn ? 'রমজান ও ক্যালেন্ডার' : 'Ramadan & Calendar' },
    { id: 'quran', label: isBn ? 'কুরআন' : 'Quran' },
  ];

  const handleTapTasbeeh = () => {
    if (settings.notifications.vibrateEnabled && typeof navigator !== 'undefined' && navigator.vibrate) {
      navigator.vibrate(18);
    }
    onIncrementTasbeeh();
  };

  return (
    <div className="space-y-6">
      {/* Sub-navigation segmented bar */}
      <div className="flex flex-wrap items-center gap-2 p-1.5 rounded-2xl bg-[#EFECE4] dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40]">
        {tabs.map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setSubTab(t.id)}
            className={`min-h-[40px] px-4 py-2 rounded-xl text-sm font-medium whitespace-nowrap shrink-0 transition-colors cursor-pointer ${
              subTab === t.id
                ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                : 'text-[#3F554D] dark:text-[#A7F3D0] hover:text-[#0D1F1A] dark:hover:text-white'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {subTab === 'tasbeeh' && (
        <div className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 max-w-2xl mx-auto space-y-6 text-center">
          <div className="flex flex-wrap justify-center gap-2">
            {dhikrs.map((d, idx) => (
              <button
                key={d.en}
                type="button"
                onClick={() => setDhikrIndex(idx)}
                className={`min-h-[40px] px-3.5 py-1.5 rounded-xl text-xs font-medium cursor-pointer transition-colors ${
                  dhikrIndex === idx
                    ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                    : 'bg-[#F7F6F2] dark:bg-[#07211B] text-[#3F554D] dark:text-[#A7F3D0]'
                }`}
              >
                {isBn ? d.bn : d.en}
              </button>
            ))}
          </div>

          <p className="font-arabic text-4xl text-[#064E3B] dark:text-[#F5D061] py-2">
            {dhikrs[dhikrIndex].ar}
          </p>

          <div className="rounded-3xl bg-[#064E3B] text-white py-10 px-6">
            <p className="font-mono-tabular text-6xl font-bold">{tasbeehCount}</p>
            <p className="text-xs text-[#A7F3D0] mt-2">
              {isBn
                ? `লক্ষ্য: ${tasbeehTarget} · চক্র ${Math.floor(tasbeehCount / tasbeehTarget) + 1}`
                : `Target: ${tasbeehTarget} · Cycle ${Math.floor(tasbeehCount / tasbeehTarget) + 1}`}
            </p>
          </div>

          <div className="flex justify-center gap-2">
            {[33, 99, 100].map((goal) => (
              <button
                key={goal}
                type="button"
                onClick={() => setTasbeehTarget(goal)}
                className={`min-h-[40px] px-4 rounded-xl text-xs font-mono-tabular font-semibold cursor-pointer ${
                  tasbeehTarget === goal
                    ? 'bg-[#FAF3DD] text-[#064E3B] dark:bg-[#133D32] dark:text-[#F5D061]'
                    : 'text-[#526961] dark:text-[#A7F3D0]'
                }`}
              >
                {goal}
              </button>
            ))}
          </div>

          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={handleTapTasbeeh}
              className="flex-1 min-h-[56px] rounded-2xl bg-[#064E3B] hover:bg-[#053D2E] dark:bg-[#E3B84F] dark:hover:bg-[#D4AF37] text-white dark:text-[#051B16] font-semibold text-base cursor-pointer active:scale-[0.99] transition-transform"
            >
              {isBn ? 'গণনা করুন (+১)' : 'Count Dhikr (+1)'}
            </button>
            <button
              type="button"
              onClick={onResetTasbeeh}
              aria-label="Reset Tasbeeh"
              className="min-h-[56px] px-4 rounded-2xl border border-[#E2DDD2] dark:border-[#1E4D40] text-[#526961] dark:text-[#A7F3D0] hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer"
            >
              <RotateCcw className="w-5 h-5" />
            </button>
          </div>
        </div>
      )}

      {subTab === 'dua' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {DAILY_DUAS.map((dua) => (
            <article
              key={dua.id}
              className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-3"
            >
              <div className="flex items-center justify-between gap-2 text-xs text-[#526961] dark:text-[#A7F3D0]">
                <span className="font-semibold text-[#064E3B] dark:text-[#F5D061]">
                  {isBn ? dua.titleBn : dua.titleEn}
                </span>
                <span>{dua.reference}</span>
              </div>
              <p className="font-arabic text-2xl leading-[1.9] text-right text-[#0D1F1A] dark:text-white">
                {dua.arabic}
              </p>
              <p className="text-xs italic text-[#526961] dark:text-[#A7F3D0]">{dua.transliteration}</p>
              <p className="text-sm text-[#1F352E] dark:text-[#D1FAE5]">
                {isBn ? dua.bengali : dua.english}
              </p>
            </article>
          ))}
        </div>
      )}

      {subTab === 'names' && (
        <div className="space-y-4">
          <div className="relative max-w-md">
            <Search className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 text-[#526961] dark:text-[#A7F3D0]" />
            <input
              type="text"
              value={namesSearch}
              onChange={(e) => setNamesSearch(e.target.value)}
              placeholder={isBn ? '৯৯ নাম খুঁজুন...' : 'Search 99 Names of Allah...'}
              className="w-full min-h-[44px] pl-10 pr-4 rounded-xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] text-sm focus:outline-none focus:ring-2 focus:ring-[#D4AF37]"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {filteredNames.map((n) => (
              <div
                key={n.number}
                className="rounded-2xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-4 flex items-center justify-between gap-3"
              >
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-[#0D1F1A] dark:text-white">
                    <span className="font-mono-tabular text-xs text-[#526961] dark:text-[#A7F3D0] mr-1.5">
                      {n.number}.
                    </span>
                    {n.transliteration}
                  </p>
                  <p className="text-xs text-[#526961] dark:text-[#A7F3D0] mt-0.5">
                    {isBn ? n.bengali : n.english}
                  </p>
                </div>
                <span className="font-arabic text-2xl text-[#064E3B] dark:text-[#F5D061] shrink-0">
                  {n.arabic}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}

      {subTab === 'ramadan' && (
        <div className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="font-display text-lg font-semibold">
              {isBn
                ? `৩০ দিনের সেহরি ও ইফতার সময়সূচি (${settings.location.cityName})`
                : `30-Day Sehri & Iftar Timetable (${settings.location.cityName})`}
            </h3>
            <span className="text-xs text-[#526961] dark:text-[#A7F3D0]">
              {isBn ? 'অবস্থান ও হিসাব পদ্ধতি অনুযায়ী স্বয়ংক্রিয় গণনা' : 'Computed dynamically from your coordinates & method'}
            </span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="border-b border-[#EFECE4] dark:border-[#1E4D40] text-xs text-[#526961] dark:text-[#A7F3D0]">
                <tr>
                  <th className="py-2.5 pr-4">{isBn ? 'দিন' : 'Day'}</th>
                  <th className="py-2.5 pr-4">{isBn ? 'ইংরেজি তারিখ' : 'Gregorian'}</th>
                  <th className="py-2.5 pr-4">{isBn ? 'হিজরি তারিখ' : 'Hijri'}</th>
                  <th className="py-2.5 pr-4">{isBn ? 'সেহরি শেষ' : 'Sehri Ends'}</th>
                  <th className="py-2.5">{isBn ? 'ইফতার' : 'Iftar'}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
                {ramadanSchedule.map((row) => (
                  <tr key={row.day}>
                    <td className="py-2.5 pr-4 font-mono-tabular">{row.day}</td>
                    <td className="py-2.5 pr-4">{row.dateLabel}</td>
                    <td className="py-2.5 pr-4 text-[#526961] dark:text-[#A7F3D0]">{row.hijriLabel}</td>
                    <td className="py-2.5 pr-4 font-mono-tabular font-medium">{row.sehri}</td>
                    <td className="py-2.5 font-mono-tabular font-semibold text-[#064E3B] dark:text-[#F5D061]">
                      {row.iftar}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {subTab === 'quran' && (
        <div className="space-y-4">
          <div className="flex flex-wrap gap-2">
            {QURAN_SURAHS.map((surah) => (
              <button
                key={surah.number}
                type="button"
                onClick={() => setSelectedSurahNum(surah.number)}
                className={`min-h-[40px] px-4 py-2 rounded-xl text-sm font-medium cursor-pointer transition-colors ${
                  selectedSurahNum === surah.number
                    ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                    : 'bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40]'
                }`}
              >
                {isBn ? surah.nameBn : surah.nameEn}
              </button>
            ))}
          </div>

          <article className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 space-y-6">
            <div className="flex flex-wrap items-center justify-between gap-2 pb-4 border-b border-[#EFECE4] dark:border-[#1E4D40]">
              <div>
                <h3 className="font-display text-2xl font-semibold">
                  {isBn ? activeSurah.nameBn : activeSurah.nameEn}
                </h3>
                <p className="text-xs text-[#526961] dark:text-[#A7F3D0]">
                  {isBn ? activeSurah.revelationPlaceBn : activeSurah.revelationPlaceEn}
                </p>
              </div>
              <span className="font-arabic text-3xl text-[#064E3B] dark:text-[#F5D061]">
                {activeSurah.nameArabic}
              </span>
            </div>

            <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
              {activeSurah.ayahs.map((ayah) => (
                <div key={ayah.numberInSurah} className="py-5 space-y-3">
                  <p className="font-arabic text-2xl sm:text-3xl leading-[2.1] text-right text-[#0D1F1A] dark:text-white">
                    {ayah.arabic} <span className="text-[#B68A28] text-xl">﴿{ayah.numberInSurah}﴾</span>
                  </p>
                  <p className="text-sm sm:text-base leading-relaxed text-[#1F352E] dark:text-[#D1FAE5]">
                    {isBn ? ayah.bengali : ayah.english}
                  </p>
                </div>
              ))}
            </div>
          </article>
        </div>
      )}
    </div>
  );
};
