package com.noorprayer.android

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.noorprayer.android.ui.screens.*
import com.noorprayer.android.ui.theme.IslamicGeometricBackground
import com.noorprayer.android.ui.theme.NoorPrayerTheme
import com.noorprayer.shared.i18n.stringsFor

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.uiState.collectAsState()
            val strings = stringsFor(state.settings.language)
            var currentRoute by remember { mutableIntStateOf(0) }

            val notificationPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { _ -> }

            val locationPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { perms ->
                val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                if (granted) {
                    viewModel.fetchGpsLocation()
                }
            }

            val audioPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    viewModel.verifyAndSelectCustomAudio(uri)
                }
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            NoorPrayerTheme(themeMode = state.settings.themeMode) {
                Scaffold(
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = {
                                Text(
                                    text = strings.appName,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentRoute == 0,
                                onClick = { currentRoute = 0 },
                                icon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
                                label = { Text(strings.navHome) }
                            )
                            NavigationBarItem(
                                selected = currentRoute == 1,
                                onClick = { currentRoute = 1 },
                                icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                                label = { Text(strings.navQibla) }
                            )
                            NavigationBarItem(
                                selected = currentRoute == 2,
                                onClick = { currentRoute = 2 },
                                icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                                label = { Text(strings.navIslamic) }
                            )
                            NavigationBarItem(
                                selected = currentRoute == 3,
                                onClick = { currentRoute = 3 },
                                icon = { Icon(Icons.Default.VerifiedUser, contentDescription = null) },
                                label = { Text(strings.navVerify) }
                            )
                            NavigationBarItem(
                                selected = currentRoute == 4,
                                onClick = { currentRoute = 4 },
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                label = { Text(strings.navSettings) }
                            )
                        }
                    }
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        IslamicGeometricBackground()

                        when (currentRoute) {
                            0 -> HomeDashboardScreen(
                                state = state,
                                strings = strings,
                                onTogglePrayerAdhan = viewModel::togglePrayerAdhan,
                                onRequestExactAlarm = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        startActivity(
                                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = Uri.parse("package:$packageName")
                                            }
                                        )
                                    }
                                },
                                onTriggerTestSimulation = viewModel::triggerTestModeSimulation,
                                onStopAdhan = viewModel::stopActiveAdhanService
                            )

                            1 -> QiblaScreen(
                                state = state,
                                strings = strings,
                                onRequestManualCityFallback = { currentRoute = 4 }
                            )

                            2 -> IslamicFeaturesScreen(
                                state = state,
                                onIncrementTasbeeh = viewModel::incrementTasbeeh,
                                onResetTasbeeh = viewModel::resetTasbeeh
                            )

                            3 -> ScheduleVerificationScreen(
                                state = state,
                                strings = strings,
                                onVerifyNow = viewModel::verifyTimetableNow,
                                onRescheduleAlarms = viewModel::forceRecalculateAndReschedule
                            )

                            4 -> SettingsScreen(
                                state = state,
                                strings = strings,
                                onUpdateSettings = viewModel::updateSettings,
                                onSelectCityPreset = viewModel::selectCityPreset,
                                onRequestGps = {
                                    locationPermLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onDownloadAdhanVoice = viewModel::downloadAdhanVoice,
                                onDeleteDownloadedVoice = viewModel::deleteDownloadedAdhan,
                                onSelectStandardVoice = viewModel::selectStandardAdhanVoice,
                                onSelectFajrVoice = viewModel::selectFajrAdhanVoice,
                                onPreviewFullAdhan = viewModel::previewFullAdhan,
                                onStopPreview = viewModel::stopPreviewSound,
                                onPickCustomAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                                onTriggerTestSimulation = viewModel::triggerTestModeSimulation
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsState()
    }
}
