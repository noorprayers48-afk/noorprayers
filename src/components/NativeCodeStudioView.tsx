import React, { useEffect, useState } from 'react';
import { Download, FileCode2, FolderGit2, Smartphone } from 'lucide-react';
import type { AppLanguage } from '../core/types';

interface AndroidFile {
  path: string;
  size: number;
  isBinary: boolean;
  content: string | null;
}

interface NativeCodeStudioViewProps {
  language: AppLanguage;
}

export const NativeCodeStudioView: React.FC<NativeCodeStudioViewProps> = ({ language }) => {
  const isBn = language === 'bn';
  const [files, setFiles] = useState<AndroidFile[]>([]);
  const [selectedPath, setSelectedPath] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    fetch('/api/android-files')
      .then((res) => {
        if (!res.ok) throw new Error('Unable to load Android source tree');
        return res.json();
      })
      .then((data: { files: AndroidFile[] }) => {
        if (!active) return;
        setFiles(data.files);
        const preferred =
          data.files.find((f) => f.path.endsWith('PrayerAlarmScheduler.kt')) ??
          data.files.find((f) => !f.isBinary) ??
          data.files[0];
        if (preferred) setSelectedPath(preferred.path);
        setLoading(false);
      })
      .catch((err) => {
        if (!active) return;
        setError(String(err));
        setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const activeFile = files.find((f) => f.path === selectedPath);

  return (
    <div className="space-y-6">
      {/* Architecture Summary + Download Banner */}
      <section className="rounded-3xl bg-[#064E3B] dark:bg-[#0B2922] text-white border border-[#0A684F] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col lg:flex-row lg:items-center justify-between gap-6">
        <div className="space-y-2 max-w-2xl">
          <p className="text-xs text-[#F5D061] font-medium">
            {isBn
              ? 'নেটিভ অ্যান্ড্রয়েড (Kotlin + Jetpack Compose) ও iOS (SwiftUI) আর্কিটেকচার'
              : 'Native Android (Kotlin + Jetpack Compose) & iOS (SwiftUI) Blueprint'}
          </p>
          <h2 className="font-display text-2xl sm:text-3xl font-semibold">
            {isBn
              ? 'সম্পূর্ণ অ্যান্ড্রয়েড স্টুডিও প্রজেক্ট ডাউনলোড করুন'
              : 'Complete Android Studio Codebase Ready to Build'}
          </h2>
          <p className="text-sm text-[#D1FAE5] leading-relaxed">
            {isBn
              ? 'এতে রয়েছে AlarmManager এক্স্যাক্ট অ্যালার্ম, BroadcastReceiver, AdhanPlaybackService, Jetpack Glance হোম উইজেট, SensorManager কিবলা কম্পাস এবং iOS-উপযোগী প্ল্যাটফর্ম-নিরপেক্ষ Kotlin কোর।'
              : 'Includes AlarmManager exact scheduling, Boot/Timezone BroadcastReceivers, foreground AdhanPlaybackService, Jetpack Glance Home Widget, SensorManager Qibla, unit tests, and a pure-Kotlin shared module prepared for iOS SwiftUI.'}
          </p>
        </div>

        <a
          href="/api/download-android-zip"
          download="NoorPrayer-Android.zip"
          className="min-h-[48px] px-6 py-3 rounded-xl bg-[#E3B84F] hover:bg-[#D4AF37] text-[#051B16] font-semibold text-sm inline-flex items-center justify-center gap-2 whitespace-nowrap shrink-0 transition-colors"
        >
          <Download className="w-4 h-4" />
          <span>{isBn ? 'অ্যান্ড্রয়েড প্রজেক্ট (.zip) ডাউনলোড' : 'Download Android Project (.zip)'}</span>
        </a>
      </section>

      {/* Platform Split Comparison: Android Implemented vs iOS Future Plan */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-3">
          <div className="flex items-center gap-2 text-[#064E3B] dark:text-[#F5D061]">
            <Smartphone className="w-5 h-5" />
            <h3 className="font-display text-lg font-semibold">Android Native (:app + :shared)</h3>
          </div>
          <ul className="text-sm space-y-2 text-[#1F352E] dark:text-[#D1FAE5]">
            <li>AlarmManager exact alarms (`setExactAndAllowWhileIdle`) with graceful permission fallback</li>
            <li>`AdhanPlaybackService` foreground MediaPlayer (`USAGE_ALARM`) + WakeLock + Vibration</li>
            <li>`BootCompletedReceiver` & `SystemChangeReceiver` (reboot, timezone, date changes)</li>
            <li>Jetpack Glance `NoorPrayerWidget` + `SensorManager` Qibla compass + DataStore</li>
          </ul>
        </div>

        <div className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 space-y-3">
          <div className="flex items-center gap-2 text-[#064E3B] dark:text-[#F5D061]">
            <FolderGit2 className="w-5 h-5" />
            <h3 className="font-display text-lg font-semibold">Future iOS Plan (SwiftUI + KMP)</h3>
          </div>
          <ul className="text-sm space-y-2 text-[#1F352E] dark:text-[#D1FAE5]">
            <li>Shared `:shared` Kotlin solar engine, Hijri, Qibla, Hadith & strings via XCFramework</li>
            <li>SwiftUI UI + `CoreLocation` + `WidgetKit` timeline synced through App Group</li>
            <li>`UNUserNotificationCenter` with custom `.caf`/`.wav` sounds strictly &lt;30s</li>
            <li>Honest iOS limitation: Silent switch & Focus/DND mute notification audio</li>
          </ul>
        </div>
      </div>

      {/* Interactive File Explorer */}
      <section className="rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] overflow-hidden grid grid-cols-1 lg:grid-cols-12 min-h-[540px]">
        <aside className="lg:col-span-4 border-b lg:border-b-0 lg:border-r border-[#EFECE4] dark:border-[#1E4D40] p-4 max-h-[560px] overflow-y-auto space-y-1">
          <p className="text-xs font-semibold text-[#526961] dark:text-[#A7F3D0] px-2 pb-2">
            android/ ({files.length} files)
          </p>
          {loading && <p className="text-xs px-2 py-4">Loading source tree...</p>}
          {error && <p className="text-xs text-red-600 px-2 py-4">{error}</p>}
          {files.map((file) => (
            <button
              key={file.path}
              type="button"
              onClick={() => setSelectedPath(file.path)}
              className={`w-full text-left px-3 py-2 rounded-xl text-xs flex items-center gap-2 cursor-pointer transition-colors ${
                selectedPath === file.path
                  ? 'bg-[#064E3B] text-white dark:bg-[#E3B84F] dark:text-[#051B16] font-medium'
                  : 'text-[#1F352E] dark:text-[#D1FAE5] hover:bg-[#F7F6F2] dark:hover:bg-[#07211B]'
              }`}
            >
              <FileCode2 className="w-3.5 h-3.5 shrink-0" />
              <span className="truncate font-mono-tabular">{file.path}</span>
            </button>
          ))}
        </aside>

        <div className="lg:col-span-8 flex flex-col bg-[#FAF9F6] dark:bg-[#051B16]">
          <div className="px-5 py-3 border-b border-[#EFECE4] dark:border-[#1E4D40] flex items-center justify-between gap-3">
            <span className="font-mono-tabular text-xs font-medium truncate">
              {selectedPath || 'Select a file'}
            </span>
            {activeFile && (
              <span className="font-mono-tabular text-xs text-[#526961] dark:text-[#A7F3D0]">
                {(activeFile.size / 1024).toFixed(1)} KB
              </span>
            )}
          </div>

          <div className="p-5 overflow-auto max-h-[510px] flex-1">
            {activeFile?.isBinary ? (
              <div className="space-y-3 text-sm">
                <p>Binary short Adhan audio asset ({activeFile.path})</p>
                {activeFile.path.endsWith('.wav') && (
                  <audio
                    controls
                    src={`/audio/${activeFile.path.split('/').pop()}`}
                    className="w-full max-w-md"
                  />
                )}
              </div>
            ) : (
              <pre className="font-mono-tabular text-xs leading-relaxed whitespace-pre text-[#0D1F1A] dark:text-[#D1FAE5]">
                {activeFile?.content ?? ''}
              </pre>
            )}
          </div>
        </div>
      </section>
    </div>
  );
};
