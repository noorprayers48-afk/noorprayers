package com.noorprayer.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorprayer.android.MainUiState
import com.noorprayer.shared.i18n.AppStrings
import com.noorprayer.shared.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    state: MainUiState,
    strings: AppStrings,
    onTogglePrayerAdhan: (PrayerName) -> Unit,
    onRequestExactAlarm: () -> Unit,
    onTriggerTestSimulation: () -> Unit,
    onStopAdhan: () -> Unit
) {
    val schedule = state.todaySchedule ?: return
    val status = state.status ?: return
    val hijri = state.hijriDate
    val isBn = state.settings.language == AppLanguage.BENGALI

    var expandHadith by remember { mutableStateOf(false) }

    val gregorianStr = remember(state.settings.language) {
        val locale = if (isBn) Locale("bn", "BD") else Locale.ENGLISH
        SimpleDateFormat("EEEE, d MMMM yyyy", locale).format(Date())
    }

    val prayerOrder = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )
    val sunriseEntry = schedule.entryFor(PrayerName.SUNRISE)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        if (!state.canScheduleExactAlarms) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.exactAlarmWarningTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = strings.exactAlarmWarningBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Button(onClick = onRequestExactAlarm) {
                            Text(strings.grantPermissionAction)
                        }
                    }
                }
            }
        }

        // Hero Sanctuary Countdown Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.settings.location.cityName}, ${state.settings.location.countryName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${strings.calculationMethodLabel}: ${state.settings.calculationMethod.id.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    Text(
                        text = gregorianStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    if (hijri != null) {
                        val hMonth = if (isBn) hijri.monthNameBn else hijri.monthNameEn
                        Text(
                            text = "${hijri.day} $hMonth ${hijri.year} AH · ${hijri.monthNameArabic}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = strings.nextPrayerLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                            Text(
                                text = strings.prayerLabel(status.nextPrayer),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = formatClock(status.nextPrayerTime, state.settings.use24HourFormat),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCountdown(status.remainingMillis),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val currentLabel = status.currentPrayer?.let { strings.prayerLabel(it) }
                                ?: if (isBn) "সূর্যোদয় পরবর্তী" else "Post-Sunrise"
                            Text(
                                text = "${strings.currentStatusLabel}: $currentLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Separate Sunrise Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.WbTwilight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = strings.sunriseTimeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = formatClock(sunriseEntry, state.settings.use24HourFormat),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Five Obligatory Prayer Rows with individual Adhan toggle
        items(prayerOrder) { prayer ->
            val entry = schedule.entryFor(prayer)
            val isNext = status.nextPrayer == prayer
            val adhanOn = state.settings.notifications.isAdhanEnabled(prayer)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface,
                tonalElevation = if (isNext) 2.dp else 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = strings.prayerLabel(prayer),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                        )
                        if (isNext) {
                            Text(
                                text = strings.nextPrayerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = formatClock(entry, state.settings.use24HourFormat),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { onTogglePrayerAdhan(prayer) }) {
                            Icon(
                                imageVector = if (adhanOn) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = "Toggle Adhan",
                                tint = if (adhanOn) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // Pre-Prayer Authentic Hadith Preview Card
        state.prePrayerHadith?.let { hadith ->
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.prePrayerHadithTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (hadith.arabic.isNotBlank()) {
                            Text(
                                text = hadith.arabic,
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = if (isBn) hadith.bengali else hadith.english,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (isBn) "${hadith.narratorBn} · ${hadith.referenceBn}"
                            else "${hadith.narratorEn} · ${hadith.referenceEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (expandHadith) {
                            Text(
                                text = if (isBn) hadith.contextNoteBn else hadith.contextNoteEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { expandHadith = !expandHadith }) {
                            Text(strings.readMoreAction)
                        }
                    }
                }
            }
        }

        // Developer Test Mode Controls
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.testModeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    state.testSimulationMessage?.let { msg ->
                        Text(text = msg, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onTriggerTestSimulation) {
                            Text(strings.triggerTestAdhanAction)
                        }
                        OutlinedButton(onClick = onStopAdhan) {
                            Text(strings.stopAdhanAction)
                        }
                    }
                }
            }
        }
    }
}

fun formatClock(entry: PrayerTimeEntry, use24h: Boolean): String {
    return if (use24h) {
        String.format(Locale.US, "%02d:%02d", entry.hour, entry.minute)
    } else {
        val h12 = if (entry.hour % 12 == 0) 12 else entry.hour % 12
        val suffix = if (entry.hour < 12) "AM" else "PM"
        String.format(Locale.US, "%d:%02d %s", h12, entry.minute, suffix)
    }
}

fun formatCountdown(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
