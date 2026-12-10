# Noor Prayer — Native Android (Kotlin + Jetpack Compose)

A complete offline-first Islamic Prayer Times, Automatic Short Adhan, Pre-Prayer Hadith, Qibla Compass, Quran, and Islamic Companion Android application with a pure-Kotlin shared core ready for future iOS (SwiftUI) reuse.

## Project Structure

- `shared/` — Pure Kotlin platform-independent module (`SolarPrayerCalculator`, `HijriCalendar`, `QiblaCalculator`, `IslamicContentRepository`, `AppStrings` EN/BN, domain models, unit tests).
- `app/` — Native Android Jetpack Compose application (`AlarmManager` scheduler, `BroadcastReceiver` for prayer/boot/timezone, `AdhanPlaybackService` foreground `MediaPlayer`, `AdhanLibraryManager` offline downloader/verifier, Jetpack Glance Home Screen Widget, `SensorManager` Qibla Compass, DataStore persistence).
- `app/src/main/res/raw/` — Authentic human-recorded Arabic Adhan MP3 files under **Public Domain Mark 1.0**:
  - `nasser_al_qatami_adhan.mp3` (Sheikh Nasser Al-Qatami, complete standard Adhan)
  - `mishary_al_afasy_fajr_adhan.mp3` (Sheikh Mishary Rashid Al-Afasy, complete Fajr Adhan including *"As-Salatu Khayrun Minan-Nawm"*)
  - Additional licensed Muadhdhin voices can be downloaded offline and verified automatically via Settings.
- `docs/IOS_IMPLEMENTATION_PLAN.md` — SwiftUI, CoreLocation, UNUserNotificationCenter, `AdhanAudioLibrary`, WidgetKit, and iOS limitation blueprint.

---

## How to Open, Build & Install on a Real Android Phone

1. **Open in Android Studio**:
   - Launch **Android Studio Ladybug (2024.2)** or newer with JDK 17.
   - Choose **File → Open** and select the `/android` folder.
   - Allow Gradle Sync to download AndroidX, Compose BOM, Glance, and Play Services Location dependencies.
2. **Run Shared Unit Tests**:
   ```bash
   ./gradlew :shared:test
   ```
3. **Connect Your Android Phone**:
   - Enable **Developer Options** and **USB Debugging** on your Android phone (Android 8.0 / API 26 or newer).
   - Connect via USB and accept the RSA debugging prompt on the phone.
4. **Install & Launch**:
   ```bash
   ./gradlew :app:installDebug
   adb shell am start -n com.noorprayer.android/.MainActivity
   ```
   Or click the green **Run ▶** button in Android Studio.

---

## Device Verification Checklist (12 Scenarios)

1. **All 5 Daily Prayers + Separate Sunrise**: Verify Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha match your city and selected calculation method (e.g., Islamic Foundation Bangladesh + Hanafi Asr for Dhaka).
2. **Exact Alarm Permission (Android 12+)**:
   - Deny `Alarms & Reminders` in System Settings → verify the warning banner appears on Home Dashboard.
   - Tap **Allow Exact Alarms** → grant permission → verify warning clears.
3. **Developer Test Mode (App Closed & Screen Locked)**:
   - Tap **Simulate Prayer & Adhan** on Home Dashboard or Settings, immediately press Home/swipe away the app, and lock the screen.
   - Verify the **Pre-Prayer Hadith** notification arrives at ~2s and the **Short Adhan** plays cleanly through `AdhanPlaybackService` at ~7s with a **Stop Adhan** notification action.
4. **Device Reboot**: Restart the phone; verify `BootCompletedReceiver` reschedules alarms without opening the app.
5. **Timezone & Location Changes**: Switch timezone in Android Settings or select another city; verify prayer times and Home Widget recalculate automatically.
6. **Offline Operation**: Enable Airplane Mode; verify prayer schedules, Ramadan timetable, Quran, Duas, 99 Names, and Tasbeeh work fully offline.
7. **Duplicate Alarm Prevention**: Toggle settings repeatedly and verify via `adb shell dumpsys alarm | grep noorprayer` that each prayer request code appears at most once per day.
8. **Home Screen Widget**: Long-press home screen → Widgets → add **Noor Prayer**; change city/language in app and confirm widget updates immediately.
9. **Bengali & English Switching**: Switch between English and বাংলা in Settings and confirm UI, prayer names, Hadiths, Quran translations, and widget update immediately.
