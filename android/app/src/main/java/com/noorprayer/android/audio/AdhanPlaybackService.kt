package com.noorprayer.android.audio

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.noorprayer.android.notifications.NotificationHelper
import com.noorprayer.shared.model.*

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val prayerNameStr = intent?.getStringExtra(EXTRA_PRAYER) ?: PrayerName.DHUHR.name
        val prayer = runCatching { PrayerName.valueOf(prayerNameStr) }.getOrDefault(PrayerName.DHUHR)
        val langStr = intent?.getStringExtra(EXTRA_LANGUAGE) ?: AppLanguage.ENGLISH.name
        val language = runCatching { AppLanguage.valueOf(langStr) }.getOrDefault(AppLanguage.ENGLISH)
        val city = intent?.getStringExtra(EXTRA_CITY) ?: "Noor Prayer"
        val defaultVoice = if (prayer == PrayerName.FAJR) "mishary_al_afasy_fajr" else "nasser_al_qatami"
        val voiceId = intent?.getStringExtra(EXTRA_VOICE_ID) ?: defaultVoice
        val customUriStr = intent?.getStringExtra(EXTRA_CUSTOM_URI)
        val volumePercent = intent?.getIntExtra(EXTRA_VOLUME, 90) ?: 90
        val vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true

        NotificationHelper.createChannels(this)
        val notification = NotificationHelper.buildAdhanPlaybackNotification(this, prayer, language, city)
        startForeground(NotificationHelper.NOTIF_ID_ADHAN, notification)

        acquireAdhanWakeLock()
        if (vibrate) {
            triggerGentleVibration()
        }
        startAuthenticAdhanAudio(voiceId, customUriStr, volumePercent)

        return START_NOT_STICKY
    }

    private fun acquireAdhanWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        // Full authentic Arabic Adhan recordings range from 2.5 to 3.7 minutes
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NoorPrayer::AdhanWakeLock").apply {
            acquire(300_000L)
        }
    }

    private fun triggerGentleVibration() {
        val pattern = longArrayOf(0, 350, 200, 350)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    private fun startAuthenticAdhanAudio(voiceId: String, customUriStr: String?, volumePercent: Int) {
        stopMediaPlayerOnly()
        val libraryManager = AdhanLibraryManager(applicationContext)
        val resolved = libraryManager.resolvePlayableSource(voiceId, customUriStr)
        if (resolved == null) {
            stopPlaybackAndSelf()
            return
        }

        val volume = (volumePercent.coerceIn(0, 100) / 100f)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setVolume(volume, volume)
            setOnCompletionListener {
                stopPlaybackAndSelf()
            }
            setOnErrorListener { _, _, _ ->
                stopPlaybackAndSelf()
                true
            }
        }

        try {
            when (resolved) {
                is ResolvedAdhanSource.VerifiedCustomUri -> {
                    player.setDataSource(applicationContext, resolved.uri)
                }
                is ResolvedAdhanSource.VerifiedLocalFile -> {
                    player.setDataSource(resolved.file.absolutePath)
                }
                is ResolvedAdhanSource.RawResource -> {
                    val afd = resources.openRawResourceFd(resolved.resId)
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
            }
            player.prepare()
            player.start()
            mediaPlayer = player
        } catch (_: Exception) {
            player.release()
            stopPlaybackAndSelf()
        }
    }

    private fun stopMediaPlayerOnly() {
        mediaPlayer?.let {
            runCatching { if (it.isPlaying) it.stop() }
            runCatching { it.release() }
        }
        mediaPlayer = null
    }

    private fun stopPlaybackAndSelf() {
        stopMediaPlayerOnly()
        wakeLock?.let { if (it.isHeld) runCatching { it.release() } }
        wakeLock = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopMediaPlayerOnly()
        wakeLock?.let { if (it.isHeld) runCatching { it.release() } }
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.noorprayer.android.ACTION_PLAY_ADHAN"
        const val ACTION_STOP = "com.noorprayer.android.ACTION_STOP_ADHAN_SERVICE"
        const val EXTRA_PRAYER = "extra_prayer"
        const val EXTRA_LANGUAGE = "extra_language"
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_VOICE_ID = "extra_voice_id"
        const val EXTRA_CUSTOM_URI = "extra_custom_uri"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_VIBRATE = "extra_vibrate"

        fun startAdhan(
            context: Context,
            prayer: PrayerName,
            settings: UserSettings
        ) {
            val voiceId = settings.notifications.voiceIdFor(prayer)
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_PRAYER, prayer.name)
                putExtra(EXTRA_LANGUAGE, settings.language.name)
                putExtra(EXTRA_CITY, settings.location.cityName)
                putExtra(EXTRA_VOICE_ID, voiceId)
                putExtra(EXTRA_CUSTOM_URI, settings.notifications.customAudioUri)
                putExtra(EXTRA_VOLUME, settings.notifications.volumePercent)
                putExtra(EXTRA_VIBRATE, settings.notifications.vibrateEnabled)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopAdhan(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
