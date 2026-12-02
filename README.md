# 🕷️ Webby — belajar bahasa Inggris untuk anak

Aplikasi Android untuk anak **4–12 tahun** belajar kosakata dan kalimat bahasa Inggris
bersama **Webby**, laba-laba ungu yang ramah.

- **Offline penuh** — tanpa internet, tanpa akun, tanpa iklan. Data anak tidak keluar dari HP.
- **Dibacakan** — semua kata & kalimat diucapkan dengan suara bahasa Inggris bawaan Android (🔊 normal, 🐢 lambat).
- **3 level**: 🐣 Little (4–6), 🦊 Explorer (7–9), 🦁 Star (10–12).
- **13 topik**, ±150 kata + 65 kalimat: Animals, Colors, Numbers, Fruits, Food & Drinks, My Body, Family, My Home, School, Clothes, Transport, Actions, Nature.

## Kegiatan

| Kegiatan | Level | Isi |
|---|---|---|
| 🃏 Kartu Kata | semua | gambar + kata + arti, dibacakan |
| 👂 Dengar & Pilih | semua | dengar kata, ketuk gambarnya |
| 🧩 Cocokkan Kartu | semua | memory: pasangkan gambar dengan kata |
| 🔤 Tebak Kata | Explorer+ | lihat gambar, pilih tulisannya |
| ✏️ Eja Kata | Explorer+ | susun huruf acak |
| 🧱 Susun Kalimat | Star | susun potongan kata jadi kalimat |
| 🎤 Ucapkan | Star | latihan bicara (pakai pengenal suara Google di HP) |

Hadiah: ⭐ bintang per kegiatan, 🔥 streak harian, dan 📒 buku stiker (1 stiker tiap 5 bintang).

## Untuk orang tua

Tombol 🔒 → jawab soal perkalian → **Panel orang tua**:
profil anak (maks 4), level, suara lambat, arti Indonesia on/off,
**batas waktu main harian** (15/30/60 menit), dan reset progres.

## Unduh APK

Setiap push ke `main` dibuild otomatis oleh GitHub Actions:
**Actions → Build APK → run terbaru → Artifacts → `webby-apk-N`** (zip berisi `webby-N.apk`).

> Kalau kata tidak terdengar: buka *Pengaturan HP → Text-to-speech* dan pasang suara **English (US)**,
> atau ketuk tombol **Pasang suara** di beranda Webby.

## Teknis

Kotlin + Jetpack Compose (Material 3), minSdk 24, targetSdk 35. Tanpa database (SharedPreferences + JSON).

```
app/src/main/java/com/owebby/webby/
├── MainActivity.kt        # activity tunggal + penghitung waktu main
├── WebbyApp.kt            # navigasi (tumpukan layar)
├── audio/Speaker.kt       # TextToSpeech en-US
├── data/Content.kt        # SEMUA materi: topik, kata, kalimat, stiker  ← tambah materi di sini
├── data/Models.kt         # Level, Activity, Profile, Settings
├── data/Store.kt          # progres, bintang, streak, pengaturan
└── ui/
    ├── components/        # maskot Webby, tombol, kartu
    ├── games/             # 7 kegiatan belajar
    └── screens/           # profil, beranda, topik, hasil, stiker, orang tua
```

Spesifikasi lengkap: [`docs/SPEC.md`](docs/SPEC.md).

**Catatan signing:** `app/debug.keystore` sengaja ada di repo supaya APK dari CI bisa di-update tanpa uninstall.
Kunci ini **bukan** untuk Play Store — sebelum rilis ke Play Store buat kunci rilis sendiri dan simpan di GitHub Secrets.
