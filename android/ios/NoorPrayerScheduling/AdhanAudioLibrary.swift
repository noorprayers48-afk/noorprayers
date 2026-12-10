import AVFoundation
import Foundation

enum AdhanVoiceVerificationStatus: String {
    case bundledVerified
    case notDownloaded
    case downloading
    case verifying
    case downloadedVerified
    case verificationFailed
}

struct IOSAdhanVoiceMeta: Identifiable {
    let id: String
    let muadhdhinName: String
    let localFileName: String
    let bundledBaseName: String?
    let notificationExcerptCafName: String // <= 29s excerpt in Bundle / Library/Sounds for UNNotificationSound
    let remoteURL: URL
    let expectedBytes: Int64
    let isFajrSpecific: Bool
}

/// Manages offline storage, verification, and full-length playback of authentic human-recorded
/// Public Domain Arabic Adhan MP3s on iOS using FileManager + AVURLAsset + AVAudioPlayer.
@MainActor
final class AdhanAudioLibrary: NSObject, ObservableObject {

    static let shared = AdhanAudioLibrary()

    @Published private(set) var statuses: [String: AdhanVoiceVerificationStatus] = [:]
    @Published private(set) var isPlayingFullAdhan: Bool = false

    private var player: AVAudioPlayer?
    private let fileManager = FileManager.default

    private var audioDirectory: URL {
        let docs = fileManager.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let dir = docs.appendingPathComponent("AdhanAudio", isDirectory: true)
        if !fileManager.fileExists(atPath: dir.path) {
            try? fileManager.createDirectory(at: dir, withIntermediateDirectories: true)
        }
        return dir
    }

