# DESIGN SYSTEM — DALANGKU (High-Contrast Wayang Theme)

## 1. Palet Warna (Diambil dari Prototipe Resmi)
- `NavyPrimary`: `#14212F` (Latar Opening, Header Beranda, Waveform container)
- `NavySurface`: `#1F3146` (Tombol ikon di atas Navy)
- `IvoryBg`: `#F6F0E4` (Latar utama halaman konten)
- `CardWhite`: `#FFFFFF` (Permukaan kartu konten)
- `BorderLine`: `#E2D8C3` (Garis tipis kartu & divider)
- `OchreAccent`: `#9A5B14` (CTA utama, Pilihan A, Tombol Play besar)
- `TealAccent`: `#0F6B66` (CTA sekunder, Pilihan B, Tab aktif, Simpan)
- `GoldHighlight`: `#E0A94A` (Tombol MULAI, aksen waveform, fokus ring)
- `InkText`: `#1B1712` (Teks utama di atas terang — kontras tinggi)
- `MutedText`: `#4A4236` (Teks sekunder di atas terang — jangan lebih pudar dari ini!)
- `InfoSurface`: `#EAF2EF` dengan teks `#0B4F4B` (Kotak catatan/umpan balik)
- `PillSurface`: `#F0E2C4` dengan teks `#9A5B14` (Badge status)
- `DangerRed`: `#9B2C2C` (Tombol Hapus) dan `#B3261E` (Tombol Rekam aktif)

## 2. Tipografi & Skalabilitas
- **Font Family:** `Atkinson Hyperlegible` (Regular 400 & Bold 700), dibundel di `res/font/`.
- **Ukuran Minimal (Normal 1.0x):**
  - Display / Hero Title: `28sp` Bold
  - Screen Title (TopBar): `20sp` Bold
  - Card Title / CTA Button: `18sp` Bold
  - Body / Narasi Cerita: `18sp` Regular (lineHeight `27sp`)
  - Subtitle / Note: `14sp` Regular (TIDAK BOLEH di bawah `13sp`, termasuk badge/pill minimal `12sp` Bold)
- Jika `Mode Teks Besar` aktif di Pengaturan Aksesibilitas, kalikan skala teks tema dengan `1.25f` dan pastikan layout tetap scrollable tanpa teks terpotong.

## 3. Aturan Aksesibilitas Visual (Perbaikan dari Prototipe HTML)
- **Target Sentuh:** Minimal `48dp × 48dp` untuk semua tombol ikon & tab navigasi; minimal `56dp` tinggi untuk tombol CTA; minimal `88dp` tinggi untuk kartu menu & kartu pilihan cerita.
- **State Pilihan Aktif vs Tidak Aktif:** JANGAN gunakan `alpha = 0.55f` pada kartu pilihan yang tidak dipilih (menurunkan kontras low vision). Gunakan border tebal `3dp` warna `GoldHighlight` + ikon centang pada pilihan aktif, sedangkan pilihan tidak aktif tetap penuh kontras dengan border tipis.
- **Aset Visual:** Ekstrak ilustrasi Semar (`img_semar.webp`) dan logo Gunungan (`ic_gunungan.webp`) dari string base64 yang ada di file referensi `DALANGKU UI.html`.