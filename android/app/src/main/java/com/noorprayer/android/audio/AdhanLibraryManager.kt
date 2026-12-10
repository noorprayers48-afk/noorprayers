package com.noorprayer.android.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.noorprayer.shared.data.AdhanCatalog
import com.noorprayer.shared.model.AdhanDownloadStatus
import com.noorprayer.shared.model.AuthenticAdhanVoice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

sealed class ResolvedAdhanSource {
    data class RawResource(val resId: Int, val voice: AuthenticAdhanVoice) : ResolvedAdhanSource()
    data class VerifiedLocalFile(val file: File, val voice: AuthenticAdhanVoice) : ResolvedAdhanSource()
    data class VerifiedCustomUri(val uri: Uri, val durationMs: Long) : ResolvedAdhanSource()
}

/**
 * Manages authentic Adhan MP3 downloads, local file storage, and strict file verification
 * (magic MP3/ID3 header, byte size threshold, and decoded audio duration check)
 * before making any recording selectable or playable.
 */
class AdhanLibraryManager(private val context: Context) {

    private val audioDir: File = File(context.filesDir, "adhan_audio").apply { mkdirs() }

    private val _statuses = MutableStateFlow<Map<String, AdhanDownloadStatus>>(emptyMap())
    val statuses: StateFlow<Map<String, AdhanDownloadStatus>> = _statuses.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    init {
        refreshAllStatuses()
    }

    fun refreshAllStatuses() {
        val next = AdhanCatalog.voices.associate { voice ->
            voice.id to computeStatus(voice)
        }
        _statuses.value = next
    }

    fun computeStatus(voice: AuthenticAdhanVoice): AdhanDownloadStatus {
        val downloadedFile = File(audioDir, voice.localFileName)
        if (downloadedFile.exists()) {
            return if (verifyLocalFile(voice, downloadedFile)) {
                AdhanDownloadStatus.DOWNLOADED_VERIFIED
            } else {
                downloadedFile.delete()
                AdhanDownloadStatus.VERIFICATION_FAILED
            }
        }
        if (isBundledVerified(voice)) {
            return AdhanDownloadStatus.BUNDLED_VERIFIED
        }
        return AdhanDownloadStatus.NOT_DOWNLOADED
    }

    fun isVoiceReadyForSelection(voiceId: String): Boolean {
        if (voiceId == CUSTOM_VOICE_ID) return true
        val status = _statuses.value[voiceId] ?: computeStatus(AdhanCatalog.findById(voiceId))
        return status == AdhanDownloadStatus.BUNDLED_VERIFIED ||
            status == AdhanDownloadStatus.DOWNLOADED_VERIFIED
    }

    fun resolvePlayableSource(voiceId: String, customAudioUri: String?): ResolvedAdhanSource? {
        if (voiceId == CUSTOM_VOICE_ID && !customAudioUri.isNullOrBlank()) {
            val uri = Uri.parse(customAudioUri)
            val durationMs = verifyCustomAudioUri(uri)
            if (durationMs != null && durationMs >= MIN_COMPLETE_ADHAN_MS) {
                return ResolvedAdhanSource.VerifiedCustomUri(uri, durationMs)
            }
        }

        val requested = AdhanCatalog.findById(voiceId)
        val localFile = File(audioDir, requested.localFileName)
        if (localFile.exists() && verifyLocalFile(requested, localFile)) {
            return ResolvedAdhanSource.VerifiedLocalFile(localFile, requested)
        }

        val rawName = requested.bundledRawName
        if (!rawName.isNullOrBlank()) {
            val resId = context.resources.getIdentifier(rawName, "raw", context.packageName)
            if (resId != 0 && isBundledVerified(requested)) {
                return ResolvedAdhanSource.RawResource(resId, requested)
            }
        }

        // Fall back only to verified bundled authentic Adhan (never synthetic tones)
        val fallbackVoice = if (requested.isFajrSpecific) {
            AdhanCatalog.findById("mishary_al_afasy_fajr")
        } else {
            AdhanCatalog.findById("nasser_al_qatami")
        }
        val fallbackRaw = fallbackVoice.bundledRawName ?: return null
        val fallbackResId = context.resources.getIdentifier(fallbackRaw, "raw", context.packageName)
        return if (fallbackResId != 0 && isBundledVerified(fallbackVoice)) {
            ResolvedAdhanSource.RawResource(fallbackResId, fallbackVoice)
        } else {
            null
        }
    }

