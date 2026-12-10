package com.noorprayer.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorprayer.android.MainUiState
import com.noorprayer.android.audio.AdhanLibraryManager
import com.noorprayer.shared.data.AdhanCatalog
import com.noorprayer.shared.data.IslamicContentRepository
import com.noorprayer.shared.i18n.AppStrings
import com.noorprayer.shared.model.*
import java.util.Locale

@Composable
fun SettingsScreen(
    state: MainUiState,
    strings: AppStrings,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onSelectCityPreset: (CityPreset) -> Unit,
    onRequestGps: () -> Unit,
    onDownloadAdhanVoice: (String) -> Unit,
    onDeleteDownloadedVoice: (String) -> Unit,
    onSelectStandardVoice: (String) -> Unit,
    onSelectFajrVoice: (String) -> Unit,
    onPreviewFullAdhan: (String) -> Unit,
    onStopPreview: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onTriggerTestSimulation: () -> Unit
) {
    val s = state.settings
    val isBn = s.language == AppLanguage.BENGALI
    var showCityDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showWording by remember { mutableStateOf(false) }

    val activeStandard = AdhanCatalog.findById(s.notifications.selectedAdhanVoiceId)
    val activeFajr = AdhanCatalog.findById(s.notifications.selectedFajrVoiceId)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language & Theme
        item {
            SettingsCard(title = if (isBn) "ভাষা ও থিম" else "Language & Appearance") {
                Text(if (isBn) "ভাষা নির্বাচন করুন" else "Language", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = s.language == AppLanguage.ENGLISH,
                        onClick = { onUpdateSettings { it.copy(language = AppLanguage.ENGLISH) } },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = s.language == AppLanguage.BENGALI,
                        onClick = { onUpdateSettings { it.copy(language = AppLanguage.BENGALI) } },
                        label = { Text("বাংলা (Bengali)") }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(if (isBn) "থিম" else "Theme", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = s.themeMode == mode,
                            onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
        }

        // Authentic Adhan Audio System & Voice Library
        item {
            SettingsCard(
                title = if (isBn) "খাঁটি আরবি আযান অডিও ও মুয়াজ্জিন নির্বাচন"
                else "Authentic Islamic Adhan Audio System"
            ) {
                Text(
                    text = if (isBn)
                        "কোনো কৃত্রিম সুর বা অ্যালার্ম ধ্বনি নয়—শুধুমাত্র যাচাইকৃত পাবলিক ডোমেইন মানব-কণ্ঠের পূর্ণাঙ্গ আরবি আযান।"
                    else "Verified full-length human-recorded Arabic Adhan MP3s (Public Domain Mark 1.0). Every file is integrity-verified before selection.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Active selections summary
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isBn)
                                "যোহর/আসর/মাগরিব/এশা: ${activeStandard.muadhdhinNameBn}"
                            else "Standard Prayers Voice: ${activeStandard.muadhdhinNameEn}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isBn)
                                "ফজর (আস-সালাতু খাইরুম মিনান নাওম): ${activeFajr.muadhdhinNameBn}"
                            else "Fajr Adhan Voice: ${activeFajr.muadhdhinNameEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (state.isPreviewPlaying && state.previewVoiceId == s.notifications.selectedAdhanVoiceId) {
                                        onStopPreview()
                                    } else {
                                        onPreviewFullAdhan(s.notifications.selectedAdhanVoiceId)
                                    }
                                }
                            ) {
                                Text(
                                    if (state.isPreviewPlaying && state.previewVoiceId == s.notifications.selectedAdhanVoiceId)
                                        (if (isBn) "থামান" else "Stop Preview")
                                    else (if (isBn) "পূর্ণাঙ্গ আযান শুনুন" else "Preview Full Adhan")
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (state.isPreviewPlaying && state.previewVoiceId == s.notifications.selectedFajrVoiceId) {
                                        onStopPreview()
                                    } else {
                                        onPreviewFullAdhan(s.notifications.selectedFajrVoiceId)
                                    }
                                }
                            ) {
                                Text(
                                    if (state.isPreviewPlaying && state.previewVoiceId == s.notifications.selectedFajrVoiceId)
                                        (if (isBn) "ফজর থামান" else "Stop Fajr")
                                    else (if (isBn) "ফজর আযান শুনুন" else "Preview Fajr Adhan")
                                )
                            }
                        }
                    }
                }

                state.adhanFeedbackMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }

                HorizontalDivider()

                // Muadhdhin Voice Library Cards
                AdhanCatalog.voices.forEach { voice ->
                    val status = state.adhanStatuses[voice.id] ?: AdhanDownloadStatus.NOT_DOWNLOADED
                    val progress = state.adhanDownloadProgress[voice.id] ?: 0
                    val isVerifiedReady = status == AdhanDownloadStatus.BUNDLED_VERIFIED ||
                        status == AdhanDownloadStatus.DOWNLOADED_VERIFIED
                    val isSelectedStd = s.notifications.selectedAdhanVoiceId == voice.id
                    val isSelectedFajr = s.notifications.selectedFajrVoiceId == voice.id
                    val isPlayingThis = state.isPreviewPlaying && state.previewVoiceId == voice.id
                    val mins = voice.durationSeconds / 60
                    val secs = voice.durationSeconds % 60
                    val mbStr = String.format(Locale.US, "%.1f MB", voice.expectedBytes / (1024.0 * 1024.0))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelectedStd || isSelectedFajr)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBn) voice.muadhdhinNameBn else voice.muadhdhinNameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isBn) voice.titleBn else voice.titleEn,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "${mins}m ${secs}s · $mbStr · ${voice.licenseName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = when (status) {
                                        AdhanDownloadStatus.BUNDLED_VERIFIED -> if (isBn) "অন্তর্ভুক্ত ও যাচাইকৃত" else "Bundled & Verified"
                                        AdhanDownloadStatus.DOWNLOADED_VERIFIED -> if (isBn) "অফলাইন যাচাইকৃত" else "Verified Offline"
                                        AdhanDownloadStatus.DOWNLOADING -> "$progress%"
                                        AdhanDownloadStatus.VERIFYING -> if (isBn) "যাচাই হচ্ছে..." else "Verifying..."
                                        AdhanDownloadStatus.VERIFICATION_FAILED -> if (isBn) "ব্যর্থ" else "Failed"
                                        AdhanDownloadStatus.NOT_DOWNLOADED -> if (isBn) "অনলাইন" else "Not Downloaded"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isVerifiedReady) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!isVerifiedReady) {
                                    Button(
                                        enabled = status != AdhanDownloadStatus.DOWNLOADING &&
                                            status != AdhanDownloadStatus.VERIFYING,
                                        onClick = { onDownloadAdhanVoice(voice.id) }
                                    ) {
                                        Text(
                                            if (status == AdhanDownloadStatus.DOWNLOADING)
                                                (if (isBn) "ডাউনলোড $progress%" else "Downloading $progress%")
                                            else (if (isBn) "অফলাইনের জন্য ডাউনলোড" else "Download Offline")
                                        )
                                    }
                                } else {
                                    TextButton(onClick = {
                                        if (isPlayingThis) onStopPreview() else onPreviewFullAdhan(voice.id)
                                    }) {
                                        Text(if (isPlayingThis) (if (isBn) "থামান" else "Stop") else (if (isBn) "পূর্ণ শুনুন" else "Preview"))
                                    }
                                    if (!voice.isFajrSpecific) {
                                        FilterChip(
                                            selected = isSelectedStd,
                                            onClick = { onSelectStandardVoice(voice.id) },
                                            label = { Text(if (isBn) "সাধারণ" else "Standard") }
                                        )
                                    }
                                    FilterChip(
                                        selected = isSelectedFajr,
                                        enabled = voice.includesAsSalatuKhayrunMinanNawm,
                                        onClick = { onSelectFajrVoice(voice.id) },
                                        label = { Text(if (isBn) "ফজর" else "Fajr") }
                                    )
                                    if (status == AdhanDownloadStatus.DOWNLOADED_VERIFIED) {
                                        TextButton(onClick = { onDeleteDownloadedVoice(voice.id) }) {
                                            Text(if (isBn) "মুছুন" else "Remove")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Custom User Verified Recording Option
                OutlinedButton(
                    onClick = onPickCustomAudio,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val hasCustom = s.notifications.selectedAdhanVoiceId == AdhanLibraryManager.CUSTOM_VOICE_ID &&
                        !s.notifications.customAudioUri.isNullOrBlank()
                    Text(
                        if (hasCustom) (if (isBn) "কাস্টম যাচাইকৃত আযান নির্বাচিত" else "Custom Verified Adhan Active (Change)")
                        else (if (isBn) "ডিভাইস থেকে পূর্ণাঙ্গ আযান ফাইল যোগ করুন" else "Choose Verified Local Adhan File")
                    )
                }

                // Expandable Authentic Islamic Adhan Wording & Sunnah Repetitions
                TextButton(onClick = { showWording = !showWording }) {
                    Text(
                        if (showWording)
                            (if (isBn) "আযানের আরবি পাঠ লুকান" else "Hide Authentic Adhan Text")
                        else (if (isBn) "আযানের পূর্ণাঙ্গ আরবি পাঠ ও ফজরের বাক্য দেখুন" else "View Authentic Arabic Adhan Text & Fajr Phrase")
                    )
                }
                if (showWording) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdhanCatalog.authenticAdhanSequence.forEach { line ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (line.fajrOnly) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = line.arabic,
                                        fontSize = 18.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "${line.transliteration} (${line.repetitions}x)" +
                                            if (line.fajrOnly) " · Fajr Only" else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (line.fajrOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBn) line.bengali else line.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Per-prayer toggles
                listOf(
                    PrayerName.FAJR,
                    PrayerName.DHUHR,
                    PrayerName.ASR,
                    PrayerName.MAGHRIB,
                    PrayerName.ISHA
                ).forEach { prayer ->
                    val enabled = s.notifications.isAdhanEnabled(prayer)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${strings.prayerLabel(prayer)} Adhan")
                        Switch(
                            checked = enabled,
                            onCheckedChange = { checked ->
                                onUpdateSettings { current ->
                                    val updated = current.notifications.adhanEnabled.toMutableMap()
                                    updated[prayer] = checked
                                    current.copy(notifications = current.notifications.copy(adhanEnabled = updated))
                                }
                            }
                        )
                    }
                }

                Text("Volume: ${s.notifications.volumePercent}%")
                Slider(
                    value = s.notifications.volumePercent.toFloat(),
                    onValueChange = { v ->
                        onUpdateSettings {
                            it.copy(notifications = it.notifications.copy(volumePercent = v.toInt()))
                        }
                    },
                    valueRange = 10f..100f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isBn) "ভাইব্রেশন" else "Vibration")
                    Switch(
                        checked = s.notifications.vibrateEnabled,
                        onCheckedChange = { checked ->
                            onUpdateSettings {
                                it.copy(notifications = it.notifications.copy(vibrateEnabled = checked))
                            }
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isBn) "নামাযের ৫ মিনিট আগে হাদীস" else "Hadith Reminder (5 min before)")
                    Switch(
                        checked = s.notifications.prePrayerReminderEnabled,
                        onCheckedChange = { checked ->
                            onUpdateSettings {
                                it.copy(notifications = it.notifications.copy(prePrayerReminderEnabled = checked))
                            }
                        }
                    )
                }
            }
        }

        // Location & Calculation Method
        item {
            SettingsCard(title = if (isBn) "অবস্থান ও হিসাব পদ্ধতি" else "Location & Prayer Engine") {
                Text("${s.location.cityName}, ${s.location.countryName}", fontWeight = FontWeight.SemiBold)
                state.locationMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onRequestGps) {
                        Text(if (isBn) "GPS অবস্থান নিন" else "Use GPS Location")
                    }
                    OutlinedButton(onClick = { showCityDialog = true }) {
                        Text(if (isBn) "শহর নির্বাচন" else "Select City")
                    }
                }

                HorizontalDivider()
                Text(if (isBn) "গণনা পদ্ধতি" else "Calculation Method", style = MaterialTheme.typography.labelLarge)
                CalculationMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = s.calculationMethod == method,
                            onClick = { onUpdateSettings { it.copy(calculationMethod = method) } }
                        )
                        Text(method.name.replace('_', ' '), style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()
                Text(if (isBn) "আসর পদ্ধতি" else "Asr Juristic Method", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrMethod.entries.forEach { asr ->
                        FilterChip(
                            selected = s.asrMethod == asr,
                            onClick = { onUpdateSettings { it.copy(asrMethod = asr) } },
                            label = { Text(if (asr == AsrMethod.HANAFI) "Hanafi (2x)" else "Shafi / Standard (1x)") }
                        )
                    }
                }
            }
        }

        // Privacy, About & Developer Test Mode
        item {
            SettingsCard(title = if (isBn) "গোপনীয়তা, টেস্ট মোড ও পরিচিতি" else "Privacy, Test Mode & About") {
                Button(onClick = onTriggerTestSimulation, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.triggerTestAdhanAction)
                }
                OutlinedButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.privacyTitle)
                }
                Text(
                    text = "Noor Prayer v1.0.0 · Authentic Public Domain Adhan library, offline verification, AlarmManager exact scheduling.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text(if (isBn) "শহর নির্বাচন করুন" else "Select City") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(IslamicContentRepository.cityPresets.size) { index ->
                        val city = IslamicContentRepository.cityPresets[index]
                        TextButton(
                            onClick = {
                                onSelectCityPreset(city)
                                showCityDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isBn) "${city.nameBn}, ${city.countryBn}" else "${city.nameEn}, ${city.countryEn}",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacyTitle) },
            text = { Text(strings.privacyBody) },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
