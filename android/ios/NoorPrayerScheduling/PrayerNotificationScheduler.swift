import Foundation
import UserNotifications

/// iOS-specific prayer scheduler respecting Apple's strict OS limits:
/// - Maximum 64 pending local notifications per app.
/// - Background/locked UNNotificationSound is strictly capped at 30 seconds by iOS
///   (uses an authentic <=28s Arabic Adhan excerpt .caf; full 2.5–3.5m Adhan MP3
///   plays automatically via AVAudioPlayer when opened or tapped).
/// - Silent switch and Focus/DND modes mute notification audio on iOS.
final class PrayerNotificationScheduler {

    static let shared = PrayerNotificationScheduler()
    private let center = UNUserNotificationCenter.current()
    private let maxPendingLimit = 64

    struct ScheduleAuditResult {
        let scheduledCount: Int
        let todayFivePrayersScheduled: Bool
        let authorizationStatus: UNAuthorizationStatus
    }

    func requestPermissionIfNeeded() async -> Bool {
        do {
            return try await center.requestAuthorization(options: [.alert, .sound, .badge])
        } catch {
            return false
        }
    }

    /// Cancels outdated Noor Prayer requests and schedules a rolling window
    /// up to 64 notifications (6 days * [5 prayers + 5 pre-prayer Hadith] = 60 items).
    @MainActor
    func rescheduleRollingQueue(
        schedules: [DailyPrayerSnapshot],
        adhanEnabled: [String: Bool],
        prePrayerHadithEnabled: Bool,
        selectedStandardVoiceId: String,
        selectedFajrVoiceId: String
    ) async -> ScheduleAuditResult {
        center.removeAllPendingNotificationRequests()

        let now = Date()
        var count = 0

        for day in schedules {
            for prayer in day.obligatoryPrayers {
                if count >= maxPendingLimit - 2 { break }

                if prePrayerHadithEnabled,
                   let hadithDate = Calendar.current.date(byAdding: .minute, value: -5, to: prayer.date),
                   hadithDate > now {
                    let hadithReq = buildHadithRequest(prayer: prayer, fireDate: hadithDate, dayKey: day.dateKey)
                    try? await center.add(hadithReq)
                    count += 1
                }

                if prayer.date > now, count < maxPendingLimit {
                    let voiceId = (prayer.id == "FAJR") ? selectedFajrVoiceId : selectedStandardVoiceId
                    let soundExcerpt = AdhanAudioLibrary.shared.meta(for: voiceId).notificationExcerptCafName
                    let playAdhan = adhanEnabled[prayer.id] ?? true
                    let prayerReq = buildPrayerRequest(
                        prayer: prayer,
                        dayKey: day.dateKey,
                        playCustomSound: playAdhan,
                        soundFileName: soundExcerpt
                    )
                    try? await center.add(prayerReq)
                    count += 1
                }
            }
        }

        return await auditScheduledQueue(todayKey: schedules.first?.dateKey ?? "")
    }

    func auditScheduledQueue(todayKey: String) async -> ScheduleAuditResult {
        let settings = await center.notificationSettings()
        let pending = await center.pendingNotificationRequests()
        let ids = Set(pending.map(\.identifier))
        let required = ["FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"]
        let allFive = required.allSatisfy { id in
            ids.contains { $0.hasPrefix("noor.prayer.\(todayKey).\(id)") } ||
            ids.contains { $0.contains(".\(id)") }
        }
        return ScheduleAuditResult(
            scheduledCount: pending.count,
            todayFivePrayersScheduled: allFive,
            authorizationStatus: settings.authorizationStatus
        )
    }

    private func buildPrayerRequest(
        prayer: ScheduledPrayerItem,
        dayKey: String,
        playCustomSound: Bool,
        soundFileName: String
    ) -> UNNotificationRequest {
        let content = UNMutableNotificationContent()
        content.title = prayer.displayTitle
        content.body = prayer.cityName
        if playCustomSound {
            // Audio file must reside in main bundle and be under 30 seconds
            content.sound = UNNotificationSound(named: UNNotificationSoundName(rawValue: soundFileName))
        } else {
            content.sound = nil
        }

        let comps = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: prayer.date)
        let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
        return UNNotificationRequest(
            identifier: "noor.prayer.\(dayKey).\(prayer.id)",
            content: content,
            trigger: trigger
        )
    }

    private func buildHadithRequest(
        prayer: ScheduledPrayerItem,
        fireDate: Date,
        dayKey: String
    ) -> UNNotificationRequest {
        let content = UNMutableNotificationContent()
        content.title = "\(prayer.displayTitle) (5m) — Hadith Reminder"
        content.body = prayer.prePrayerHadithText
        content.sound = .default

        let comps = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: fireDate)
        let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
        return UNNotificationRequest(
            identifier: "noor.hadith.\(dayKey).\(prayer.id)",
            content: content,
            trigger: trigger
        )
    }
}

struct ScheduledPrayerItem {
    let id: String
    let displayTitle: String
    let cityName: String
    let date: Date
    let prePrayerHadithText: String
}

struct DailyPrayerSnapshot {
    let dateKey: String
    let obligatoryPrayers: [ScheduledPrayerItem]
}
