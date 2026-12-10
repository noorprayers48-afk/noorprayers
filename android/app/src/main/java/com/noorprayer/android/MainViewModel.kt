package com.noorprayer.android

import android.app.Application
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noorprayer.android.alarm.PrayerAlarmScheduler
import com.noorprayer.android.audio.AdhanLibraryManager
import com.noorprayer.android.audio.AdhanPlaybackService
import com.noorprayer.android.audio.ResolvedAdhanSource
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.android.location.LocationHelper
import com.noorprayer.android.notifications.NotificationHelper
import com.noorprayer.android.verification.TrustedTimetableVerifier
import com.noorprayer.android.widget.NoorPrayerWidget
import com.noorprayer.android.worker.DailyPrayerRefreshWorker
import com.noorprayer.shared.data.AdhanCatalog
import com.noorprayer.shared.data.IslamicContentRepository
import com.noorprayer.shared.engine.HijriCalendar
import com.noorprayer.shared.engine.SolarPrayerCalculator
import com.noorprayer.shared.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class MainUiState(
    val settings: UserSettings = UserSettings(),
    val todaySchedule: DailyPrayerSchedule? = null,
    val tomorrowSchedule: DailyPrayerSchedule? = null,
    val rollingBundle: RollingScheduleBundle? = null,
    val status: PrayerStatusSnapshot? = null,
    val hijriDate: HijriDate? = null,
    val prePrayerHadith: HadithReminder? = null,
    val verificationReport: TimetableVerificationReport = TimetableVerificationReport(),
    val alarmAudit: AlarmScheduleAudit = AlarmScheduleAudit(),
    val isVerifying: Boolean = false,
    val canScheduleExactAlarms: Boolean = true,
    val isPreviewPlaying: Boolean = false,
    val previewVoiceId: String? = null,
    val adhanStatuses: Map<String, AdhanDownloadStatus> = emptyMap(),
    val adhanDownloadProgress: Map<String, Int> = emptyMap(),
    val adhanFeedbackMessage: String? = null,
    val testSimulationMessage: String? = null,
    val locationMessage: String? = null,
    val tasbeehCount: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SettingsDataStore(application)
    private val locationHelper = LocationHelper(application)
    private val adhanLibrary = AdhanLibraryManager(application)
    private var previewPlayer: MediaPlayer? = null

    private val _uiState = MutableStateFlow(
        MainUiState(adhanStatuses = adhanLibrary.statuses.value)
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        NotificationHelper.createChannels(application)
        DailyPrayerRefreshWorker.schedulePeriodicDailyRefresh(application)

        viewModelScope.launch {
            store.settingsFlow.collect { settings ->
                recomputeAndEmit(settings, rescheduleAlarms = true)
                NoorPrayerWidget.updateWidgets(getApplication())
            }
        }

        viewModelScope.launch {
            adhanLibrary.statuses.collect { statuses ->
                _uiState.update { it.copy(adhanStatuses = statuses) }
            }
        }

        viewModelScope.launch {
            adhanLibrary.downloadProgress.collect { progress ->
                _uiState.update { it.copy(adhanDownloadProgress = progress) }
            }
        }

        viewModelScope.launch {
            store.verificationReportFlow.collect { report ->
                _uiState.update { it.copy(verificationReport = report) }
            }
        }

        viewModelScope.launch {
            store.tasbeehCountFlow.collect { count ->
                _uiState.update { it.copy(tasbeehCount = count) }
            }
        }

        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val settings = _uiState.value.settings
                recomputeAndEmit(settings, rescheduleAlarms = false)
            }
        }
    }

    fun refreshPermissionsState() {
        val audit = PrayerAlarmScheduler.auditScheduledAlarms(getApplication(), _uiState.value.settings)
        _uiState.update {
            it.copy(
                canScheduleExactAlarms = PrayerAlarmScheduler.canScheduleExact(getApplication()),
                alarmAudit = audit
            )
        }
    }

    fun verifyTimetableNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true) }
            val settings = _uiState.value.settings
            val today = SettingsDataStore.computeScheduleForDay(settings, 0)
            val report = TrustedTimetableVerifier.verifyTodaySchedule(getApplication(), settings, today)
            store.saveVerificationReport(report)
            _uiState.update { it.copy(verificationReport = report, isVerifying = false) }
        }
    }

    fun forceRecalculateAndReschedule() {
        viewModelScope.launch {
            val settings = _uiState.value.settings
            recomputeAndEmit(settings, rescheduleAlarms = true)
            store.markOfflineScheduleUpdated()
            NoorPrayerWidget.updateWidgets(getApplication())
        }
    }

    private fun recomputeAndEmit(settings: UserSettings, rescheduleAlarms: Boolean) {
        val now = System.currentTimeMillis()
        val bundle = SettingsDataStore.computeRolling30Days(settings)
        val today = bundle.today ?: SettingsDataStore.computeScheduleForDay(settings, 0)
        val tomorrow = bundle.tomorrow ?: SettingsDataStore.computeScheduleForDay(settings, 1)
        val status = SolarPrayerCalculator.resolveStatus(now, today, tomorrow)

        val tz = TimeZone.getTimeZone(settings.location.timezoneId)
        val cal = Calendar.getInstance(tz)
        val hijri = HijriCalendar.fromGregorian(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val hadith = IslamicContentRepository.hadithForPrayer(status.nextPrayer, dayOfYear)

        val audit = if (rescheduleAlarms) {
            PrayerAlarmScheduler.rescheduleAll(getApplication(), settings)
        } else {
            _uiState.value.alarmAudit
        }

        _uiState.update {
            it.copy(
                settings = settings,
                todaySchedule = today,
                tomorrowSchedule = tomorrow,
                rollingBundle = bundle,
                status = status,
                hijriDate = hijri,
                prePrayerHadith = hadith,
                alarmAudit = audit,
                canScheduleExactAlarms = PrayerAlarmScheduler.canScheduleExact(getApplication())
            )
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            store.updateSettings(transform)
        }
    }

    fun togglePrayerAdhan(prayer: PrayerName) {
        updateSettings { current ->
            val map = current.notifications.adhanEnabled.toMutableMap()
            map[prayer] = !(map[prayer] ?: true)
            current.copy(notifications = current.notifications.copy(adhanEnabled = map))
        }
    }

    fun downloadAdhanVoice(voiceId: String) {
        viewModelScope.launch {
            val voice = AdhanCatalog.findById(voiceId)
            val result = adhanLibrary.downloadAndVerify(voice)
            result.onSuccess {
                _uiState.update {
                    it.copy(adhanFeedbackMessage = "Verified offline: ${voice.muadhdhinNameEn}")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(adhanFeedbackMessage = err.message ?: "Download verification failed.")
                }
            }
        }
    }

    fun deleteDownloadedAdhan(voiceId: String) {
        val voice = AdhanCatalog.findById(voiceId)
        adhanLibrary.deleteDownloadedVoice(voice)
        updateSettings { current ->
            val nextStd = if (current.notifications.selectedAdhanVoiceId == voiceId && voice.bundledRawName == null) {
                "nasser_al_qatami"
            } else {
                current.notifications.selectedAdhanVoiceId
            }
            val nextFajr = if (current.notifications.selectedFajrVoiceId == voiceId && voice.bundledRawName == null) {
                "mishary_al_afasy_fajr"
            } else {
                current.notifications.selectedFajrVoiceId
            }
            current.copy(
                notifications = current.notifications.copy(
                    selectedAdhanVoiceId = nextStd,
                    selectedFajrVoiceId = nextFajr
                )
            )
        }
    }

    fun selectStandardAdhanVoice(voiceId: String) {
        if (!adhanLibrary.isVoiceReadyForSelection(voiceId)) {
            _uiState.update {
                it.copy(adhanFeedbackMessage = "Download and verify this Adhan recording before selecting it.")
            }
            return
        }
        updateSettings { current ->
            current.copy(notifications = current.notifications.copy(selectedAdhanVoiceId = voiceId))
        }
    }

    fun selectFajrAdhanVoice(voiceId: String) {
        if (!adhanLibrary.isVoiceReadyForSelection(voiceId)) {
            _uiState.update {
                it.copy(adhanFeedbackMessage = "Download and verify this Fajr Adhan recording before selecting it.")
            }
            return
        }
        updateSettings { current ->
            current.copy(notifications = current.notifications.copy(selectedFajrVoiceId = voiceId))
        }
    }

    fun verifyAndSelectCustomAudio(uri: Uri) {
        val durationMs = adhanLibrary.verifyCustomAudioUri(uri)
        if (durationMs == null) {
            _uiState.update {
                it.copy(
                    adhanFeedbackMessage = "Selected file failed verification (must be a complete audio recording at least 60s long)."
                )
            }
            return
        }
        updateSettings { current ->
            current.copy(
                notifications = current.notifications.copy(
                    selectedAdhanVoiceId = AdhanLibraryManager.CUSTOM_VOICE_ID,
                    customAudioUri = uri.toString()
                )
            )
        }
        _uiState.update {
            it.copy(adhanFeedbackMessage = "Verified custom Adhan (${durationMs / 1000L}s) saved permanently.")
        }
    }

    fun previewFullAdhan(voiceId: String) {
        if (!adhanLibrary.isVoiceReadyForSelection(voiceId)) {
            _uiState.update {
                it.copy(adhanFeedbackMessage = "Please download & verify this recording first.")
            }
            return
        }

        stopPreviewSound()
        val ctx = getApplication<Application>()
        val customUri = _uiState.value.settings.notifications.customAudioUri
        val resolved = adhanLibrary.resolvePlayableSource(voiceId, customUri) ?: return
        val volume = (_uiState.value.settings.notifications.volumePercent.coerceIn(0, 100) / 100f)

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setVolume(volume, volume)
            setOnCompletionListener { stopPreviewSound() }
            setOnErrorListener { _, _, _ ->
                stopPreviewSound()
                true
            }
        }

        try {
            when (resolved) {
                is ResolvedAdhanSource.VerifiedCustomUri -> {
                    player.setDataSource(ctx, resolved.uri)
                }
                is ResolvedAdhanSource.VerifiedLocalFile -> {
                    player.setDataSource(resolved.file.absolutePath)
                }
                is ResolvedAdhanSource.RawResource -> {
                    val afd = ctx.resources.openRawResourceFd(resolved.resId)
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
            }
            player.prepare()
            player.start()
            previewPlayer = player
            _uiState.update { it.copy(isPreviewPlaying = true, previewVoiceId = voiceId) }
        } catch (_: Exception) {
            player.release()
            _uiState.update { it.copy(isPreviewPlaying = false, previewVoiceId = null) }
        }
    }

    fun stopPreviewSound() {
        previewPlayer?.let {
            runCatching { if (it.isPlaying) it.stop() }
            runCatching { it.release() }
        }
        previewPlayer = null
        _uiState.update { it.copy(isPreviewPlaying = false, previewVoiceId = null) }
    }

    fun stopActiveAdhanService() {
        AdhanPlaybackService.stopAdhan(getApplication())
    }

    fun selectCityPreset(preset: CityPreset) {
        updateSettings { current ->
            current.copy(
                location = LocationCoordinate(
                    latitude = preset.latitude,
                    longitude = preset.longitude,
                    cityName = if (current.language == AppLanguage.BENGALI) preset.nameBn else preset.nameEn,
                    countryName = if (current.language == AppLanguage.BENGALI) preset.countryBn else preset.countryEn,
                    timezoneId = preset.timezoneId,
                    isGps = false
                ),
                calculationMethod = preset.recommendedMethod,
                asrMethod = preset.recommendedAsr
            )
        }
    }

    fun fetchGpsLocation() {
        viewModelScope.launch {
            val result = locationHelper.fetchCurrentLocation()
            result.onSuccess { coord ->
                updateSettings { it.copy(location = coord) }
                _uiState.update { it.copy(locationMessage = "GPS updated: ${coord.cityName}") }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(locationMessage = err.message ?: "Unable to read GPS; use manual city selection.")
                }
            }
        }
    }

    fun triggerTestModeSimulation() {
        val next = _uiState.value.status?.nextPrayer ?: PrayerName.DHUHR
        PrayerAlarmScheduler.triggerTestSimulation(getApplication(), next)
        _uiState.update {
            it.copy(
                testSimulationMessage = "Simulated Hadith in 2s and Authentic Adhan in 7s. Works even with screen locked."
            )
        }
    }

    fun incrementTasbeeh() {
        viewModelScope.launch {
            store.saveTasbeehCount(_uiState.value.tasbeehCount + 1)
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch {
            store.saveTasbeehCount(0)
        }
    }

    override fun onCleared() {
        stopPreviewSound()
        super.onCleared()
    }
}
