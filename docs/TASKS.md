# PHASED IMPLEMENTATION PLAN — DALANGKU ANDROID

Kerjakan fase demi fase secara berurutan. Pastikan project dapat di-compile (`.\gradlew.bat assembleDebug`) di akhir setiap fase sebelum lanjut ke fase berikutnya.

- [x] **Fase 1: Dependensi, Aset & Theme**
  1. Pertahankan konfigurasi Gradle/AGP/Kotlin dari kerangka Android Studio yang sudah berjalan; tambahkan hanya dependensi yang dibutuhkan (`navigation-compose`, `media3-exoplayer`, `datastore-preferences`) tanpa Hilt/Room/KSP dan tanpa `INTERNET` permission.
  2. Ekstrak 2 gambar WebP (base64) dari `DALANGKU UI.html` ke `app/src/main/res/drawable/img_semar.webp` dan `app/src/main/res/drawable/ic_gunungan.webp`.
  3. Bundel font `Atkinson Hyperlegible` (Regular & Bold) di `app/src/main/res/font/` (atau fallback bersih ke SansSerif jika unduh gagal, tapi prioritaskan TTF lokal).
  4. Generate 3 file placeholder audio gamelan (`gamelan_gong.wav`, `gamelan_kendang.wav`, `gamelan_saron.wav`) menggunakan skrip Python sederhana (sine/triangle/percussive synthesis) dan simpan di `app/src/main/assets/audio/`.
  5. Buat `DalangkuTheme` sesuai `docs/DESIGN.md` (termasuk dukungan textScale dari pengaturan).
  6. Buat `app/src/main/assets/content/episodes.json` sesuai `docs/ARCHITECTURE.md` dan pindahkan/salin `assets/content/missions.json` ke `app/src/main/assets/content/missions.json`.

- [x] **Fase 2: Core Data, Audio Engine & Haptics**
  1. Implementasikan `SettingsRepository` (DataStore: `autoVoiceGuide`, `hapticEnabled`, `speechRate`, `largeText`).
  2. Implementasikan `ContentRepository` dengan validasi **Cultural Gate** (`review_status == "approved"` + validasi graf `next_scene_id`).
  3. Implementasikan `HybridAudioPlayer` (putar file lokal via Media3 ExoPlayer jika `audio_asset` terisi; fallback ke Android `TextToSpeech` `id-ID` dengan `speechRate` dinamis jika kosong; terapkan AudioFocus & deteksi TalkBack).
  4. Implementasikan `VoiceRecorderManager` (rekam `.m4a` ke `filesDir/recordings/`, maks 30 detik, timer callback) dan `RecordingRepository` (simpan, baca daftar, hapus fisik file, share via `FileProvider`).

- [ ] **Fase 3: UI Alur Pembuka, Beranda & Panggung Cerita**
  1. Bangun `OpeningScreen` dan `HomeScreen` + `BottomNavBar` + tombol ikon Pengaturan Aksesibilitas & Baca Petunjuk.
  2. Bangun `StoryListScreen` (menampilkan Ep 1 aktif dan Ep 2 terkunci oleh Cultural Gate).
  3. Bangun `StoryDetailScreen` (menampilkan disclaimer adaptasi + kartu metadata Cultural Gate: asal, sumber, izin, peninjau).
  4. Bangun `StoryPlayerScreen` dan `StoryChoiceScreen` terhubung ke `HybridAudioPlayer` dan `HapticFeedbackManager`. Pastikan tombol Play/Pause, Ulangi, dan percabangan A/B berjalan penuh.

- [ ] **Fase 4: UI Studio Dalang, Hasil Karya, Misi Budaya & Aksesibilitas**
  1. Bangun `StudioScreen` lengkap dengan runtime permission `RECORD_AUDIO`, rekam maks 30 detik, putar pratinjau, hapus, dan simpan permanen ke `RecordingRepository`.
  2. Bangun `RecordingsScreen` (daftar rekaman tersimpan, putar, hapus permanen, dan tombol Ekspor yang membuka `GuardianGateDialog` sebelum memanggil Share Sheet).
  3. Bangun `MissionScreen` untuk 3 soal berurutan (Gong, Kendang, Saron) dengan progres bar aksesibel, pemutaran `.wav` via ExoPlayer, umpan balik suara + teks + getar, dan ringkasan selesai.
  4. Bangun `AccessibilityScreen` (4 kontrol pengaturan + tombol dialog Panduan Pendamping).

- [ ] **Fase 5: Audit Aksesibilitas TalkBack & Verifikasi Akhir**
  1. Periksa seluruh layar: target sentuh >= 48dp, `contentDescription` bahasa Indonesia pada semua ikon, `heading()` pada judul layar, `liveRegion` pada status dinamis.
  2. Verifikasi tidak ada audio bocor saat pindah layar atau app di-background.
  3. Jalankan `.\gradlew.bat assembleDebug` dan pastikan zero error.