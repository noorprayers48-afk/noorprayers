# Noor Prayer — iOS Implementation Plan (SwiftUI + Shared Logic)

## 1. Shared vs. Platform-Specific Separation

The Kotlin `:shared` module (`com.noorprayer.shared`) contains zero Android dependencies and is structured for direct reuse via **Kotlin Multiplatform (KMP)** compiled into an `XCFramework` (`NoorPrayerShared.xcframework`), or direct 1:1 Swift translation if preferred.

### Shared Core (Reused Directly via KMP XCFramework)
- `SolarPrayerCalculator`: Astronomical solar position, Fajr/Isha angles, Hanafi/Shafi Asr shadow factor, high-latitude fallback, manual offsets, Sehri & Iftar times.
- `HijriCalendar`: Algorithmic Hijri date conversion + Arabic/English/Bengali month labels.
- `QiblaCalculator`: Great-circle spherical bearing & distance to Makkah.
- `IslamicContentRepository`: Verified Hadiths, Daily Duas, 99 Names of Allah, Quran Surahs, and Bangladesh + Worldwide City Presets.
- `AppStrings` (`EnglishStrings` / `BengaliStrings`) and `UserSettings` schema.

### Platform-Specific iOS Components (To Be Built Separately in Swift)
1. **UI Layer (SwiftUI)**:
   - `HomeDashboardView`, `QiblaCompassView`, `IslamicFeaturesView`, `SettingsView`.
   - Dark Emerald (`#051B16`, `#064E3B`) & Gold (`#D4AF37`, `#F5D061`) `Color` assets + `IslamicPatternShape` (`Path`) + Bengali/Arabic font fallback.
2. **Location (`CoreLocation`)**:
   - `CLLocationManager` (`requestWhenInUseAuthorization()`) + `CLGeocoder` reverse lookup, falling back cleanly to manual city selection.
3. **Compass (`CoreLocation` Heading)**:
   - `CLLocationManager.startUpdatingHeading()` using `CLHeading.trueHeading` for smooth Qibla arrow rotation.
4. **Local Persistence (`UserDefaults` / `AppGroup`)**:
   - Store `UserSettings` in an App Group `UserDefaults(suiteName: "group.com.noorprayer.shared")` so both the main app and WidgetKit extension stay offline-synchronized.
5. **Authentic Islamic Adhan Storage & Notifications (`AdhanAudioLibrary` + `UNUserNotificationCenter`)**:
   - Store verified Public Domain Mark 1.0 human-recorded Arabic Adhan MP3s locally (`Documents/AdhanAudio/`) after checking byte integrity, MP3 headers, and `AVURLAsset` `duration >= 60s`.
   - Play the complete Adhan (including Fajr *"As-Salatu Khayrun Minan-Nawm"*) in-app or on notification tap via `AVAudioPlayer` (`AVAudioSession.Category.playback`).
   - For locked/backgrounded `UNNotificationRequest` banners (up to 64 rolling items), attach an authentic <= 28-second Arabic Takbeer + Shahada `.caf` excerpt (`nasser_al_qatami_excerpt_28s.caf`, `mishary_fajr_excerpt_28s.caf`) derived from the same verified recording — never synthetic tones or alarm chimes.
6. **Home Screen Widget (`WidgetKit`)**:
   - `TimelineProvider` reading the App Group settings and invoking the shared `SolarPrayerCalculator` to display next prayer, countdown (`Text(date, style: .timer)`), city, and all five daily prayers.

---

## 2. Honest iOS Background Audio & Notification Limitations

Unlike Android's `AlarmManager` + Foreground Media Service, Apple's iOS enforces strict OS-level restrictions that must be communicated transparently to users:

1. **30-Second Custom Notification Sound Cap**:
   - `UNUserNotificationCenter` silently truncates or falls back to the default system chime if a notification sound file exceeds **30 seconds**. Therefore, locked-screen background alerts play a <= 28s authentic human-recorded Adhan excerpt, while tapping the notification or keeping the app active triggers `AVAudioPlayer` for the complete 2.5–3.5 minute recording.
2. **Silent / Ring Switch & Focus / Do Not Disturb Modes**:
   - Standard local notifications **will NOT play audio** when the iPhone hardware Ring/Silent switch is set to Silent, or when Do Not Disturb / Focus Mode silences the app (unless the user explicitly adds Noor Prayer to Focus Allowed Apps, and even then Silent mode mutes notification sounds).
   - Apple reserves `Critical Alerts` strictly for medical, public safety, and home-security apps; Islamic prayer apps are generally not granted Critical Alert entitlements by App Review.
3. **Background Audio Wakeup Restriction**:
   - An app cannot wake itself from a terminated or backgrounded state to start `AVAudioPlayer` automatically at a scheduled clock time without user interaction (tapping the notification) or an active media session.
4. **64-Notification Rolling Queue**:
   - iOS caps pending local notifications at **64** per app. Whenever the user opens the app, or via `BGAppRefreshTask`, Noor Prayer must refresh the rolling 5-day queue.
