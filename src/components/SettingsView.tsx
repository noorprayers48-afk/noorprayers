import React, { useRef, useState } from 'react';
import {
  Check,
  ChevronDown,
  ChevronUp,
  Download,
  MapPin,
  Play,
  ShieldCheck,
  Square,
  Trash2,
  Upload,
} from 'lucide-react';
import {
  ADHAN_VOICES,
  AUTHENTIC_ADHAN_PHRASES,
  CUSTOM_VERIFIED_VOICE_ID,
  findAdhanVoiceById,
  formatDurationClock,
} from '../core/adhanCatalog';
import { CITY_PRESETS } from '../core/islamicContent';
import { CALCULATION_METHODS } from '../core/prayerEngine';
import type { UILocaleStrings } from '../core/strings';
import type {
  AdhanDownloadStatus,
  AppLanguage,
  AsrMethod,
  AuthenticAdhanVoice,
  CalculationMethodId,
  CityPreset,
  HighLatitudeRule,
  PrayerName,
  ThemeMode,
  UserSettings,
} from '../core/types';

interface SettingsViewProps {
  settings: UserSettings;
  strings: UILocaleStrings;
  isPreviewPlaying: boolean;
  previewVoiceId: string | null;
  adhanStatuses: Record<string, AdhanDownloadStatus>;
  adhanFeedback: string | null;
  locationNotice: string | null;
  onUpdateSettings: (updater: (prev: UserSettings) => UserSettings) => void;
  onSelectCity: (city: CityPreset) => void;
  onRequestGps: () => void;
  onDownloadAdhanVoice: (voice: AuthenticAdhanVoice) => void;
  onRemoveDownloadedVoice: (voiceId: string) => void;
  onImportCustomAdhanFile: (file: File) => void;
  onPreviewAdhanVoice: (voiceId: string, isFajr?: boolean) => void;
  onStopPreview: () => void;
  onTriggerTestSimulation: () => void;
  onOpenNativeStudio?: () => void;
}

