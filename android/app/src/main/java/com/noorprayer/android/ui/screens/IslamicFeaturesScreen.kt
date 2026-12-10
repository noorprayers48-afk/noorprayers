package com.noorprayer.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorprayer.android.MainUiState
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.shared.data.IslamicContentRepository
import com.noorprayer.shared.model.AppLanguage
import com.noorprayer.shared.model.PrayerName

@Composable
fun IslamicFeaturesScreen(
    state: MainUiState,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit
) {
    val isBn = state.settings.language == AppLanguage.BENGALI
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = if (isBn) {
        listOf("তাসবীহ", "দোয়া", "৯৯ নাম", "রমজান", "কুরআন")
    } else {
        listOf("Tasbeeh", "Dua", "99 Names", "Ramadan", "Quran")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> TasbeehTab(state.tasbeehCount, isBn, onIncrementTasbeeh, onResetTasbeeh)
            1 -> DailyDuaTab(isBn)
            2 -> AllahNamesTab(isBn)
            3 -> RamadanTimetableTab(state, isBn)
            4 -> QuranReadingTab(isBn)
        }
    }
}

@Composable
private fun TasbeehTab(
    count: Int,
    isBn: Boolean,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var target by remember { mutableIntStateOf(33) }
    val dhikrs = listOf(
        "سُبْحَانَ اللَّهِ" to if (isBn) "সুবহানাল্লাহ" else "SubhanAllah",
        "الْحَمْدُ لِلَّهِ" to if (isBn) "আলহামদুলিল্লাহ" else "Alhamdulillah",
        "اللَّهُ أَكْبَرُ" to if (isBn) "আল্লাহু আকবার" else "Allahu Akbar",
        "أَسْتَغْفِرُ اللَّهَ" to if (isBn) "আস্তাগফিরুল্লাহ" else "Astaghfirullah"
    )
    var selectedDhikr by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(33, 99, 100).forEach { goal ->
                FilterChip(
                    selected = target == goal,
                    onClick = { target = goal },
                    label = { Text("$goal") }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dhikrs.forEachIndexed { idx, pair ->
                FilterChip(
                    selected = selectedDhikr == idx,
                    onClick = { selectedDhikr = idx },
                    label = { Text(pair.second) }
                )
            }
        }

        Text(
            text = dhikrs[selectedDhikr].first,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$count",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = if (isBn) "লক্ষ্য: $target (চক্র ${(count / target) + 1})"
                    else "Target: $target · Cycle ${(count / target) + 1}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onIncrement()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = if (isBn) "গণনা করুন (+১)" else "Tap to Count (+1)",
                style = MaterialTheme.typography.titleMedium
            )
        }

        OutlinedButton(onClick = onReset) {
            Text(if (isBn) "রিসেট করুন" else "Reset Counter")
        }
    }
}

@Composable
private fun DailyDuaTab(isBn: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(IslamicContentRepository.dailyDuas) { dua ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBn) dua.titleBn else dua.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = dua.arabic,
                        fontSize = 20.sp,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = dua.transliteration,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isBn) dua.bengali else dua.english,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = dua.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AllahNamesTab(isBn: Boolean) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) IslamicContentRepository.allahNames99
        else IslamicContentRepository.allahNames99.filter {
            it.transliteration.contains(query, ignoreCase = true) ||
                it.english.contains(query, ignoreCase = true) ||
                it.bengali.contains(query, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(if (isBn) "নাম খুঁজুন..." else "Search 99 Names...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.number}. ${item.transliteration}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) item.bengali else item.english,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.arabic,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanTimetableTab(state: MainUiState, isBn: Boolean) {
    val thirtyDays = remember(state.settings) {
        (0 until 30).map { offset ->
            val sched = SettingsDataStore.computeScheduleForDay(state.settings, offset)
            Triple(offset + 1, sched.entryFor(PrayerName.FAJR), sched.entryFor(PrayerName.MAGHRIB))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = if (isBn) "৩০ দিনের সেহরি ও ইফতারের সময়সূচি (${state.settings.location.cityName})"
                else "30-Day Sehri & Iftar Schedule (${state.settings.location.cityName})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        items(thirtyDays) { (dayNum, fajr, maghrib) ->
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (isBn) "দিন $dayNum" else "Day $dayNum", fontWeight = FontWeight.Medium)
                    Text(
                        text = "${if (isBn) "সেহরি" else "Sehri"}: ${formatClock(fajr, state.settings.use24HourFormat)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${if (isBn) "ইফতার" else "Iftar"}: ${formatClock(maghrib, state.settings.use24HourFormat)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranReadingTab(isBn: Boolean) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(IslamicContentRepository.quranSurahs) { surah ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isBn) surah.nameBn else surah.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = surah.nameArabic, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    surah.ayahs.forEach { ayah ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${ayah.arabic} ﴿${ayah.numberInSurah}﴾",
                                fontSize = 20.sp,
                                lineHeight = 34.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = if (isBn) ayah.bengali else ayah.english,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
        }
    }
}
