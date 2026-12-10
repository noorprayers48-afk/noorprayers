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
import androidx.compose.ui.unit.dp
import com.noorprayer.android.MainUiState
import com.noorprayer.shared.i18n.AppStrings
import com.noorprayer.shared.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScheduleVerificationScreen(
    state: MainUiState,
    strings: AppStrings,
    onVerifyNow: () -> Unit,
    onRescheduleAlarms: () -> Unit
) {
    val isBn = state.settings.language == AppLanguage.BENGALI
    val today = state.todaySchedule
    val tomorrow = state.tomorrowSchedule
    val bundle = state.rollingBundle
    val report = state.verificationReport
    val audit = state.alarmAudit
    var showFull30Days by remember { mutableStateOf(false) }

    val obligatory = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )

    val lastUpdatedText = remember(report.lastSuccessfulUpdateMillis, state.settings.language) {
        if (report.lastSuccessfulUpdateMillis <= 0L) {
            if (isBn) "অফলাইনে গণনা করা হয়েছে" else "Calculated locally"
        } else {
            val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", if (isBn) Locale("bn", "BD") else Locale.ENGLISH)
            fmt.format(Date(report.lastSuccessfulUpdateMillis))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Verification & Discrepancy Status Card
        item {
            val isDiscrepancy = report.status == VerificationSourceStatus.DISCREPANCY_DETECTED
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDiscrepancy) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.verificationStatusLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = report.status.name.replace('_', ' '),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = if (isBn) report.summaryMessageBn else report.summaryMessageEn,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (report.discrepancies.isNotEmpty()) {
                        HorizontalDivider()
                        report.discrepancies.forEach { d ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.prayerLabel(d.prayer), fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${d.calculatedTime} vs ${d.trustedApiTime} (${if (d.deltaMinutes > 0) "+" else ""}${d.deltaMinutes}m)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    HorizontalDivider()
                    Text("${strings.calculationMethodLabel}: ${state.settings.calculationMethod.name.replace('_', ' ')} · ${state.settings.asrMethod.name}", style = MaterialTheme.typography.bodySmall)
                    Text("${state.settings.location.cityName}, ${state.settings.location.countryName} (${state.settings.location.timezoneId})", style = MaterialTheme.typography.bodySmall)
                    Text("${strings.lastUpdatedLabel}: $lastUpdatedText", style = MaterialTheme.typography.bodySmall)

                    Button(
                        onClick = onVerifyNow,
                        enabled = !state.isVerifying,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isVerifying) "Verifying..." else strings.verifyNowAction)
                    }
                }
            }
        }

        // Alarm Scheduling Status Audit Card
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.alarmStatusLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = audit.status.name.replace('_', ' '),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    audit.prayerAlarms.forEach { info ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.prayerLabel(info.prayer), style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (info.isScheduled) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (info.isScheduled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (info.isScheduled) {
                                        if (info.isExact) "Exact (#${info.requestCode})" else "Inexact (#${info.requestCode})"
                                    } else "Missing",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    OutlinedButton(onClick = onRescheduleAlarms, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isBn) "অ্যালার্ম পুনরায় যাচাই ও শিডিউল করুন" else "Recalculate & Audit All 5 Alarms")
                    }
                }
            }
        }

        // Today & Tomorrow Side-by-Side Comparison
        if (today != null && tomorrow != null) {
            item {
                Card(shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isBn) "আজ ও আগামীকালের সময়সূচি" else "Today & Tomorrow Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        obligatory.forEach { prayer ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.prayerLabel(prayer), modifier = Modifier.weight(1f))
                                Text(
                                    text = formatClock(today.entryFor(prayer), state.settings.use24HourFormat),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatClock(tomorrow.entryFor(prayer), state.settings.use24HourFormat),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Next 7 Days (Expandable to 30-Day Cached Schedule)
        if (bundle != null) {
            val displayDays = if (showFull30Days) bundle.nextThirtyDays else bundle.nextSevenDays
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBn) {
                            if (showFull30Days) "পরবর্তী ৩০ দিনের সময়সূচি" else "পরবর্তী ৭ দিনের সময়সূচি"
                        } else {
                            if (showFull30Days) "Next 30 Days Cached Schedule" else "Next 7 Days Schedule"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showFull30Days = !showFull30Days }) {
                        Text(if (showFull30Days) "Show 7 Days" else "Show 30 Days")
                    }
                }
            }

            items(displayDays) { daySched ->
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${daySched.year}-${daySched.month.toString().padStart(2, '0')}-${daySched.day.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            obligatory.forEach { p ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(strings.prayerLabel(p), style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = formatClock(daySched.entryFor(p), state.settings.use24HourFormat)
                                            .replace(" AM", "").replace(" PM", ""),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