    suspend fun downloadAndVerify(voice: AuthenticAdhanVoice): Result<AdhanDownloadStatus> =
        withContext(Dispatchers.IO) {
            _statuses.update { it + (voice.id to AdhanDownloadStatus.DOWNLOADING) }
            _downloadProgress.update { it + (voice.id to 0) }

            val tmpFile = File(audioDir, "${voice.localFileName}.tmp")
            val finalFile = File(audioDir, voice.localFileName)

            try {
                val url = URL(voice.remoteDownloadUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15_000
                    readTimeout = 45_000
                }
                conn.connect()
                if (conn.responseCode !in 200..299) {
                    throw IllegalStateException("HTTP ${conn.responseCode}")
                }

                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: voice.expectedBytes
                var downloaded = 0L

                conn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(16_384)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                _downloadProgress.update { it + (voice.id to pct) }
                            }
                        }
                    }
                }

                _statuses.update { it + (voice.id to AdhanDownloadStatus.VERIFYING) }
                if (!verifyLocalFile(voice, tmpFile)) {
                    tmpFile.delete()
                    _statuses.update { it + (voice.id to AdhanDownloadStatus.VERIFICATION_FAILED) }
                    return@withContext Result.failure(
                        IllegalStateException("Downloaded Adhan failed completeness/audio verification.")
                    )
                }

                if (finalFile.exists()) finalFile.delete()
                if (!tmpFile.renameTo(finalFile)) {
                    tmpFile.copyTo(finalFile, overwrite = true)
                    tmpFile.delete()
                }

                _downloadProgress.update { it + (voice.id to 100) }
                _statuses.update { it + (voice.id to AdhanDownloadStatus.DOWNLOADED_VERIFIED) }
                Result.success(AdhanDownloadStatus.DOWNLOADED_VERIFIED)
            } catch (e: Exception) {
                tmpFile.delete()
                val fallback = if (isBundledVerified(voice)) {
                    AdhanDownloadStatus.BUNDLED_VERIFIED
                } else {
                    AdhanDownloadStatus.VERIFICATION_FAILED
                }
                _statuses.update { it + (voice.id to fallback) }
                Result.failure(e)
            }
        }

    fun deleteDownloadedVoice(voice: AuthenticAdhanVoice) {
        val file = File(audioDir, voice.localFileName)
        if (file.exists()) file.delete()
        _statuses.update { it + (voice.id to computeStatus(voice)) }
    }

    fun verifyCustomAudioUri(uri: Uri): Long? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            if (hasAudio == "yes" && duration != null && duration >= MIN_COMPLETE_ADHAN_MS) {
                duration
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun isBundledVerified(voice: AuthenticAdhanVoice): Boolean {
        val rawName = voice.bundledRawName ?: return false
        val resId = context.resources.getIdentifier(rawName, "raw", context.packageName)
        if (resId == 0) return false
        val retriever = MediaMetadataRetriever()
        return try {
            val afd = context.resources.openRawResourceFd(resId)
            val lenOk = afd.length >= (voice.expectedBytes * 0.90).toLong()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            lenOk && duration >= MIN_COMPLETE_ADHAN_MS
        } catch (_: Exception) {
            false
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun verifyLocalFile(voice: AuthenticAdhanVoice, file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        val minSize = (voice.expectedBytes * 0.95).toLong().coerceAtLeast(400_000L)
        if (file.length() < minSize) return false
        if (!hasValidMp3Header(file)) return false

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            duration >= MIN_COMPLETE_ADHAN_MS
        } catch (_: Exception) {
            false
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun hasValidMp3Header(file: File): Boolean {
        return try {
            FileInputStream(file).use { fis ->
                val header = ByteArray(4)
                val read = fis.read(header)
                if (read < 3) return false
                val isId3 = header[0] == 'I'.code.toByte() &&
                    header[1] == 'D'.code.toByte() &&
                    header[2] == '3'.code.toByte()
                val b0 = header[0].toInt() and 0xFF
                val b1 = header[1].toInt() and 0xFF
                val isMpegSync = b0 == 0xFF && (b1 and 0xE0) == 0xE0
                isId3 || isMpegSync
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        const val CUSTOM_VOICE_ID = "user_custom_verified"
        const val MIN_COMPLETE_ADHAN_MS = 60_000L
    }
}
