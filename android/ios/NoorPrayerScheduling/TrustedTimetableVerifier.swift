import Foundation
import UserNotifications

/// Compares locally calculated prayer times from the shared KMP SolarPrayerCalculator
/// against the AlAdhan timetable API on iOS and alerts the user if sources disagree.
final class TrustedTimetableVerifier {

    struct DiscrepancyItem {
        let prayerId: String
        let localTime: String
        let apiTime: String
        let deltaMinutes: Int
    }

    func verify(
        latitude: Double,
        longitude: Double,
        methodId: Int,
        hanafiAsr: Bool,
        dateStringDDMMYYYY: String,
        localTimesHHmm: [String: String]
    ) async -> [DiscrepancyItem] {
        let school = hanafiAsr ? 1 : 0
        guard let url = URL(
            string: "https://api.aladhan.com/v1/timings/\(dateStringDDMMYYYY)?latitude=\(latitude)&longitude=\(longitude)&method=\(methodId)&school=\(school)"
        ) else {
            return []
        }

        do {
            let (data, response) = try await URLSession.shared.data(from: url)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
                return []
            }
            guard
                let json = try JSONSerialization.jsonObject(with: data) as? [String: Any],
                let dataDict = json["data"] as? [String: Any],
                let timings = dataDict["timings"] as? [String: String]
            else {
                return []
            }

            let mappings: [(String, String)] = [
                ("FAJR", "Fajr"),
                ("DHUHR", "Dhuhr"),
                ("ASR", "Asr"),
                ("MAGHRIB", "Maghrib"),
                ("ISHA", "Isha")
            ]

            var diffs: [DiscrepancyItem] = []
            for (key, apiKey) in mappings {
                guard let localStr = localTimesHHmm[key],
                      let apiRaw = timings[apiKey],
                      let localMin = parseMinutes(localStr),
                      let apiMin = parseMinutes(apiRaw) else { continue }
                let delta = apiMin - localMin
                if abs(delta) > 3 {
                    diffs.append(
                        DiscrepancyItem(
                            prayerId: key,
                            localTime: localStr,
                            apiTime: String(apiRaw.prefix(5)),
                            deltaMinutes: delta
                        )
                    )
                }
            }

            if !diffs.isEmpty {
                await postDiscrepancyAlert(diffs: diffs)
            }
            return diffs
        } catch {
            return []
        }
    }

    private func postDiscrepancyAlert(diffs: [DiscrepancyItem]) async {
        let content = UNMutableNotificationContent()
        content.title = "Prayer Timetable Discrepancy Detected"
        let summary = diffs.map { "\($0.prayerId): \($0.localTime) vs \($0.apiTime)" }.joined(separator: ", ")
        content.body = "Local times were preserved. Differences found: \(summary)"
        content.sound = .default
        let req = UNNotificationRequest(
            identifier: "noor.verification.discrepancy",
            content: content,
            trigger: nil
        )
        try? await UNUserNotificationCenter.current().add(req)
    }

    private func parseMinutes(_ raw: String) -> Int? {
        let clean = raw.split(separator: " ").first.map(String.init) ?? raw
        let parts = clean.split(separator: ":")
        guard parts.count >= 2, let h = Int(parts[0]), let m = Int(parts[1]) else { return nil }
        return h * 60 + m
    }
}