export const SettingsView: React.FC<SettingsViewProps> = ({
  settings,
  strings,
  isPreviewPlaying,
  previewVoiceId,
  adhanStatuses,
  adhanFeedback,
  locationNotice,
  onUpdateSettings,
  onSelectCity,
  onRequestGps,
  onDownloadAdhanVoice,
  onRemoveDownloadedVoice,
  onImportCustomAdhanFile,
  onPreviewAdhanVoice,
  onStopPreview,
  onTriggerTestSimulation,
  onOpenNativeStudio,
}) => {
  const isBn = settings.language === 'bn';
  const [citySearch, setCitySearch] = useState('');
  const [showAdhanWording, setShowAdhanWording] = useState(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const filteredCities = CITY_PRESETS.filter(
    (c) =>
      c.nameEn.toLowerCase().includes(citySearch.toLowerCase()) ||
      c.nameBn.includes(citySearch) ||
      c.countryEn.toLowerCase().includes(citySearch.toLowerCase())
  );

  const isCustomSelected = settings.notifications.selectedAdhanVoiceId === CUSTOM_VERIFIED_VOICE_ID;
  const activeStandardVoice = findAdhanVoiceById(settings.notifications.selectedAdhanVoiceId);
  const activeFajrVoice = findAdhanVoiceById(settings.notifications.selectedFajrVoiceId);

  const statusLabel = (status: AdhanDownloadStatus | undefined): string => {
    switch (status) {
      case 'BUNDLED_VERIFIED':
        return isBn ? 'অফলাইন অন্তর্ভুক্ত · যাচাইকৃত' : 'Bundled · Verified';
      case 'DOWNLOADED_VERIFIED':
        return isBn ? 'অফলাইন সংরক্ষিত · যাচাইকৃত' : 'Saved Offline · Verified';
      case 'DOWNLOADING':
        return isBn ? 'ডাউনলোড হচ্ছে...' : 'Downloading...';
      case 'VERIFYING':
        return isBn ? 'অডিও যাচাই হচ্ছে...' : 'Verifying Audio...';
      case 'VERIFICATION_FAILED':
        return isBn ? 'যাচাই ব্যর্থ হয়েছে' : 'Verification Failed';
      default:
        return isBn ? 'অনলাইন (ডাউনলোডযোগ্য)' : 'Available to Download';
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
      {/* Left Column: Language, Theme, Location, Calculation Engine */}
      <div className="lg:col-span-5 space-y-6">
        <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-5">
          <h2 className="font-display text-lg font-semibold text-[#064E3B] dark:text-[#F5D061]">
            {isBn ? 'ভাষা, থিম ও সময় ফরম্যাট' : 'Language, Theme & Time Format'}
          </h2>

          <div className="space-y-2">
            <label className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
              {isBn ? 'অ্যাপের ভাষা' : 'App Language'}
            </label>
            <div className="flex gap-2">
              {(['en', 'bn'] as AppLanguage[]).map((lang) => (
                <button
                  key={lang}
                  type="button"
                  onClick={() => onUpdateSettings((s) => ({ ...s, language: lang }))}
                  className={`min-h-[44px] px-4 rounded-xl text-sm font-medium cursor-pointer transition-colors ${
                    settings.language === lang
                      ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                      : 'bg-[#F7F6F2] dark:bg-[#07211B] text-[#3F554D] dark:text-[#A7F3D0]'
                  }`}
                >
                  {lang === 'en' ? 'English' : 'বাংলা (Bengali)'}
                </button>
              ))}
            </div>
          </div>

          <div className="space-y-2">
            <label className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
              {isBn ? 'থিম মোড' : 'Theme Mode'}
            </label>
            <div className="flex flex-wrap gap-2">
              {(['light', 'dark', 'system'] as ThemeMode[]).map((mode) => (
                <button
                  key={mode}
                  type="button"
                  onClick={() => onUpdateSettings((s) => ({ ...s, themeMode: mode }))}
                  className={`min-h-[44px] px-4 rounded-xl text-sm font-medium capitalize cursor-pointer transition-colors ${
                    settings.themeMode === mode
                      ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                      : 'bg-[#F7F6F2] dark:bg-[#07211B] text-[#3F554D] dark:text-[#A7F3D0]'
                  }`}
                >
                  {mode}
                </button>
              ))}
            </div>
          </div>

          <label className="flex items-center justify-between pt-2 border-t border-[#EFECE4] dark:border-[#163C32] cursor-pointer min-h-[44px]">
            <span className="text-sm">{isBn ? '২৪-ঘণ্টা সময় ফরম্যাট' : 'Use 24-Hour Clock'}</span>
            <input
              type="checkbox"
              checked={settings.use24HourFormat}
              onChange={(e) => onUpdateSettings((s) => ({ ...s, use24HourFormat: e.target.checked }))}
              className="w-5 h-5 accent-[#064E3B]"
            />
          </label>
        </section>

        {/* Location Settings */}
        <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-lg font-semibold text-[#064E3B] dark:text-[#F5D061]">
              {isBn ? 'অবস্থান ও বাংলাদেশ/বিশ্ব শহর' : 'Location (GPS & City Presets)'}
            </h2>
            <button
              type="button"
              onClick={onRequestGps}
              className="min-h-[40px] px-3.5 rounded-xl bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
            >
              <MapPin className="w-3.5 h-3.5" />
              <span>{isBn ? 'GPS ব্যবহার করুন' : 'Use GPS'}</span>
            </button>
          </div>

          {locationNotice && (
            <p className="text-xs text-[#064E3B] dark:text-[#F5D061]">{locationNotice}</p>
          )}

          <p className="text-xs text-[#526961] dark:text-[#A7F3D0]">
            {settings.location.cityName}, {settings.location.countryName} ·{' '}
            <span className="font-mono-tabular">
              {settings.location.latitude.toFixed(4)}°, {settings.location.longitude.toFixed(4)}° (UTC
              {settings.location.timezoneOffsetHours >= 0 ? '+' : ''}
              {settings.location.timezoneOffsetHours})
            </span>
          </p>

          <input
            type="text"
            value={citySearch}
            onChange={(e) => setCitySearch(e.target.value)}
            placeholder={
              isBn
                ? 'শহর খুঁজুন (ঢাকা, চট্টগ্রাম, মক্কা, লন্ডন...)'
                : 'Search city (Dhaka, Sylhet, Makkah, London...)'
            }
            className="w-full min-h-[44px] px-3.5 rounded-xl bg-[#F7F6F2] dark:bg-[#07211B] border border-[#E2DDD2] dark:border-[#1E4D40] text-sm focus:outline-none focus:ring-2 focus:ring-[#D4AF37]"
          />

          <div className="max-h-52 overflow-y-auto grid grid-cols-2 sm:grid-cols-3 gap-2">
            {filteredCities.map((city) => {
              const active =
                Math.abs(city.latitude - settings.location.latitude) < 0.05 &&
                Math.abs(city.longitude - settings.location.longitude) < 0.05;
              return (
                <button
                  key={city.id}
                  type="button"
                  onClick={() => onSelectCity(city)}
                  className={`min-h-[42px] px-3 py-2 rounded-xl text-left text-xs transition-colors cursor-pointer ${
                    active
                      ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16] font-semibold'
                      : 'bg-[#F7F6F2] dark:bg-[#07211B] text-[#1F352E] dark:text-[#D1FAE5] hover:bg-[#EFECE4]'
                  }`}
                >
                  <p className="truncate">{isBn ? city.nameBn : city.nameEn}</p>
                  <p className="text-[10px] opacity-75 truncate">{isBn ? city.countryBn : city.countryEn}</p>
                </button>
              );
            })}
          </div>
        </section>

        {/* Calculation Engine */}
        <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
          <h2 className="font-display text-lg font-semibold text-[#064E3B] dark:text-[#F5D061]">
            {isBn ? 'হিসাব পদ্ধতি ও সমন্বয়' : 'Calculation Engine & Manual Adjustments'}
          </h2>

          <div className="space-y-1.5">
            <label className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
              {strings.methodLabel}
            </label>
            <select
              value={settings.calculationMethod}
              onChange={(e) =>
                onUpdateSettings((s) => ({
                  ...s,
                  calculationMethod: e.target.value as CalculationMethodId,
                }))
              }
              className="w-full min-h-[44px] px-3 rounded-xl bg-[#F7F6F2] dark:bg-[#07211B] border border-[#E2DDD2] dark:border-[#1E4D40] text-sm"
            >
              {Object.values(CALCULATION_METHODS).map((m) => (
                <option key={m.id} value={m.id}>
                  {isBn ? m.labelBn : m.labelEn}
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
                {strings.asrLabel}
              </label>
              <select
                value={settings.asrMethod}
                onChange={(e) =>
                  onUpdateSettings((s) => ({ ...s, asrMethod: e.target.value as AsrMethod }))
                }
                className="w-full min-h-[44px] px-3 rounded-xl bg-[#F7F6F2] dark:bg-[#07211B] border border-[#E2DDD2] dark:border-[#1E4D40] text-sm"
              >
                <option value="HANAFI">{isBn ? 'হানাফী (২x ছায়া)' : 'Hanafi (2x Shadow)'}</option>
                <option value="SHAFI_STANDARD">{isBn ? 'শাফেয়ী / স্ট্যান্ডার্ড (১x)' : 'Shafi / Standard (1x)'}</option>
              </select>
            </div>

            <div className="space-y-1.5">
              <label className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
                {isBn ? 'উচ্চ অক্ষাংশ নিয়ম' : 'High-Latitude Rule'}
              </label>
              <select
                value={settings.highLatitudeRule}
                onChange={(e) =>
                  onUpdateSettings((s) => ({
                    ...s,
                    highLatitudeRule: e.target.value as HighLatitudeRule,
                  }))
                }
                className="w-full min-h-[44px] px-3 rounded-xl bg-[#F7F6F2] dark:bg-[#07211B] border border-[#E2DDD2] dark:border-[#1E4D40] text-sm"
              >
                <option value="MIDDLE_OF_THE_NIGHT">Middle of the Night</option>
                <option value="SEVENTH_OF_THE_NIGHT">1/7th of the Night</option>
                <option value="TWILIGHT_ANGLE">Angle Based</option>
                <option value="NONE">None</option>
              </select>
            </div>
          </div>

          <div className="pt-2 space-y-2">
            <p className="text-xs font-medium text-[#526961] dark:text-[#A7F3D0]">
              {isBn ? 'ম্যানুয়াল মিনিট সমন্বয় (-১৫ থেকে +১৫)' : 'Manual Minute Offsets (-15 to +15 min)'}
            </p>
            <div className="grid grid-cols-3 sm:grid-cols-6 gap-2">
              {(['FAJR', 'SUNRISE', 'DHUHR', 'ASR', 'MAGHRIB', 'ISHA'] as PrayerName[]).map((p) => (
                <div key={p} className="space-y-1">
                  <label className="block text-[11px] text-[#526961] dark:text-[#A7F3D0]">
                    {strings.prayerNames[p]}
                  </label>
                  <input
                    type="number"
                    min={-15}
                    max={15}
                    value={settings.adjustments[p]}
                    onChange={(e) => {
                      const val = Math.max(-15, Math.min(15, Number(e.target.value) || 0));
                      onUpdateSettings((s) => ({
                        ...s,
                        adjustments: { ...s.adjustments, [p]: val },
                      }));
                    }}
                    className="w-full min-h-[40px] px-2 rounded-lg bg-[#F7F6F2] dark:bg-[#07211B] border border-[#E2DDD2] dark:border-[#1E4D40] font-mono-tabular text-xs"
                  />
                </div>
              ))}
            </div>
          </div>
        </section>
      </div>

      {/* Right Column: Authentic Islamic Adhan Audio System, Alerts & Privacy */}
      <div className="lg:col-span-7 space-y-6">
        <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-5">
          <div className="space-y-1">
            <h2 className="font-display text-lg font-semibold text-[#064E3B] dark:text-[#F5D061]">
              {isBn ? 'খাঁটি আরবি আযান অডিও ও মুয়াজ্জিন নির্বাচন' : 'Authentic Islamic Adhan Audio System'}
            </h2>
            <p className="text-xs text-[#526961] dark:text-[#A7F3D0] leading-relaxed">
              {isBn
                ? 'কোনো কৃত্রিম সুর বা অ্যালার্ম ধ্বনি নয়—সম্পূর্ণ পাবলিক ডোমেইন মানব-কণ্ঠের আরবি আযান। ব্যবহারের পূর্বে প্রতিটি ফাইল যাচাই করা হয়।'
                : 'Verified full-length human-recorded Arabic Adhan MP3 recordings (Public Domain Mark 1.0). Files are integrity-verified before selection and cached locally for offline playback.'}
            </p>
          </div>

          {/* Active Voice Summary + Preview Full Adhan Buttons */}
          <div className="rounded-2xl bg-[#064E3B] dark:bg-[#07211B] text-[#ECFDF5] border border-[#0A684F] dark:border-[#1E4D40] p-4 space-y-3">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
              <div>
                <p className="text-[#A7F3D0]">
                  {isBn ? 'যোহর, আসর, মাগরিব ও এশার আযান' : 'Standard Prayers (Dhuhr–Isha)'}
                </p>
                <p className="text-sm font-semibold text-white mt-0.5">
                  {isCustomSelected
                    ? settings.notifications.customVerifiedAudioName || 'Custom Verified Recording'
                    : isBn
                    ? activeStandardVoice.muadhdhinNameBn
                    : activeStandardVoice.muadhdhinNameEn}
                </p>
              </div>
              <div>
                <p className="text-[#F5D061]">
                  {isBn ? 'ফজরের আযান (আস-সালাতু খাইরুম মিনান নাওম)' : 'Fajr Adhan (As-Salatu Khayrun Minan-Nawm)'}
                </p>
                <p className="text-sm font-semibold text-white mt-0.5">
                  {isBn ? activeFajrVoice.muadhdhinNameBn : activeFajrVoice.muadhdhinNameEn}
                </p>
              </div>
            </div>

            <div className="flex flex-wrap gap-2 pt-1">
              <button
                type="button"
                onClick={() => {
                  if (
                    isPreviewPlaying &&
                    previewVoiceId === settings.notifications.selectedAdhanVoiceId
                  ) {
                    onStopPreview();
                  } else {
                    onPreviewAdhanVoice(settings.notifications.selectedAdhanVoiceId, false);
                  }
                }}
                className="min-h-[42px] px-4 rounded-xl bg-[#E3B84F] hover:bg-[#D4AF37] text-[#051B16] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors"
              >
                {isPreviewPlaying && previewVoiceId === settings.notifications.selectedAdhanVoiceId ? (
                  <>
                    <Square className="w-3.5 h-3.5" />
                    <span>{isBn ? 'প্রিভিউ থামান' : 'Stop Preview'}</span>
                  </>
                ) : (
                  <>
                    <Play className="w-3.5 h-3.5" />
                    <span>{isBn ? 'পূর্ণাঙ্গ আযান শুনুন' : 'Preview Full Adhan'}</span>
                  </>
                )}
              </button>

              <button
                type="button"
                onClick={() => {
                  if (
                    isPreviewPlaying &&
                    previewVoiceId === settings.notifications.selectedFajrVoiceId
                  ) {
                    onStopPreview();
                  } else {
                    onPreviewAdhanVoice(settings.notifications.selectedFajrVoiceId, true);
                  }
                }}
                className="min-h-[42px] px-4 rounded-xl border border-white/25 hover:bg-white/10 text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer transition-colors"
              >
                {isPreviewPlaying && previewVoiceId === settings.notifications.selectedFajrVoiceId ? (
                  <>
                    <Square className="w-3.5 h-3.5" />
                    <span>{isBn ? 'ফজর থামান' : 'Stop Fajr Preview'}</span>
                  </>
                ) : (
                  <>
                    <Play className="w-3.5 h-3.5" />
                    <span>{isBn ? 'ফজর আযান শুনুন' : 'Preview Fajr Adhan'}</span>
                  </>
                )}
              </button>
            </div>
          </div>

          {adhanFeedback && (
            <p className="text-xs font-medium text-[#064E3B] dark:text-[#F5D061]">{adhanFeedback}</p>
          )}

          {/* Muadhdhin Catalog */}
          <div className="space-y-3">
            {ADHAN_VOICES.map((voice) => {
              const status =
                adhanStatuses[voice.id] ??
                (voice.bundledPublicPath ? 'BUNDLED_VERIFIED' : 'NOT_DOWNLOADED');
              const isReady = status === 'BUNDLED_VERIFIED' || status === 'DOWNLOADED_VERIFIED';
              const isBusy = status === 'DOWNLOADING' || status === 'VERIFYING';
              const isSelectedStd = settings.notifications.selectedAdhanVoiceId === voice.id;
              const isSelectedFajr = settings.notifications.selectedFajrVoiceId === voice.id;
              const isPlayingThis = isPreviewPlaying && previewVoiceId === voice.id;
              const sizeMb = (voice.expectedBytes / (1024 * 1024)).toFixed(1);

              return (
                <div
                  key={voice.id}
                  className={`rounded-2xl p-4 border transition-colors ${
                    isSelectedStd || isSelectedFajr
                      ? 'bg-[#FAF3DD]/60 dark:bg-[#133D32] border-[#D4AF37]/70'
                      : 'bg-[#F7F6F2] dark:bg-[#07211B] border-[#E2DDD2] dark:border-[#1E4D40]'
                  }`}
                >
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div className="space-y-0.5">
                      <p className="text-sm font-semibold text-[#0D1F1A] dark:text-white">
                        {isBn ? voice.muadhdhinNameBn : voice.muadhdhinNameEn}
                      </p>
                      <p className="text-xs text-[#3F554D] dark:text-[#D1FAE5]">
                        {isBn ? voice.titleBn : voice.titleEn}
                      </p>
                      <p className="text-[11px] text-[#526961] dark:text-[#A7F3D0] font-mono-tabular">
                        {formatDurationClock(voice.durationSeconds)} · {sizeMb} MB ·{' '}
                        <a
                          href={voice.licenseUrl}
                          target="_blank"
                          rel="noreferrer"
                          className="underline hover:text-[#064E3B] dark:hover:text-[#F5D061]"
                        >
                          {voice.licenseName}
                        </a>
                      </p>
                    </div>

                    <div className="inline-flex items-center gap-1 text-[11px] font-medium text-[#064E3B] dark:text-[#F5D061]">
                      {isReady && <ShieldCheck className="w-3.5 h-3.5 shrink-0" />}
                      <span>{statusLabel(status)}</span>
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-2 mt-3">
                    {!isReady ? (
                      <button
                        type="button"
                        disabled={isBusy}
                        onClick={() => onDownloadAdhanVoice(voice)}
                        className="min-h-[40px] px-3.5 rounded-xl bg-[#064E3B] hover:bg-[#053D2E] disabled:opacity-50 dark:bg-[#E3B84F] dark:text-[#051B16] text-white text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
                      >
                        <Download className="w-3.5 h-3.5" />
                        <span>
                          {status === 'DOWNLOADING'
                            ? isBn
                              ? 'ডাউনলোড হচ্ছে...'
                              : 'Downloading...'
                            : status === 'VERIFYING'
                            ? isBn
                              ? 'যাচাই হচ্ছে...'
                              : 'Verifying...'
                            : isBn
                            ? 'অফলাইনের জন্য ডাউনলোড করুন'
                            : 'Download Offline'}
                        </span>
                      </button>
                    ) : (
                      <>
                        <button
                          type="button"
                          onClick={() =>
                            isPlayingThis
                              ? onStopPreview()
                              : onPreviewAdhanVoice(voice.id, voice.isFajrSpecific)
                          }
                          className="min-h-[40px] px-3 rounded-xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer"
                        >
                          {isPlayingThis ? (
                            <Square className="w-3.5 h-3.5" />
                          ) : (
                            <Play className="w-3.5 h-3.5" />
                          )}
                          <span>
                            {isPlayingThis
                              ? isBn
                                ? 'থামান'
                                : 'Stop'
                              : isBn
                              ? 'পূর্ণ শুনুন'
                              : 'Preview'}
                          </span>
                        </button>

                        {!voice.isFajrSpecific && (
                          <button
                            type="button"
                            onClick={() =>
                              onUpdateSettings((s) => ({
                                ...s,
                                notifications: {
                                  ...s.notifications,
                                  selectedAdhanVoiceId: voice.id,
                                },
                              }))
                            }
                            className={`min-h-[40px] px-3 rounded-xl text-xs font-semibold inline-flex items-center gap-1 cursor-pointer transition-colors ${
                              isSelectedStd
                                ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                                : 'bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40]'
                            }`}
                          >
                            {isSelectedStd && <Check className="w-3.5 h-3.5" />}
                            <span>{isBn ? 'সাধারণ আযান' : 'Use Standard'}</span>
                          </button>
                        )}

                        {voice.includesAsSalatuKhayrunMinanNawm && (
                          <button
                            type="button"
                            onClick={() =>
                              onUpdateSettings((s) => ({
                                ...s,
                                notifications: {
                                  ...s.notifications,
                                  selectedFajrVoiceId: voice.id,
                                },
                              }))
                            }
                            className={`min-h-[40px] px-3 rounded-xl text-xs font-semibold inline-flex items-center gap-1 cursor-pointer transition-colors ${
                              isSelectedFajr
                                ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16]'
                                : 'bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40]'
                            }`}
                          >
                            {isSelectedFajr && <Check className="w-3.5 h-3.5" />}
                            <span>{isBn ? 'ফজরের আযান' : 'Use for Fajr'}</span>
                          </button>
                        )}

                        {status === 'DOWNLOADED_VERIFIED' && (
                          <button
                            type="button"
                            onClick={() => onRemoveDownloadedVoice(voice.id)}
                            aria-label="Remove offline audio"
                            className="min-h-[40px] px-2.5 rounded-xl text-xs text-[#526961] dark:text-[#A7F3D0] hover:text-red-600 cursor-pointer inline-flex items-center gap-1"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        )}
                      </>
                    )}
                  </div>
                </div>
              );
            })}
          </div>

          {/* User Provided Authentic Local Recording */}
          <div className="pt-1">
            <input
              ref={fileInputRef}
              type="file"
              accept="audio/*"
              className="hidden"
              onChange={(e) => {
                const file = e.target.files?.[0];
                if (file) onImportCustomAdhanFile(file);
                e.target.value = '';
              }}
            />
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="w-full min-h-[44px] px-4 rounded-xl border border-dashed border-[#064E3B]/50 dark:border-[#F5D061]/50 text-xs font-semibold text-[#064E3B] dark:text-[#F5D061] inline-flex items-center justify-center gap-2 cursor-pointer hover:bg-[#F7F6F2] dark:hover:bg-[#07211B]"
            >
              <Upload className="w-4 h-4" />
              <span>
                {isCustomSelected
                  ? isBn
                    ? `কাস্টম যাচাইকৃত আযান সক্রিয় (${settings.notifications.customVerifiedAudioName || ''})`
                    : `Custom Verified Adhan Active (${settings.notifications.customVerifiedAudioName || 'Change'})`
                  : isBn
                  ? 'ডিভাইস থেকে আপনার নিজস্ব পূর্ণাঙ্গ আযান ফাইল যাচাই করে যোগ করুন'
                  : 'Import & Verify Local Complete Adhan Recording (>= 60s)'}
              </span>
            </button>
          </div>

          {/* Expandable Authentic Arabic Adhan Wording & Repetitions */}
          <div className="pt-2 border-t border-[#EFECE4] dark:border-[#163C32]">
            <button
              type="button"
              onClick={() => setShowAdhanWording(!showAdhanWording)}
              className="w-full min-h-[44px] flex items-center justify-between text-xs font-semibold text-[#064E3B] dark:text-[#F5D061] cursor-pointer"
            >
              <span>
                {isBn
                  ? 'পূর্ণাঙ্গ খাঁটি আরবি আযানের পাঠ, পুনরাবৃত্তি ও ফজরের বাক্য'
                  : 'Authentic Islamic Adhan Wording, Repetitions & Fajr Phrase'}
              </span>
              {showAdhanWording ? (
                <ChevronUp className="w-4 h-4" />
              ) : (
                <ChevronDown className="w-4 h-4" />
              )}
            </button>

            {showAdhanWording && (
              <div className="mt-3 space-y-2.5">
                {AUTHENTIC_ADHAN_PHRASES.map((line) => (
                  <div
                    key={line.order}
                    className={`rounded-xl p-3 border ${
                      line.fajrOnly
                        ? 'bg-[#FAF3DD] dark:bg-[#133D32] border-[#D4AF37]'
                        : 'bg-[#F7F6F2] dark:bg-[#07211B] border-[#E2DDD2] dark:border-[#1E4D40]'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2 text-[11px] font-medium text-[#526961] dark:text-[#A7F3D0]">
                      <span>
                        {line.order}. {line.transliteration} ({line.repetitions}×)
                      </span>
                      {line.fajrOnly && (
                        <span className="font-semibold text-[#064E3B] dark:text-[#F5D061]">
                          {isBn ? 'শুধুমাত্র ফজর' : 'Fajr Only'}
                        </span>
                      )}
                    </div>
                    <p className="font-arabic text-xl text-right text-[#0D1F1A] dark:text-white mt-1">
                      {line.arabic}
                    </p>
                    <p className="text-xs text-[#3F554D] dark:text-[#D1FAE5] mt-1">
                      {isBn ? line.bengali : line.english}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Per-Prayer Adhan Toggles & Controls */}
          <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32] pt-2 border-t border-[#EFECE4] dark:border-[#163C32]">
            {(['FAJR', 'DHUHR', 'ASR', 'MAGHRIB', 'ISHA'] as const).map((prayer) => (
              <label
                key={prayer}
                className="flex items-center justify-between py-2.5 cursor-pointer min-h-[44px]"
              >
                <span className="text-sm font-medium">
                  {strings.prayerNames[prayer]} {isBn ? 'আযান' : 'Adhan'}
                </span>
                <input
                  type="checkbox"
                  checked={settings.notifications.adhanEnabled[prayer]}
                  onChange={(e) =>
                    onUpdateSettings((s) => ({
                      ...s,
                      notifications: {
                        ...s.notifications,
                        adhanEnabled: {
                          ...s.notifications.adhanEnabled,
                          [prayer]: e.target.checked,
                        },
                      },
                    }))
                  }
                  className="w-5 h-5 accent-[#064E3B]"
                />
              </label>
            ))}
          </div>

          <div className="space-y-2">
            <div className="flex justify-between text-xs">
              <span>{isBn ? 'ভলিউম' : 'Adhan Volume'}</span>
              <span className="font-mono-tabular font-semibold">{settings.notifications.volumePercent}%</span>
            </div>
            <input
              type="range"
              min={10}
              max={100}
              value={settings.notifications.volumePercent}
              onChange={(e) =>
                onUpdateSettings((s) => ({
                  ...s,
                  notifications: { ...s.notifications, volumePercent: Number(e.target.value) },
                }))
              }
              className="w-full accent-[#064E3B]"
            />
          </div>

          <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
            <label className="flex items-center justify-between py-2.5 cursor-pointer min-h-[44px]">
              <span className="text-sm">{isBn ? 'ভাইব্রেশন' : 'Vibration'}</span>
              <input
                type="checkbox"
                checked={settings.notifications.vibrateEnabled}
                onChange={(e) =>
                  onUpdateSettings((s) => ({
                    ...s,
                    notifications: { ...s.notifications, vibrateEnabled: e.target.checked },
                  }))
                }
                className="w-5 h-5 accent-[#064E3B]"
              />
            </label>
            <label className="flex items-center justify-between py-2.5 cursor-pointer min-h-[44px]">
              <span className="text-sm">
                {isBn
                  ? 'নামাযের ৫ মিনিট পূর্বে হাদীস রিমাইন্ডার'
                  : 'Pre-Prayer Hadith Reminder (5 min before)'}
              </span>
              <input
                type="checkbox"
                checked={settings.notifications.prePrayerReminderEnabled}
                onChange={(e) =>
                  onUpdateSettings((s) => ({
                    ...s,
                    notifications: {
                      ...s.notifications,
                      prePrayerReminderEnabled: e.target.checked,
                    },
                  }))
                }
                className="w-5 h-5 accent-[#064E3B]"
              />
            </label>
            <label className="flex items-center justify-between py-2.5 cursor-pointer min-h-[44px]">
              <span className="text-sm">{isBn ? 'দৈনিক ইসলামিক রিমাইন্ডার' : 'Daily Islamic Reminder'}</span>
              <input
                type="checkbox"
                checked={settings.notifications.dailyReminderEnabled}
                onChange={(e) =>
                  onUpdateSettings((s) => ({
                    ...s,
                    notifications: { ...s.notifications, dailyReminderEnabled: e.target.checked },
                  }))
                }
                className="w-5 h-5 accent-[#064E3B]"
              />
            </label>
          </div>
        </section>

        {/* Privacy, Test Mode & About */}
        <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-4">
          <h2 className="font-display text-lg font-semibold text-[#064E3B] dark:text-[#F5D061]">
            {strings.privacyTitle}
          </h2>
          <p className="text-xs leading-relaxed text-[#526961] dark:text-[#A7F3D0]">
            {strings.privacyBody}
          </p>
          <div className="pt-2 flex flex-wrap items-center justify-between gap-3 border-t border-[#EFECE4] dark:border-[#163C32]">
            <span className="text-xs text-[#526961] dark:text-[#A7F3D0]">
              Noor Prayer · Authentic Public Domain Adhan + Kotlin/Swift Core
            </span>
            <div className="flex flex-wrap gap-2">
              {onOpenNativeStudio && (
                <button
                  type="button"
                  onClick={onOpenNativeStudio}
                  className="min-h-[44px] px-4 rounded-xl border border-[#064E3B] dark:border-[#F5D061] text-[#064E3B] dark:text-[#F5D061] text-xs font-semibold cursor-pointer"
                >
                  {strings.navStudio}
                </button>
              )}
              <button
                type="button"
                onClick={onTriggerTestSimulation}
                className="min-h-[44px] px-4 rounded-xl bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16] text-xs font-semibold cursor-pointer"
              >
                {isBn ? 'টেস্ট মোড চালান' : 'Run Test Simulation'}
              </button>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};
