# ARCHITECTURE, SCREEN MAP & DATA CONTRACT — DALANGKU

## 1. Struktur Paket (`com.undip.dalangku`)
- `data/model/` — Data classes (`Episode`, `Scene`, `Choice`, `CulturalMetadata`, `MissionQuestion`, `RecordingItem`, `AccessibilitySettings`)
- `data/repository/` — `ContentRepository` (load & validate JSON + Cultural Gate), `RecordingRepository` (CRUD `.m4a` + `recordings_index.json`), `SettingsRepository` (DataStore)
- `audio/` — `HybridAudioPlayer` (Media3 ExoPlayer + fallback Android TTS `id-ID` + AudioFocus), `VoiceRecorderManager` (MediaRecorder wrapper + max 30s timer), `HapticFeedbackManager`
- `ui/theme/` — Color, Type (Atkinson Hyperlegible), Theme (mendukung textScale dinamis)
- `ui/components/` — `DalangkuTopBar`, `BottomNavBar`, `WaveformVisual`, `PrimaryButton`, `GuardianGateDialog`
- `ui/screens/` — `OpeningScreen`, `HomeScreen`, `StoryListScreen`, `StoryDetailScreen`, `StoryPlayerScreen`, `StoryChoiceScreen`, `StudioScreen`, `RecordingsScreen`, `MissionScreen`, `AccessibilityScreen`

## 2. Screen Map & Navigasi
- `opening` → tombol MULAI → `home` (clear backstack)
- Bottom Nav (tampil di `home`, `story_list`, `studio`, `mission`):
  - `home` ↔ `story_list` ↔ `studio` ↔ `mission`
- Alur Panggung Cerita:
  - `story_list` → pilih episode approved → `story_detail/{episodeId}` → `story_player/{episodeId}/{sceneId}` → (jika adegan punya choices) → `story_choice/{episodeId}/{sceneId}` → `story_player/{episodeId}/{nextSceneId}` → Selesai → `home`
- Alur Studio Dalang:
  - `studio` → tombol "Lihat Hasil Karya" → `recordings` (Putar, Hapus, Ekspor via GuardianGateDialog)
- Alur Aksesibilitas:
  - Tombol ikon Aksesibilitas di header `home` → `accessibility`

## 3. Data Contract: `app/src/main/assets/content/episodes.json`
~~~json
{
  "schema_version": "1.0",
  "episodes": [
    {
      "episode_id": "ep_01_semar",
      "episode_label": "EPISODE 01 · ADAPTASI",
      "title": "Semar & Sahabat",
      "subtitle": "Empati dan kebijaksanaan",
      "summary": "Cerita interaktif tentang empati, pilihan, dan kebijaksanaan. 3 adegan, sekitar 2 menit.",
      "duration_label": "Sekitar 2 menit",
      "content_type": "adaptation",
      "disclaimer": "Ini kisah adaptasi baru untuk anak, bukan pakem tradisi. Fakta budaya dan kisah adaptasi selalu diberi penanda terpisah.",
      "cultural_metadata": {
        "origin": "Tradisi Wayang Kulit Jawa (tokoh Punakawan: Semar)",
        "source": "Adaptasi naskah edukasi anak Tim DALANGKU",
        "license": "CC BY-NC-SA 4.0 (Prototipe Edukasi)",
        "reviewer": "Kurasi Internal Budaya Tim DALANGKU (Agenda Tinjauan Dalang Mitra)",
        "review_status": "approved"
      },
      "start_scene_id": "scene_1",
      "scenes": [
        {
          "scene_id": "scene_1",
          "header_label": "Adegan 1 dari 3",
          "text": "Malam turun pelan di desa. Dari balik rumpun bambu, Semar mendengar suara isak seorang sahabat lama yang sedang kesulitan.",
          "audio_asset": "",
          "duration_sec": 20,
          "learning_goal": "Mengenali situasi empati",
          "choice_prompt": "Semar tahu sahabatnya sedang kesulitan. Apa yang akan ia lakukan?",
          "choices": [
            {
              "id": "a",
              "letter": "A",
              "title": "Dengarkan cerita sahabat",
              "description": "Pahami dahulu persoalannya.",
              "next_scene_id": "scene_3a"
            },
            {
              "id": "b",
              "letter": "B",
              "title": "Tanyakan apa yang terjadi",
              "description": "Cari tahu bantuan yang diperlukan.",
              "next_scene_id": "scene_3b"
            }
          ]
        },
        {
          "scene_id": "scene_3a",
          "header_label": "Adegan 3 dari 3 · Pilihan A",
          "text": "Semar duduk di samping sahabatnya dan mendengarkan dengan sabar. Perlahan sahabatnya bercerita, dan hatinya terasa lebih lega.",
          "audio_asset": "",
          "duration_sec": 20,
          "learning_goal": "Empati melalui mendengarkan",
          "choices": []
        },
        {
          "scene_id": "scene_3b",
          "header_label": "Adegan 3 dari 3 · Pilihan B",
          "text": "Semar bertanya dengan lembut, apa yang terjadi dan bantuan apa yang diperlukan. Sahabatnya menjawab, dan mereka mencari jalan bersama.",
          "audio_asset": "",
          "duration_sec": 20,
          "learning_goal": "Empati melalui komunikasi aktif",
          "choices": []
        }
      ]
    },
    {
      "episode_id": "ep_02_gareng",
      "episode_label": "EPISODE 02 · MENUNGGU TINJAUAN",
      "title": "Gareng & Kejujuran",
      "subtitle": "Menunggu persetujuan dalang peninjau",
      "summary": "Episode ini belum dapat diputar hingga disetujui oleh pemilik budaya.",
      "duration_label": "Segera hadir",
      "content_type": "adaptation",
      "disclaimer": "Materi belum ditinjau.",
      "cultural_metadata": {
        "origin": "Tradisi Wayang Kulit Jawa",
        "source": "Draf Tim DALANGKU",
        "license": "Belum diterbitkan",
        "reviewer": "Menunggu tinjauan sanggar/dalang",
        "review_status": "pending_review"
      },
      "start_scene_id": "",
      "scenes": []
    }
  ]
}
~~~

## 4. Data Contract: `app/src/main/assets/content/missions.json`
Menggunakan file `missions.json` yang sudah disiapkan (berisi 3 pertanyaan berurutan: `q1_gong`, `q2_kendang`, `q3_saron` dengan `review_status: "approved"`).

## 5. Aturan Validasi Cultural Gate
- `ContentRepository` wajib memvalidasi:
  1. `review_status == "approved"` pada episode.
  2. Setiap `next_scene_id` valid dan mengarah ke `scene_id` yang ada di `scenes`.
- Episode dengan `review_status != "approved"` tetap ditampilkan di daftar dengan status terkunci (`enabled = false`, badge status tinjauan, dan penjelasan aksesibel) agar membuktikan bahwa konten tanpa persetujuan tidak dapat diterbitkan/diputar.