import express from 'express';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import JSZip from 'jszip';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ANDROID_ROOT = path.resolve(__dirname, 'android');
const DIST_ROOT = path.resolve(__dirname, 'dist');
const PORT = Number(process.env.PORT || 3000);

interface AndroidFileEntry {
  path: string;
  size: number;
  isBinary: boolean;
  content: string | null;
}

function collectAndroidFiles(dir: string, baseDir: string): AndroidFileEntry[] {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  const results: AndroidFileEntry[] = [];

  for (const entry of entries) {
    if (entry.name.startsWith('.gradle') || entry.name === 'build') continue;
    const fullPath = path.join(dir, entry.name);
    const relPath = path.relative(baseDir, fullPath).replace(/\\/g, '/');

    if (entry.isDirectory()) {
      results.push(...collectAndroidFiles(fullPath, baseDir));
    } else {
      const stat = fs.statSync(fullPath);
      const isBinary = /\.(wav|mp3|png|jpg|webp|jar)$/i.test(entry.name);
      results.push({
        path: relPath,
        size: stat.size,
        isBinary,
        content: isBinary ? null : fs.readFileSync(fullPath, 'utf-8'),
      });
    }
  }
  return results.sort((a, b) => a.path.localeCompare(b.path));
}

async function startServer() {
  const app = express();

  app.get('/api/android-files', (_req, res) => {
    try {
      const files = collectAndroidFiles(ANDROID_ROOT, ANDROID_ROOT);
      res.json({ root: 'android', count: files.length, files });
    } catch (err) {
      res.status(500).json({ error: String(err) });
    }
  });

  app.get('/api/download-android-zip', async (_req, res) => {
    try {
      const zip = new JSZip();
      const files = collectAndroidFiles(ANDROID_ROOT, ANDROID_ROOT);
      for (const file of files) {
        const fullPath = path.join(ANDROID_ROOT, file.path);
        const data = fs.readFileSync(fullPath);
        zip.file(`NoorPrayer-Android/${file.path}`, data);
      }
      const buffer = await zip.generateAsync({ type: 'nodebuffer', compression: 'DEFLATE' });
      res.setHeader('Content-Type', 'application/zip');
      res.setHeader('Content-Disposition', 'attachment; filename="NoorPrayer-Android.zip"');
      res.send(buffer);
    } catch (err) {
      res.status(500).json({ error: String(err) });
    }
  });

  const ADHAN_AUDIO_SOURCES: Record<
    string,
    { localFile?: string; remoteUrl: string; expectedBytes: number }
  > = {
    nasser_al_qatami: {
      localFile: 'nasser_al_qatami_adhan.mp3',
      remoteUrl: 'https://archive.org/download/adhan.notifications/Nasser_al_Qatami_Adhan.mp3',
      expectedBytes: 1158044,
    },
    majed_al_hamathani: {
      remoteUrl: 'https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3',
      expectedBytes: 1851436,
    },
    ahmed_al_imadi: {
      remoteUrl: 'https://archive.org/download/adhan.notifications/Ahmed_al_Imadi_Adhan.mp3',
      expectedBytes: 2969750,
    },
    mokhtar_hadj_slimane: {
      remoteUrl: 'https://archive.org/download/adhan.notifications/Mokhtar_Hadj_Slimane_Adhan.mp3',
      expectedBytes: 3218790,
    },
    mishary_al_afasy_fajr: {
      localFile: 'mishary_al_afasy_fajr_adhan.mp3',
      remoteUrl: 'https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan.mp3',
      expectedBytes: 3106934,
    },
    mishary_al_afasy_fajr_dua: {
      remoteUrl: 'https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan_with_Dua.mp3',
      expectedBytes: 3495897,
    },
  };

  app.get('/api/adhan-audio/:voiceId', async (req, res) => {
    const voiceId = String(req.params.voiceId || '');
    const meta = ADHAN_AUDIO_SOURCES[voiceId];
    if (!meta) {
      res.status(404).json({ ok: false, reason: 'UNKNOWN_VOICE' });
      return;
    }

    try {
      if (meta.localFile) {
        const bundledPath = path.resolve(__dirname, 'public', 'audio', 'adhan', meta.localFile);
        if (fs.existsSync(bundledPath)) {
          const stat = fs.statSync(bundledPath);
          res.setHeader('Content-Type', 'audio/mpeg');
          res.setHeader('Content-Length', String(stat.size));
          res.setHeader('Cache-Control', 'public, max-age=31536000');
          fs.createReadStream(bundledPath).pipe(res);
          return;
        }
      }

      const controller = new AbortController();
      const timer = setTimeout(() => controller.abort(), 30000);
      const upstream = await fetch(meta.remoteUrl, {
        redirect: 'follow',
        signal: controller.signal,
      });
      clearTimeout(timer);

      if (!upstream.ok) {
        res.status(502).json({ ok: false, reason: 'UPSTREAM_AUDIO_ERROR' });
        return;
      }

      const arrayBuffer = await upstream.arrayBuffer();
      const buffer = Buffer.from(arrayBuffer);
      if (buffer.byteLength < meta.expectedBytes * 0.9) {
        res.status(502).json({ ok: false, reason: 'INCOMPLETE_AUDIO' });
        return;
      }

      res.setHeader('Content-Type', 'audio/mpeg');
      res.setHeader('Content-Length', String(buffer.byteLength));
      res.setHeader('Cache-Control', 'public, max-age=31536000');
      res.send(buffer);
    } catch {
      res.status(503).json({ ok: false, reason: 'OFFLINE_OR_TIMEOUT' });
    }
  });

  app.get('/api/verify-timetable', async (req, res) => {
    const lat = Number(req.query.lat);
    const lon = Number(req.query.lon);
    const date = String(req.query.date || '');
    const method = Number(req.query.method || 1);
    const school = Number(req.query.school || 1);

    if (!Number.isFinite(lat) || !Number.isFinite(lon) || !/^\d{2}-\d{2}-\d{4}$/.test(date)) {
      res.status(400).json({ ok: false, reason: 'INVALID_PARAMS' });
      return;
    }

    try {
      const controller = new AbortController();
      const timer = setTimeout(() => controller.abort(), 7000);
      const apiUrl = `https://api.aladhan.com/v1/timings/${date}?latitude=${lat}&longitude=${lon}&method=${method}&school=${school}`;
      const upstream = await fetch(apiUrl, { signal: controller.signal });
      clearTimeout(timer);

      if (!upstream.ok) {
        res.status(502).json({ ok: false, reason: 'UPSTREAM_ERROR' });
        return;
      }
      const json = (await upstream.json()) as {
        data?: { timings?: Record<string, string>; meta?: { method?: { name?: string } } };
      };
      const timings = json.data?.timings;
      if (!timings) {
        res.status(502).json({ ok: false, reason: 'EMPTY_TIMINGS' });
        return;
      }
      res.json({
        ok: true,
        sourceName: `AlAdhan API (${json.data?.meta?.method?.name || `Method ${method}`})`,
        timings: {
          FAJR: timings.Fajr,
          SUNRISE: timings.Sunrise,
          DHUHR: timings.Dhuhr,
          ASR: timings.Asr,
          MAGHRIB: timings.Maghrib,
          ISHA: timings.Isha,
        },
      });
    } catch {
      res.status(503).json({ ok: false, reason: 'OFFLINE_OR_TIMEOUT' });
    }
  });

  if (process.env.NODE_ENV !== 'production') {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    app.use(express.static(DIST_ROOT));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(DIST_ROOT, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Noor Prayer server running on http://0.0.0.0:${PORT}`);
  });
}

startServer();
