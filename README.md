# DALANGKU — Panggung Budaya Tanpa Batas

> *"Tak harus melihat untuk menjadi dalang."*

**DALANGKU** adalah aplikasi Android native pembelajaran wayang kulit Jawa berbasis audio interaktif yang dirancang secara inklusif untuk anak tunanetra dan *low vision* (usia 7–12 tahun). Anak tidak sekadar menjadi pendengar pasif, melainkan berperan langsung sebagai **dalang**—mendengarkan lakon bercabang, menentukan jalannya cerita, mengenali bunyi gamelan, dan merekam karya suaranya sendiri secara luring (*offline-first*).

Dikembangkan oleh **Tim DALANGKU — Universitas Diponegoro, Semarang** untuk kompetisi **BUDAYA GO! 2026** (Kategori Inovasi Digital, Subtema 4: Pembelajaran dan Edukasi Digital Berbasis Budaya).

---

## Fitur Utama (Android MVP)

1. **Panggung Cerita & Cultural Gate (JSON-Driven)**
   - Cerita interaktif bercabang (Episode 1: *"Semar & Sahabat"*, 3 adegan dengan pilihan A/B).
   - **Cultural Gate di level sistem:** Aplikasi memvalidasi `review_status == "approved"` dan integritas graf `next_scene_id` dari paket JSON. Materi yang belum disetujui peninjau budaya (contoh: Episode 2) otomatis terkunci dan tidak dapat diputar.
   - Penanda terpisah antara **Kisah Adaptasi** dan **Fakta Budaya**, lengkap dengan catatan asal, sumber, izin, dan peninjau.
2. **Studio Dalang & Hasil Karya (Privat & Luring)**
   - Perekaman suara langsung via mikrofon (maksimal 30 detik, format `.m4a`) tersimpan lokal di ruang privat aplikasi (`filesDir`).
   - Putar ulang, simpan permanen, dan hapus berkas secara fisik.
   - Ekspor karya menggunakan Android Share Sheet hanya setelah melewati **Konfirmasi Wali** (*Guardian Gate*).
3. **Misi Budaya**
   - Rangkaian 3 kuis audio berurutan untuk mengenali bunyi instrumen gamelan (**Gong, Kendang, Saron**) dengan umpan balik suara, teks, dan getar opsional.
4. **Aksesibilitas TalkBack-First & Low Vision**
   - Pengaturan khusus: toggle instruksi suara, toggle isyarat getar, kecepatan narasi (`0.8x / 1.0x / 1.2x`), dan mode teks besar (`1.25x`).
   - Kontras tinggi dengan font **Atkinson Hyperlegible** lokal, target sentuh minimal `48dp`, semantik `heading()` & `liveRegion`, serta deteksi TalkBack agar suara narasi tidak bertabrakan dengan pembaca layar.

---

## Teknologi & Prinsip Arsitektur

- **Platform:** Android Native (`minSdk 26`, `targetSdk 35`)
- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Audio & Haptics:** Media3 ExoPlayer (dengan *fallback* Android `TextToSpeech` `id-ID`), `MediaRecorder`, dan `Vibrator`
- **Penyimpanan:** Offline-first 100% (tanpa izin `INTERNET`, tanpa akun anak, tanpa unggah otomatis) menggunakan Jetpack DataStore Preferences dan penyimpanan berkas lokal
- **Dokumentasi Spesifikasi:** Seluruh dokumen perancangan tersedia di folder `docs/`:
  - [`docs/PRD.md`](docs/PRD.md) — Ruang lingkup MVP dan *Out of Scope*
  - [`docs/TECH_STACK.md`](docs/TECH_STACK.md) — Stack teknis dan aturan aksesibilitas
  - [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — Struktur paket, alur layar, dan kontrak JSON
  - [`docs/DESIGN.md`](docs/DESIGN.md) — Palet warna kontras tinggi dan tipografi
  - [`docs/TASKS.md`](docs/TASKS.md) — Peta implementasi bertahap (Fase 1–5)

---

## Cara Menjalankan Project

1. Buka folder project ini di **Android Studio** (terbaru, dengan JDK 17+).
2. Tunggu proses **Gradle Sync** selesai.
3. Hubungkan perangkat Android fisik (disarankan untuk menguji mikrofon, getaran, dan **TalkBack**) dengan **USB Debugging** aktif, atau gunakan Android Emulator.
4. Klik **Run (▶)** atau build APK debug lewat terminal:
   ```bash
   ./gradlew assembleDebug
   ```
   *(Di Windows PowerShell gunakan `.\gradlew.bat assembleDebug`)*

---

## Tim Pengembang

**Tim DALANGKU — Universitas Diponegoro, Semarang**
- **Lintang Aulia Nuraini** — Kebudayaan (kurasi wayang, relasi pemilik budaya, konteks materi)
- **Birela Miadeta Purita** — Ekonomi (model bisnis, struktur biaya, pembagian manfaat)
- **Farrelino Arvia Atmajaya** — Produk (alur aplikasi, prototipe teknis, pengujian aksesibilitas)

---

## Catatan Lisensi & Etika Budaya

DALANGKU dirancang dengan prinsip pelibatan masyarakat pemilik budaya (dalang, sanggar, pengrawit, perajin wayang) serta komunitas tunanetra. Seluruh rekaman suara anak bersifat privat secara bawaan dan hanya tersimpan di perangkat pengguna.