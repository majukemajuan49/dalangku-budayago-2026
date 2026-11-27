# TECH STACK & AGENT RULES — DALANGKU

## 1. Stack Terkunci
- **Bahasa:** Kotlin (minSdk 26, targetSdk 35, compileSdk 35)
- **UI:** Jetpack Compose + Material 3 (single-activity architecture)
- **Navigasi:** `androidx.navigation:navigation-compose`
- **Audio Playback:** `androidx.media3:media3-exoplayer` (utama untuk file audio lokal) + Android `android.speech.tts.TextToSpeech` (`Locale("id", "ID")`, fallback jika `audio_asset` kosong)
- **Audio Recording:** Android native `android.media.MediaRecorder` (output `.m4a` AAC di `context.filesDir/recordings/`)
- **Penyimpanan Lokal:**
  - Preferensi aksesibilitas: `androidx.datastore:datastore-preferences`
  - Konten cerita & misi: File JSON statis di `app/src/main/assets/content/` diparsing dengan `kotlinx.serialization` (atau `org.json` bawaan Android agar build lebih cepat & nol error plugin)
  - Indeks rekaman Studio Dalang: File `recordings_index.json` di `context.filesDir/`
- **Share / Ekspor:** Android `FileProvider` + `Intent.ACTION_SEND`
- **Haptics:** Android `Vibrator` / `VibratorManager` (`VibrationEffect.createOneShot`)

## 2. Aturan Keras untuk Coding Agent
1. **NO KSP / NO KAPT / NO Hilt / NO Room:** Gunakan manual AppContainer (constructor injection sederhana) dan `org.json` bawaan Android agar Gradle build cepat dan bebas error kompilasi.
2. **Offline-First 100%:** Tidak boleh ada `INTERNET` permission. Font `Atkinson Hyperlegible` (Regular & Bold) wajib dibundel lokal di `res/font/`.
3. **TalkBack-First Accessibility Rules:**
   - Setiap elemen interaktif wajib memiliki ukuran target sentuh minimal **48dp × 48dp** (tombol aksi utama **56dp+**).
   - Semua tombol ikon wajib memiliki `contentDescription` berbahasa Indonesia yang jelas.
   - Gunakan `Modifier.semantics { heading() }` pada judul setiap layar.
   - Gunakan `Modifier.semantics { liveRegion = LiveRegionMode.Polite }` pada pesan status (pilihan terpilih, status rekaman, jawaban Misi Budaya).
   - **Anti-Tabrakan Suara TalkBack:** Cek `AccessibilityManager.isTouchExplorationEnabled`. Jika TalkBack aktif, JANGAN auto-play TTS/narasi secara otomatis saat layar baru dibuka; biarkan TalkBack selesai membacakan heading layar, dan pengguna menekan tombol Putar secara sadar.
   - Hentikan semua audio (ExoPlayer, TTS, MediaRecorder) secara bersih saat pindah layar atau `ON_STOP` lifecycle.
4. **Privasi & Keamanan Anak:**
   - Izin `RECORD_AUDIO` hanya diminta tepat saat pengguna menekan tombol rekam di Studio Dalang.
   - Saat rekaman dihapus, hapus file fisik `.m4a` sekaligus entrinya dari `recordings_index.json`.