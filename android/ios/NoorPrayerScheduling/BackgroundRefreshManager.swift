import BackgroundTasks
import Foundation
import UIKit

/// Handles iOS background daily schedule refresh and automatic recalculation on timezone/day changes.
final class BackgroundRefreshManager {

    static let shared = BackgroundRefreshManager()
    static let refreshTaskIdentifier = "com.noorprayer.ios.dailyRefresh"

    func registerBackgroundTask(onRefresh: @escaping () async -> Void) {
        BGTaskScheduler.shared.register(forTaskWithIdentifier: Self.refreshTaskIdentifier, using: nil) { task in
            guard let refreshTask = task as? BGAppRefreshTask else {
                task.setTaskCompleted(success: false)
                return
            }
            self.scheduleNextDailyRefresh()

            let work = Task {
                await onRefresh()
                refreshTask.setTaskCompleted(success: true)
            }
            refreshTask.expirationHandler = {
                work.cancel()
                refreshTask.setTaskCompleted(success: false)
            }
        }

        NotificationCenter.default.addObserver(
            forName: UIApplication.significantTimeChangeNotification,
            object: nil,
            queue: .main
        ) { _ in
            Task { await onRefresh() }
        }
    }

    func scheduleNextDailyRefresh() {
        let request = BGAppRefreshTaskRequest(identifier: Self.refreshTaskIdentifier)
        request.earliestBeginDate = Calendar.current.date(byAdding: .hour, value: 12, to: Date())
        try? BGTaskScheduler.shared.submit(request)
    }
}
