package com.noorprayer.android.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.noorprayer.android.MainActivity
import com.noorprayer.android.data.SettingsDataStore
import com.noorprayer.shared.engine.SolarPrayerCalculator
import com.noorprayer.shared.i18n.stringsFor
import com.noorprayer.shared.model.PrayerName
import com.noorprayer.shared.model.PrayerTimeEntry
import kotlinx.coroutines.runBlocking
import java.util.Locale

class NoorPrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoorPrayerWidget()
}

class NoorPrayerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = runBlocking { SettingsDataStore(context).getCurrentSettings() }
        val today = SettingsDataStore.computeScheduleForDay(settings, 0)
        val tomorrow = SettingsDataStore.computeScheduleForDay(settings, 1)
        val now = System.currentTimeMillis()
        val status = SolarPrayerCalculator.resolveStatus(now, today, tomorrow)
        val strings = stringsFor(settings.language)

        val remainingMinutes = (status.remainingMillis / 60_000L).coerceAtLeast(0L)
        val hrs = remainingMinutes / 60
        val mins = remainingMinutes % 60
        val countdownStr = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"

        val obligatory = listOf(
            PrayerName.FAJR,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA
        )

        provideContent {
            val bg = ColorProvider(Color(0xFF064E3B))
            val gold = ColorProvider(Color(0xFFF5D061))
            val white = ColorProvider(Color(0xFFECFDF5))
            val muted = ColorProvider(Color(0xFFA7F3D0))

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(bg)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Horizontal.Start,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = settings.location.cityName,
                            style = TextStyle(color = muted, fontSize = 11.sp)
                        )
                        Text(
                            text = "${strings.prayerLabel(status.nextPrayer)} · ${formatEntry(status.nextPrayerTime, settings.use24HourFormat)}",
                            style = TextStyle(color = gold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "-$countdownStr",
                        style = TextStyle(color = white, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = GlanceModifier.height(10.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                ) {
                    obligatory.forEach { prayer ->
                        val entry = today.entryFor(prayer)
                        val isNext = prayer == status.nextPrayer
                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                        ) {
                            Text(
                                text = strings.prayerLabel(prayer),
                                style = TextStyle(
                                    color = if (isNext) gold else muted,
                                    fontSize = 10.sp,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                            Text(
                                text = formatEntry(entry, settings.use24HourFormat),
                                style = TextStyle(
                                    color = if (isNext) gold else white,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun formatEntry(entry: PrayerTimeEntry, use24h: Boolean): String {
        return if (use24h) {
            String.format(Locale.US, "%02d:%02d", entry.hour, entry.minute)
        } else {
            val h12 = if (entry.hour % 12 == 0) 12 else entry.hour % 12
            val amPm = if (entry.hour < 12) "AM" else "PM"
            String.format(Locale.US, "%d:%02d %s", h12, entry.minute, amPm)
        }
    }

    companion object {
        suspend fun updateWidgets(context: Context) {
            runCatching { NoorPrayerWidget().updateAll(context) }
        }
    }
}
