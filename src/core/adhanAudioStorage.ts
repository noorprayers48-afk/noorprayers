import {
  ADHAN_VOICES,
  CUSTOM_VERIFIED_VOICE_ID,
  DEFAULT_FAJR_VOICE_ID,
  DEFAULT_STANDARD_VOICE_ID,
  findAdhanVoiceById,
} from './adhanCatalog';
import type { AdhanDownloadStatus, AuthenticAdhanVoice } from './types';

const CACHE_NAME = 'noor-prayer-adhan-v1';
const MIN_COMPLETE_ADHAN_SECONDS = 60;

function cacheKeyForVoice(voiceId: string): string {
  return `/offline-adhan/${voiceId}.mp3`;
}

function hasValidMp3Header(buffer: ArrayBuffer): boolean {
  if (buffer.byteLength < 4) return false;
  const view = new Uint8Array(buffer, 0, 4);
  const isId3 = view[0] === 0x49 && view[1] === 0x44 && view[2] === 0x33;
  const isMpegSync = view[0] === 0xff && (view[1] & 0xe0) === 0xe0;
  return isId3 || isMpegSync;
}

function probeAudioDurationSeconds(blob: Blob): Promise<number> {
  return new Promise((resolve, reject) => {
    const objectUrl = URL.createObjectURL(blob);
    const audio = new Audio();
    audio.preload = 'metadata';

    const cleanup = () => {
      audio.removeAttribute('src');
      URL.revokeObjectURL(objectUrl);
    };

    const timer = window.setTimeout(() => {
      cleanup();
      reject(new Error('Audio verification timed out'));
    }, 10000);

    audio.onloadedmetadata = () => {
      window.clearTimeout(timer);
      const dur = Number.isFinite(audio.duration) ? audio.duration : 0;
      cleanup();
      resolve(dur);
    };

    audio.onerror = () => {
      window.clearTimeout(timer);
      cleanup();
      reject(new Error('Invalid audio file format'));
    };

    audio.src = objectUrl;
  });
}

export async function verifyAudioBlobCompleteness(
  blob: Blob,
  expectedBytes?: number
): Promise<{ ok: boolean; durationSeconds: number; reason?: string }> {
  if (expectedBytes && blob.size < expectedBytes * 0.95) {
    return { ok: false, durationSeconds: 0, reason: 'Incomplete file size' };
  }
  if (blob.size < 400_000) {
    return { ok: false, durationSeconds: 0, reason: 'File too small for a complete Adhan' };
  }

  const headerBuf = await blob.slice(0, 4).arrayBuffer();
  if (expectedBytes && !hasValidMp3Header(headerBuf)) {
    return { ok: false, durationSeconds: 0, reason: 'Invalid MP3 audio header' };
  }

  try {
    const duration = await probeAudioDurationSeconds(blob);
    if (duration < MIN_COMPLETE_ADHAN_SECONDS) {
      return {
        ok: false,
        durationSeconds: duration,
        reason: `Audio duration (${Math.round(duration)}s) is shorter than a complete Adhan`,
      };
    }
    return { ok: true, durationSeconds: duration };
  } catch (err) {
    return { ok: false, durationSeconds: 0, reason: String(err) };
  }
}

export async function getAllAdhanStatuses(): Promise<Record<string, AdhanDownloadStatus>> {
  const result: Record<string, AdhanDownloadStatus> = {};
  const hasCache = typeof caches !== 'undefined';
  const cache = hasCache ? await caches.open(CACHE_NAME) : null;

  for (const voice of ADHAN_VOICES) {
    if (cache) {
      const cached = await cache.match(cacheKeyForVoice(voice.id));
      if (cached) {
        const blob = await cached.blob();
        if (blob.size >= voice.expectedBytes * 0.95) {
          result[voice.id] = 'DOWNLOADED_VERIFIED';
          continue;
        }
        await cache.delete(cacheKeyForVoice(voice.id));
      }
    }
    result[voice.id] = voice.bundledPublicPath ? 'BUNDLED_VERIFIED' : 'NOT_DOWNLOADED';
  }

  return result;
}

