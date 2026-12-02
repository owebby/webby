package com.owebby.webby.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.TimeZone
import java.util.UUID

/** Catatan satu hari untuk satu anak. */
data class DayLog(val ms: Long = 0L, val activities: Int = 0)

/** Statistik satu kata: berapa kali benar di percobaan pertama dan berapa kali salah. */
data class WordStat(val right: Int = 0, val wrong: Int = 0) {
    val mastered: Boolean get() = right >= 2 && right >= wrong * 2
    val weakScore: Int get() = wrong * 2 - right
}

/**
 * Penyimpanan lokal (SharedPreferences + JSON). Semua state dibungkus mutableStateOf
 * supaya UI Compose otomatis ter-update. Tidak ada data yang keluar dari HP.
 *
 * KOMPATIBILITAS UPDATE: kunci lama ("profiles", "stars", "streaks", "usage_*", pengaturan)
 * tidak diubah formatnya; data baru disimpan di kunci baru ("words", "days").
 */
class Store(context: Context) {

    private val prefs = context.getSharedPreferences("webby", Context.MODE_PRIVATE)

    var profiles by mutableStateOf(loadProfiles())
        private set

    var settings by mutableStateOf(loadSettings())
        private set

    /** profileId -> ("topic:ACTIVITY" -> bintang terbaik 0..3) */
    private var stars by mutableStateOf(loadStars())

    /** profileId -> Pair(hari terakhir misi selesai, panjang streak) */
    private var streaks by mutableStateOf(loadStreaks())

    /** profileId -> (Word.key -> WordStat) */
    private var words by mutableStateOf(loadWords())

    /** profileId -> (nomor hari -> DayLog) */
    private var days by mutableStateOf(loadDays())

    /** Anak yang sedang bermain (untuk mencatat menit belajar per anak). */
    var activeProfileId: String? = null

    var usageMs by mutableStateOf(0L)
        private set
    private var usageDay = prefs.getLong("usage_day", -1L)

    init {
        usageMs = if (usageDay == today()) prefs.getLong("usage_ms", 0L) else 0L
    }

    // ---------- Profil ----------

    fun addProfile(name: String, avatar: String, level: Level): Profile {
        val p = Profile(UUID.randomUUID().toString(), name.trim(), avatar, level)
        profiles = profiles + p
        saveProfiles()
        return p
    }

    fun updateProfile(p: Profile) {
        profiles = profiles.map { if (it.id == p.id) p.copy(name = p.name.trim()) else it }
        saveProfiles()
    }

    fun deleteProfile(id: String) {
        profiles = profiles.filterNot { it.id == id }
        stars = stars - id
        streaks = streaks - id
        words = words - id
        days = days - id
        saveProfiles(); saveStars(); saveStreaks(); saveWords(); saveDays()
    }

    fun resetProgress(id: String) {
        stars = stars - id
        streaks = streaks - id
        words = words - id
        days = days - id
        saveStars(); saveStreaks(); saveWords(); saveDays()
    }

    fun profile(id: String?): Profile? = profiles.firstOrNull { it.id == id }

    // ---------- Bintang ----------

    fun bestStars(profileId: String, topicKey: String, activity: Activity): Int =
        stars[profileId]?.get("$topicKey:${activity.name}") ?: 0

    fun topicStars(profileId: String, topicKey: String): Int =
        stars[profileId]?.filterKeys { it.startsWith("$topicKey:") }?.values?.sum() ?: 0

    fun totalStars(profileId: String): Int = stars[profileId]?.values?.sum() ?: 0

    fun stickersUnlocked(profileId: String): Int =
        (totalStars(profileId) / Content.STARS_PER_STICKER).coerceAtMost(Content.STICKER_COUNT)

