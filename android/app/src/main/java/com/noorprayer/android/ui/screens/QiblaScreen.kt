package com.noorprayer.android.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noorprayer.android.MainUiState
import com.noorprayer.shared.engine.QiblaCalculator
import com.noorprayer.shared.i18n.AppStrings
import com.noorprayer.shared.model.AppLanguage
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
    state: MainUiState,
    strings: AppStrings,
    onRequestManualCityFallback: () -> Unit
) {
    val context = LocalContext.current
    val isBn = state.settings.language == AppLanguage.BENGALI
    val qiblaBearing = remember(state.settings.location) {
        QiblaCalculator.calculateBearingDegrees(
            state.settings.location.latitude,
            state.settings.location.longitude
        )
    }
    val distanceKm = remember(state.settings.location) {
        QiblaCalculator.calculateDistanceKm(
            state.settings.location.latitude,
            state.settings.location.longitude
        )
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        if (rotationSensor == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            val rotationMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)
                    val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                    deviceAzimuth = (azimuthDeg + 360f) % 360f
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val relativeQibla = ((qiblaBearing - deviceAzimuth + 360.0) % 360.0).toFloat()
    val isAligned = relativeQibla < 5f || relativeQibla > 355f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "${state.settings.location.cityName} (${String.format("%.2f", state.settings.location.latitude)}°, ${String.format("%.2f", state.settings.location.longitude)}°)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val primaryColor = MaterialTheme.colorScheme.primary
        val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
        val onSurface = MaterialTheme.colorScheme.onSurface

        Box(
            modifier = Modifier
                .size(260.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 12f

                drawCircle(
                    color = surfaceColor,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = if (isAligned) Color(0xFF10B981) else primaryColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 6f)
                )

                // Rotate needle relative to device heading
                rotate(degrees = relativeQibla, pivot = center) {
                    drawLine(
                        color = primaryColor,
                        start = center,
                        end = Offset(center.x, center.y - radius * 0.78f),
                        strokeWidth = 10f
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 16f,
                        center = Offset(center.x, center.y - radius * 0.82f)
                    )
                }

                drawCircle(color = onSurface, radius = 10f, center = center)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(64.dp))
                Text(
                    text = "${qiblaBearing.roundToInt()}°",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.qiblaDirectionLabel, style = MaterialTheme.typography.bodyMedium)
                    Text("${qiblaBearing.roundToInt()}°", fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.distanceToKaabaLabel, style = MaterialTheme.typography.bodyMedium)
                    Text("${distanceKm.roundToInt()} km", fontWeight = FontWeight.Bold)
                }
                if (!sensorAvailable) {
                    Text(
                        text = if (isBn) "ডিভাইসে কম্পাস সেন্সর পাওয়া যায়নি। ম্যানুয়াল ডিগ্রি ব্যবহার করুন: ${qiblaBearing.roundToInt()}°।"
                        else "Compass sensor unavailable on this device. Face ${qiblaBearing.roundToInt()}° clockwise from North.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.calibrationGuideTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(strings.calibrationGuideBody, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onRequestManualCityFallback) {
                    Text(if (isBn) "শহর পরিবর্তন করুন (ম্যানুয়াল)" else "Change City (Manual Fallback)")
                }
            }
        }
    }
}
