package com.owebby.webby.data

enum class Level(val title: String, val ages: String) {
    LITTLE("Little", "4–6 tahun"),
    EXPLORER("Explorer", "7–9 tahun"),
    STAR("Star", "10–12 tahun"),
}

enum class Activity(
    val title: String,
    val hint: String,
    val minLevel: Level,
) {
    FLASHCARDS("Kartu Kata", "Lihat, dengar, dan tirukan", Level.LITTLE),
    LISTEN("Dengar & Pilih", "Dengarkan, lalu ketuk gambarnya", Level.LITTLE),
    MEMORY("Cocokkan Kartu", "Temukan pasangan gambar & kata", Level.LITTLE),
    PICTURE("Tebak Kata", "Pilih tulisan yang benar", Level.EXPLORER),
    SPELL("Eja Kata", "Susun hurufnya", Level.EXPLORER),
    SENTENCE("Susun Kalimat", "Susun kata jadi kalimat", Level.STAR),
    SPEAK("Ucapkan", "Ayo bicara bahasa Inggris", Level.STAR),

    // Dua kegiatan di luar daftar topik (diakses dari beranda):
    STORY("Cerita", "Baca, dengar, lalu jawab", Level.EXPLORER),
    REVIEW("Ulangi Kata", "Latih lagi kata yang sering salah", Level.LITTLE);

    fun availableFor(level: Level) = level.ordinal >= minLevel.ordinal
}

/** Kegiatan yang tampil di halaman topik, sesuai level, isi topik, dan kemampuan HP. */
fun Topic.activitiesFor(level: Level, recognizer: Boolean): List<Activity> =
    Activity.entries.filter { a ->
        a != Activity.STORY && a != Activity.REVIEW && a.availableFor(level) && when {
            isAbc -> a == Activity.FLASHCARDS || a == Activity.LISTEN
            a == Activity.SPELL -> spellable(10).size >= 3
            a == Activity.SENTENCE -> sentences.isNotEmpty()
            a == Activity.SPEAK -> recognizer
            else -> true
        }
    }

data class Profile(
    val id: String,
    val name: String,
    val avatar: String,
    val level: Level,
)

data class Settings(
    val slowSpeech: Boolean = false,
    val showTranslation: Boolean = true,
    /** 0 = tanpa batas. */
    val dailyLimitMin: Int = 0,
    /** Efek suara benar/salah/bintang. */
    val sfx: Boolean = true,
    /** Petunjuk dibacakan dalam Bahasa Indonesia (butuh suara Indonesia di HP). */
    val voiceHints: Boolean = true,
    /** Level Little: topik terbuka berurutan di Peta Petualangan. */
    val sequential: Boolean = true,
)

/** Misi harian: jumlah kegiatan selesai per hari (±5 menit). Streak dihitung dari misi. */
const val MISSION_TARGET = 3

/** 0 salah = 3 bintang, ≤2 salah = 2 bintang, lainnya 1 bintang. */
fun starsFor(mistakes: Int): Int = when {
    mistakes <= 0 -> 3
    mistakes <= 2 -> 2
    else -> 1
}