    /** Simpan hasil kegiatan; mengembalikan jumlah stiker baru yang terbuka. */
    fun recordResult(profileId: String, topicKey: String, activity: Activity, earned: Int): Int {
        val before = stickersUnlocked(profileId)
        val key = "$topicKey:${activity.name}"
        val mine = stars[profileId].orEmpty()
        if (earned > (mine[key] ?: 0)) {
            stars = stars + (profileId to (mine + (key to earned)))
            saveStars()
        }
        // Misi harian: hitung kegiatan selesai; streak bertambah saat misi tercapai.
        val t = today()
        val log = dayLog(profileId, t)
        val next = log.copy(activities = log.activities + 1)
        putDay(profileId, t, next)
        saveDays()
        if (next.activities == MISSION_TARGET) touchStreak(profileId)
        return stickersUnlocked(profileId) - before
    }

    // ---------- Misi & streak ----------

    fun missionToday(profileId: String): Int = dayLog(profileId, today()).activities

    fun streak(profileId: String): Int {
        val (last, count) = streaks[profileId] ?: return 0
        return if (today() - last <= 1) count else 0
    }

    private fun touchStreak(profileId: String) {
        val t = today()
        val (last, count) = streaks[profileId] ?: (-10L to 0)
        val next = when (t - last) {
            0L -> count
            1L -> count + 1
            else -> 1
        }
        streaks = streaks + (profileId to (t to next))
        saveStreaks()
    }

    // ---------- Statistik kata (untuk Ulangi Kata & laporan) ----------

    fun recordWord(profileId: String, word: Word, correctFirstTry: Boolean) {
        val mine = words[profileId].orEmpty()
        val st = mine[word.key] ?: WordStat()
        val upd = if (correctFirstTry) st.copy(right = st.right + 1) else st.copy(wrong = st.wrong + 1)
        words = words + (profileId to (mine + (word.key to upd)))
        saveWords()
    }

    /** Kata yang paling perlu diulang (paling sering salah dibanding benar). */
    fun weakWords(profileId: String, limit: Int = 8): List<Pair<Word, WordStat>> =
        words[profileId].orEmpty().entries
            .filter { it.value.wrong > 0 && it.value.weakScore > 0 }
            .sortedByDescending { it.value.weakScore }
            .mapNotNull { e -> Content.wordByKey(e.key)?.let { it to e.value } }
            .take(limit)

    fun masteredCount(profileId: String): Int = words[profileId].orEmpty().values.count { it.mastered }
    fun seenCount(profileId: String): Int = words[profileId].orEmpty().size

    // ---------- Log harian (menit & kegiatan) ----------

    fun dayLog(profileId: String, day: Long): DayLog = days[profileId]?.get(day) ?: DayLog()

    /** 7 hari terakhir, dari yang paling lama ke hari ini. */
    fun lastWeek(profileId: String): List<Pair<Long, DayLog>> {
        val t = today()
        return (6 downTo 0).map { back -> (t - back) to dayLog(profileId, t - back) }
    }

    private fun putDay(profileId: String, day: Long, log: DayLog) {
        // simpan 30 hari terakhir saja
        val mine = days[profileId].orEmpty().filterKeys { day - it < 30 }
        days = days + (profileId to (mine + (day to log)))
    }

    // ---------- Pengaturan & batas waktu ----------

    fun updateSettings(s: Settings) {
        settings = s
        prefs.edit()
            .putBoolean("slow", s.slowSpeech)
            .putBoolean("translate", s.showTranslation)
            .putInt("limit", s.dailyLimitMin)
            .putBoolean("sfx", s.sfx)
            .putBoolean("voice_hints", s.voiceHints)
            .putBoolean("sequential", s.sequential)
            .apply()
    }

    fun addUsage(ms: Long) {
        val t = today()
        if (usageDay != t) {
            usageDay = t
            usageMs = 0L
        }
        usageMs += ms
        activeProfileId?.let { pid ->
            val log = dayLog(pid, t)
            putDay(pid, t, log.copy(ms = log.ms + ms))
        }
    }

    fun persistUsage() {
        prefs.edit().putLong("usage_day", usageDay).putLong("usage_ms", usageMs).apply()
        saveDays()
    }

