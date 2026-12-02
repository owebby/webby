# Webby — Spec v1

Aplikasi Android belajar bahasa Inggris untuk anak usia **4–12 tahun**.
Maskot: **Webby**, laba-laba ungu yang ramah (penenun "jaring kata").

## Prinsip
- **Offline penuh.** Tanpa server, tanpa akun, tanpa iklan, tanpa internet. Tidak ada data anak yang keluar dari HP.
- **Suara dulu, teks kemudian.** Anak kecil belum lancar membaca → semua kata/perintah dibacakan (TTS bahasa Inggris bawaan Android).
- **Petunjuk dalam Bahasa Indonesia, konten dalam Bahasa Inggris.** Terjemahan bisa dimatikan orang tua.
- **Tidak ada hukuman.** Salah → "Try again!" dan boleh coba lagi; bintang hanya berkurang.
- **UI rapi:** tombol besar, satu tugas per layar, warna konsisten.

## Level (dipilih per profil anak, bisa diubah orang tua)
| Level | Usia | Aktivitas |
|---|---|---|
| 🐣 Little | 4–6 | Kartu Kata, Dengar & Pilih, Cocokkan Kartu |
| 🦊 Explorer | 7–9 | + Tebak Kata, Eja Kata |
| 🦁 Star | 10–12 | + Susun Kalimat, Ucapkan |

## Aktivitas
1. **Kartu Kata (Flashcards)** — gambar emoji besar, kata EN, arti ID, tombol 🔊 dan 🐢 (lambat). Selesai semua kartu = ⭐⭐⭐.
2. **Dengar & Pilih** — Webby mengucapkan kata, anak tap gambar yang benar (3 pilihan untuk Little, 4 untuk lainnya).
3. **Cocokkan Kartu (Memory)** — 6 pasang kartu tertutup: gambar ↔ kata. Kartu dibacakan saat dibuka.
4. **Tebak Kata** — lihat gambar, pilih tulisan kata yang benar dari 4 pilihan.
5. **Eja Kata** — lihat gambar + dengar kata, susun huruf acak menjadi kata.
6. **Susun Kalimat** — dengar kalimat + lihat arti, susun potongan kata menjadi kalimat.
7. **Ucapkan (Say It)** — ucapkan kata/kalimat; dinilai pakai pengenal suara Google di HP (fitur dilewati otomatis kalau HP tidak punya).

Satu ronde = 6–8 soal. Bintang: 0 salah = 3⭐, ≤2 salah = 2⭐, sisanya 1⭐. Disimpan skor terbaik per profil × topik × aktivitas.

## Topik (13)
Animals, Colors, Numbers, Fruits, Food & Drinks, My Body, Family, My Home, School, Clothes, Transport, Actions, Nature — masing-masing 8–12 kata + 5 kalimat.

## Gamifikasi
- **Bintang** per aktivitas, total bintang di beranda.
- **Buku Stiker** — tiap 5 bintang membuka 1 stiker baru (30 stiker).
- **Streak harian** 🔥 — main tiap hari.

## Orang tua (dibalik "gerbang orang tua" = soal perkalian)
- Tambah/ubah/hapus profil anak (maks 4), nama, avatar, level.
- Kecepatan suara (lambat/normal), tampilkan arti Indonesia (on/off).
- Batas waktu main harian (tanpa batas / 15 / 30 / 60 menit). Kalau habis → layar "Webby tidur dulu".
- Reset progres per profil.

## Teknis
- Kotlin + Jetpack Compose (Material 3), single-activity, navigasi berbasis state (tanpa library navigasi).
- Penyimpanan: SharedPreferences + JSON (`org.json`), tanpa database.
- Suara: `android.speech.tts.TextToSpeech` (en-US). Ucapkan: `RecognizerIntent` (bahasa en-US, prefer offline).
- minSdk 24, target/compileSdk 35. Tanpa izin internet, tanpa izin mikrofon (pengenal suara ditangani app Google).
- Build: GitHub Actions → APK debug sebagai artifact.

## v1.1 — Tahap 1–4 (Des 2026)
- **Tahap 1:** ikon topik ilustrasi (13 dari Noisy, `res/drawable-nodpi/topic_*.webp`), avatar emoji hewan, efek suara (`res/raw/sfx_*.wav`, sintetis), animasi pop + konfeti, petunjuk dibacakan Bahasa Indonesia (TTS id-ID kedua; dilewati bila suara tidak ada).
- **Tahap 2:** Peta Petualangan (zig-zag; Little + mode berurutan: buka topik berikutnya setelah 3 bintang), Ulangi Kata (statistik per kata: benar percobaan pertama / salah), misi harian 3 kegiatan → streak.
- **Tahap 3:** topik ABC (huruf + kata awalan, "A is for apple"), Feelings, Greetings, Days & Time, Places, Jobs; 5 cerita/dialog + 3 soal pemahaman.
- **Tahap 4:** laporan per anak di panel orang tua.
- Data baru disimpan di kunci SharedPreferences baru (`words`, `days`); kunci lama tidak diubah → update tanpa uninstall aman.
- Topik baru (ABC, Feelings, Greetings, Days & Time, Places, Jobs) masih memakai ikon Material sampai ada ilustrasi.
