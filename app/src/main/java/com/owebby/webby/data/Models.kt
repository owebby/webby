package com.owebby.webby.data

enum class Level(val emoji: String, val title: String, val ages: String) {
    LITTLE("🐣", "Little", "4–6 tahun"),
    EXPLORER("🦊", "Explorer", "7–9 tahun"),
    STAR("🦁", "Star", "10–12 tahun"),
}

enum class Activity(
    val emoji: String,
    val title: String,
    val hint: String,
    val minLevel: Level,
) {
    FLASHCARDS("🃏", "Kartu Kata", "Lihat, dengar, dan tirukan", Level.LITTLE),
    LISTEN("👂", "Dengar & Pilih", "Dengarkan, lalu ketuk gambarnya", Level.LITTLE),
    MEMORY("🧩", "Cocokkan Kartu", "Temukan pasangan gambar & kata", Level.LITTLE),
    PICTURE("🔤", "Tebak Kata", "Pilih tulisan yang benar", Level.EXPLORER),
    SPELL("✏️", "Eja Kata", "Susun hurufnya", Level.EXPLORER),
    SENTENCE("🧱", "Susun Kalimat", "Susun kata jadi kalimat", Level.STAR),
    SPEAK("🎤", "Ucapkan", "Ayo bicara bahasa Inggris", Level.STAR);

    fun availableFor(level: Level) = level.ordinal >= minLevel.ordinal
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
)

/** 0 salah = 3 bintang, ≤2 salah = 2 bintang, lainnya 1 bintang. */
fun starsFor(mistakes: Int): Int = when {
    mistakes <= 0 -> 3
    mistakes <= 2 -> 2
    else -> 1
}