    val isOverLimit: Boolean
        get() = settings.dailyLimitMin > 0 && usageMs >= settings.dailyLimitMin * 60_000L

    // ---------- Load / save ----------

    private fun loadProfiles(): List<Profile> {
        val raw = prefs.getString("profiles", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Profile(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    avatar = o.optString("avatar", Content.avatars.first()),
                    level = runCatching { Level.valueOf(o.getString("level")) }.getOrDefault(Level.LITTLE),
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun saveProfiles() {
        val arr = JSONArray()
        profiles.forEach {
            arr.put(
                JSONObject().put("id", it.id).put("name", it.name)
                    .put("avatar", it.avatar).put("level", it.level.name)
            )
        }
        prefs.edit().putString("profiles", arr.toString()).apply()
    }

    private fun loadSettings() = Settings(
        slowSpeech = prefs.getBoolean("slow", false),
        showTranslation = prefs.getBoolean("translate", true),
        dailyLimitMin = prefs.getInt("limit", 0),
        sfx = prefs.getBoolean("sfx", true),
        voiceHints = prefs.getBoolean("voice_hints", true),
        sequential = prefs.getBoolean("sequential", true),
    )

    private fun loadStars(): Map<String, Map<String, Int>> {
        val raw = prefs.getString("stars", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().associateWith { pid ->
                val inner = o.getJSONObject(pid)
                inner.keys().asSequence().associateWith { inner.getInt(it) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveStars() {
        val o = JSONObject()
        stars.forEach { (pid, m) ->
            val inner = JSONObject()
            m.forEach { (k, v) -> inner.put(k, v) }
            o.put(pid, inner)
        }
        prefs.edit().putString("stars", o.toString()).apply()
    }

    private fun loadStreaks(): Map<String, Pair<Long, Int>> {
        val raw = prefs.getString("streaks", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().associateWith { pid ->
                val v = o.getJSONObject(pid)
                v.getLong("day") to v.getInt("count")
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveStreaks() {
        val o = JSONObject()
        streaks.forEach { (pid, v) -> o.put(pid, JSONObject().put("day", v.first).put("count", v.second)) }
        prefs.edit().putString("streaks", o.toString()).apply()
    }

    /** Format: {pid: {wordKey: [right, wrong]}} */
    private fun loadWords(): Map<String, Map<String, WordStat>> {
        val raw = prefs.getString("words", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().associateWith { pid ->
                val inner = o.getJSONObject(pid)
                inner.keys().asSequence().associateWith { k ->
                    val a = inner.getJSONArray(k)
                    WordStat(a.getInt(0), a.getInt(1))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveWords() {
        val o = JSONObject()
        words.forEach { (pid, m) ->
            val inner = JSONObject()
            m.forEach { (k, st) -> inner.put(k, JSONArray().put(st.right).put(st.wrong)) }
            o.put(pid, inner)
        }
        prefs.edit().putString("words", o.toString()).apply()
    }

    /** Format: {pid: {day: [ms, activities]}} */
    private fun loadDays(): Map<String, Map<Long, DayLog>> {
        val raw = prefs.getString("days", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            o.keys().asSequence().associateWith { pid ->
                val inner = o.getJSONObject(pid)
                inner.keys().asSequence().associate { d ->
                    val a = inner.getJSONArray(d)
                    d.toLong() to DayLog(a.getLong(0), a.getInt(1))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveDays() {
        val o = JSONObject()
        days.forEach { (pid, m) ->
            val inner = JSONObject()
            m.forEach { (d, log) -> inner.put(d.toString(), JSONArray().put(log.ms).put(log.activities)) }
            o.put(pid, inner)
        }
        prefs.edit().putString("days", o.toString()).apply()
    }

    companion object {
        /** Nomor hari lokal (tanpa java.time supaya aman di Android 7). */
        fun today(): Long {
            val now = System.currentTimeMillis()
            return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
        }
    }
}