export async function downloadAndVerifyAdhan(
  voice: AuthenticAdhanVoice,
  onStage?: (status: AdhanDownloadStatus) => void
): Promise<{ ok: boolean; status: AdhanDownloadStatus; durationSeconds?: number; error?: string }> {
  onStage?.('DOWNLOADING');
  try {
    const res = await fetch(`/api/adhan-audio/${encodeURIComponent(voice.id)}`);
    if (!res.ok) {
      return { ok: false, status: 'VERIFICATION_FAILED', error: `HTTP ${res.status}` };
    }
    const blob = await res.blob();
    onStage?.('VERIFYING');

    const check = await verifyAudioBlobCompleteness(blob, voice.expectedBytes);
    if (!check.ok) {
      return {
        ok: false,
        status: 'VERIFICATION_FAILED',
        error: check.reason || 'Verification failed',
      };
    }

    if (typeof caches !== 'undefined') {
      const cache = await caches.open(CACHE_NAME);
      await cache.put(
        cacheKeyForVoice(voice.id),
        new Response(blob, {
          headers: { 'Content-Type': 'audio/mpeg', 'Content-Length': String(blob.size) },
        })
      );
    }

    return {
      ok: true,
      status: 'DOWNLOADED_VERIFIED',
      durationSeconds: check.durationSeconds,
    };
  } catch (err) {
    return {
      ok: false,
      status: 'VERIFICATION_FAILED',
      error: err instanceof Error ? err.message : 'Download error',
    };
  }
}

export async function verifyAndSaveCustomAdhanFile(
  file: File
): Promise<{ ok: boolean; durationSeconds: number; error?: string }> {
  const check = await verifyAudioBlobCompleteness(file);
  if (!check.ok) {
    return {
      ok: false,
      durationSeconds: check.durationSeconds,
      error: check.reason || 'Audio verification failed',
    };
  }

  if (typeof caches !== 'undefined') {
    const cache = await caches.open(CACHE_NAME);
    await cache.put(
      cacheKeyForVoice(CUSTOM_VERIFIED_VOICE_ID),
      new Response(file, {
        headers: {
          'Content-Type': file.type || 'audio/mpeg',
          'Content-Length': String(file.size),
        },
      })
    );
  }

  return { ok: true, durationSeconds: check.durationSeconds };
}

export async function removeOfflineAdhan(voiceId: string): Promise<void> {
  if (typeof caches === 'undefined') return;
  const cache = await caches.open(CACHE_NAME);
  await cache.delete(cacheKeyForVoice(voiceId));
}

export async function resolvePlayableAdhanUrl(
  voiceId: string,
  isFajrFallback = false
): Promise<{ url: string; revokeAfter: boolean; resolvedVoiceId: string } | null> {
  if (typeof caches !== 'undefined') {
    const cache = await caches.open(CACHE_NAME);
    const cached = await cache.match(cacheKeyForVoice(voiceId));
    if (cached) {
      const blob = await cached.blob();
      return {
        url: URL.createObjectURL(blob),
        revokeAfter: true,
        resolvedVoiceId: voiceId,
      };
    }
  }

  const voice = findAdhanVoiceById(voiceId);
  if (voice.bundledPublicPath) {
    return {
      url: voice.bundledPublicPath,
      revokeAfter: false,
      resolvedVoiceId: voice.id,
    };
  }

  // Fallback only to verified bundled authentic Adhan (never synthetic tones)
  const fallbackId = isFajrFallback ? DEFAULT_FAJR_VOICE_ID : DEFAULT_STANDARD_VOICE_ID;
  const fallbackVoice = findAdhanVoiceById(fallbackId);
  if (!fallbackVoice.bundledPublicPath) return null;

  return {
    url: fallbackVoice.bundledPublicPath,
    revokeAfter: false,
    resolvedVoiceId: fallbackVoice.id,
  };
}
