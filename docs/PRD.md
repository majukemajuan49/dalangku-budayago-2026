# PRD — DALANGKU (Android MVP Demo)

## 1. Tujuan Produk
Aplikasi Android native pembelajaran wayang kulit Jawa berbasis audio interaktif untuk anak tunanetra dan low vision (usia 7–12 tahun). Anak berperan sebagai dalang: mendengarkan lakon bercabang, mengenali bunyi gamelan, dan merekam karya suaranya sendiri secara luring (offline-first).

## 2. Pengguna & Mode Pemakaian
- **Pengguna utama:** Anak tunanetra total (pengguna TalkBack) dan low vision (butuh kontras tinggi & teks besar).
- **Pendamping:** Guru SLB / orang tua (membantu ekspor karya dan membaca panduan singkat).

## 3. Fitur Inti MVP (In Scope)
1. **Halaman Pembuka (Opening):** Ilustrasi Semar, judul DALANGKU, tagline, dan 1 tombol besar "MULAI".
2. **Beranda (Home):** Sapaan "Sugeng rawuh!", tombol baca petunjuk halaman, 3 kartu menu besar (Panggung Cerita, Studio Dalang, Misi Budaya), tombol Pengaturan Aksesibilitas di header, dan Bottom Navigation (Beranda, Cerita, Studio, Misi).
3. **Panggung Cerita (JSON-Driven + Cultural Gate):**
   - Daftar episode dibaca dari `assets/content/episodes.json`.
   - **Cultural Gate:** Hanya episode dengan `review_status == "approved"` yang dapat diputar. Episode dengan status `"pending_review"` tampil terkunci dengan alasan status tinjauan.
   - **Detail Cerita:** Menampilkan penanda jenis materi (`KISAH ADAPTASI` vs `FAKTA BUDAYA`), durasi, catatan pembeda adaptasi vs pakem, kotak metadata sumber/izin/peninjau, dan tombol "Mulai Mendengar".
   - **Pemutar Adegan (Player):** Episode 1 "Semar & Sahabat" (Adegan 1 → Pilihan A/B → Adegan 3A atau 3B). Fitur: Play/Pause, Ulangi Adegan, Ulangi Instruksi, progress bar, teks narasi besar, tombol lanjut ("Pilih tindakan" / "Selesai").
   - **Pilihan Cerita (Choice):** 2 kartu besar Pilihan A & B dengan umpan balik suara + getar opsional + konfirmasi tombol "Lanjutkan".
4. **Studio Dalang & Hasil Karya (Local Storage Permanen):**
   - Rekam audio asli via mikrofon maks 30 detik (format `.m4a` di internal private storage).
   - Tangani penolakan izin mikrofon secara ramah tanpa crash (tampilkan pesan jelas + arahkan ke izin).
   - Putar pratinjau, Hapus, dan Simpan (meminta judul opsional / default otomatis mis. "Rekaman Dalang 1").
   - **Daftar Hasil Karya:** Bisa diakses dari layar Studio Dalang; menampilkan daftar rekaman tersimpan untuk diputar ulang, dihapus permanen (file fisik terhapus), atau diekspor via Android Share Sheet setelah melewati **Dialog Konfirmasi Wali**.
5. **Misi Budaya (3 Soal Gamelan):**
   - 3 pertanyaan berurutan dari `assets/content/missions.json`: Gong, Kendang, dan Saron.
   - Indikator progres jelas ("Pertanyaan 1 dari 3").
   - Tombol "Putar bunyi", 3 pilihan jawaban besar (A, B, C), umpan balik penjelasan instan (dibacakan & ditampilkan), getar opsional, dan ringkasan skor di akhir.
6. **Pengaturan Aksesibilitas:**
   - Toggle Instruksi Suara Otomatis (On/Off).
   - Toggle Isyarat Getar (On/Off).
   - Kecepatan Narasi (Pelan `0.8x`, Normal `1.0x`, Cepat `1.2x`).
   - Ukuran Teks (Normal `1.0x`, Besar `1.25x`).
   - Bagian singkat "Panduan Pendamping" (dialog/kartu ringkas).

## 4. Out of Scope (DILARANG DIBUAT)
- Login, registrasi, profil/akun anak, atau pengumpulan data pribadi.
- Koneksi internet, API server, cloud storage, unggah otomatis, atau analytics.
- AI generatif atau biometrik suara.
- Visualisasi audio FFT real-time yang berat.
- Library Dependency Injection (Hilt/Dagger) atau database SQL (Room).