    let catalog: [IOSAdhanVoiceMeta] = [
        IOSAdhanVoiceMeta(
            id: "nasser_al_qatami",
            muadhdhinName: "Sheikh Nasser Al-Qatami",
            localFileName: "nasser_al_qatami_adhan.mp3",
            bundledBaseName: "nasser_al_qatami_adhan",
            notificationExcerptCafName: "nasser_al_qatami_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Nasser_al_Qatami_Adhan.mp3")!,
            expectedBytes: 1_158_044,
            isFajrSpecific: false
        ),
        IOSAdhanVoiceMeta(
            id: "majed_al_hamathani",
            muadhdhinName: "Sheikh Majed Al-Hamathani",
            localFileName: "majed_al_hamathani_adhan.mp3",
            bundledBaseName: nil,
            notificationExcerptCafName: "nasser_al_qatami_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3")!,
            expectedBytes: 1_851_436,
            isFajrSpecific: false
        ),
        IOSAdhanVoiceMeta(
            id: "ahmed_al_imadi",
            muadhdhinName: "Sheikh Ahmed Al-Imadi",
            localFileName: "ahmed_al_imadi_adhan.mp3",
            bundledBaseName: nil,
            notificationExcerptCafName: "nasser_al_qatami_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Ahmed_al_Imadi_Adhan.mp3")!,
            expectedBytes: 2_969_750,
            isFajrSpecific: false
        ),
        IOSAdhanVoiceMeta(
            id: "mokhtar_hadj_slimane",
            muadhdhinName: "Mokhtar Hadj Slimane",
            localFileName: "mokhtar_hadj_slimane_adhan.mp3",
            bundledBaseName: nil,
            notificationExcerptCafName: "nasser_al_qatami_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Mokhtar_Hadj_Slimane_Adhan.mp3")!,
            expectedBytes: 3_218_790,
            isFajrSpecific: false
        ),
        IOSAdhanVoiceMeta(
            id: "mishary_al_afasy_fajr",
            muadhdhinName: "Sheikh Mishary Rashid Al-Afasy (Fajr)",
            localFileName: "mishary_al_afasy_fajr_adhan.mp3",
            bundledBaseName: "mishary_al_afasy_fajr_adhan",
            notificationExcerptCafName: "mishary_fajr_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan.mp3")!,
            expectedBytes: 3_106_934,
            isFajrSpecific: true
        ),
        IOSAdhanVoiceMeta(
            id: "mishary_al_afasy_fajr_dua",
            muadhdhinName: "Sheikh Mishary Rashid Al-Afasy (Fajr + Dua)",
            localFileName: "mishary_al_afasy_fajr_dua_adhan.mp3",
            bundledBaseName: nil,
            notificationExcerptCafName: "mishary_fajr_excerpt_28s.caf",
            remoteURL: URL(string: "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan_with_Dua.mp3")!,
            expectedBytes: 3_495_897,
            isFajrSpecific: true
        )
    ]

    func meta(for voiceId: String) -> IOSAdhanVoiceMeta {
        catalog.first(where: { $0.id == voiceId }) ?? catalog[0]
    }

    func refreshStatuses() async {
        for item in catalog {
            let local = audioDirectory.appendingPathComponent(item.localFileName)
            if fileManager.fileExists(atPath: local.path) {
                let ok = await verifyAudioFile(url: local, minExpectedBytes: Int64(Double(item.expectedBytes) * 0.95))
                if ok {
                    statuses[item.id] = .downloadedVerified
                } else {
                    try? fileManager.removeItem(at: local)
                    statuses[item.id] = .verificationFailed
                }
            } else if let bundled = item.bundledBaseName,
                      let bundledUrl = Bundle.main.url(forResource: bundled, withExtension: "mp3"),
                      await verifyAudioFile(url: bundledUrl, minExpectedBytes: Int64(Double(item.expectedBytes) * 0.90)) {
                statuses[item.id] = .bundledVerified
            } else {
                statuses[item.id] = .notDownloaded
            }
        }
    }

    func downloadAndVerify(voiceId: String) async throws {
        let item = meta(for: voiceId)
        statuses[item.id] = .downloading

        let (tempUrl, response) = try await URLSession.shared.download(from: item.remoteURL)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            statuses[item.id] = .verificationFailed
            throw NSError(domain: "NoorPrayerAdhan", code: 1, userInfo: [NSLocalizedDescriptionKey: "Download failed"])
        }

        statuses[item.id] = .verifying
        let dest = audioDirectory.appendingPathComponent(item.localFileName)
        if fileManager.fileExists(atPath: dest.path) {
            try? fileManager.removeItem(at: dest)
        }
        try fileManager.moveItem(at: tempUrl, to: dest)

        let ok = await verifyAudioFile(url: dest, minExpectedBytes: Int64(Double(item.expectedBytes) * 0.95))
        if !ok {
            try? fileManager.removeItem(at: dest)
            statuses[item.id] = .verificationFailed
            throw NSError(domain: "NoorPrayerAdhan", code: 2, userInfo: [NSLocalizedDescriptionKey: "Audio verification failed"])
        }

        statuses[item.id] = .downloadedVerified
    }

    func playableFileURL(for voiceId: String) -> URL? {
        let item = meta(for: voiceId)
        let local = audioDirectory.appendingPathComponent(item.localFileName)
        if fileManager.fileExists(atPath: local.path) {
            return local
        }
        if let bundled = item.bundledBaseName {
            return Bundle.main.url(forResource: bundled, withExtension: "mp3")
        }
        return Bundle.main.url(forResource: "nasser_al_qatami_adhan", withExtension: "mp3")
    }

    func playFullAdhan(voiceId: String, volume: Float = 0.9) {
        stopPlayback()
        guard let url = playableFileURL(for: voiceId) else { return }

        do {
            try AVAudioSession.sharedInstance().setCategory(.playback, mode: .default)
            try AVAudioSession.sharedInstance().setActive(true)
            let audioPlayer = try AVAudioPlayer(contentsOf: url)
            audioPlayer.volume = max(0.1, min(1.0, volume))
            audioPlayer.delegate = self
            audioPlayer.prepareToPlay()
            audioPlayer.play()
            player = audioPlayer
            isPlayingFullAdhan = true
        } catch {
            isPlayingFullAdhan = false
        }
    }

    func stopPlayback() {
        player?.stop()
        player = nil
        isPlayingFullAdhan = false
    }

    private func verifyAudioFile(url: URL, minExpectedBytes: Int64) async -> Bool {
        guard let attrs = try? fileManager.attributesOfItem(atPath: url.path),
              let fileSize = attrs[.size] as? Int64,
              fileSize >= minExpectedBytes else {
            return false
        }

        guard let handle = try? FileHandle(forReadingFrom: url) else { return false }
        let header = handle.readData(ofLength: 4)
        try? handle.close()
        guard header.count >= 3 else { return false }

        let bytes = [UInt8](header)
        let isId3 = bytes[0] == 0x49 && bytes[1] == 0x44 && bytes[2] == 0x33
        let isMpegSync = bytes[0] == 0xFF && (bytes[1] & 0xE0) == 0xE0
        guard isId3 || isMpegSync else { return false }

        let asset = AVURLAsset(url: url)
        do {
            let duration = try await asset.load(.duration)
            let seconds = CMTimeGetSeconds(duration)
            return seconds >= 60.0
        } catch {
            return false
        }
    }
}

extension AdhanAudioLibrary: AVAudioPlayerDelegate {
    nonisolated func audioPlayerDidFinishPlaying(_ player: AVAudioPlayer, successfully flag: Bool) {
        Task { @MainActor in
            self.isPlayingFullAdhan = false
        }
    }
}
