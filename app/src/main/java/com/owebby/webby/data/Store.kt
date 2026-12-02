package com.owebby.webby.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.TimeZone
import java.util.UUID

/**
 * Penyimpanan lokal (SharedPreferences + JSON). Semua state dibungkus mutableStateOf
 * supaya UI Compose otomatis ter-update. Tidak ada data yang keluar dari HP.
 */
class Store(context: Context) {

    private val prefs = context.getSharedPreferences("webby", Context.MODE_PRIVATE)

    var profiles by mutableStateOf(loadProfiles())
        private set

    var settings by mutableStateOf(loadSettings())
        private set

    /** profileId -> ("topic:ACTIVITY" -> bintang terbaik 0..3) */
    private var stars by mutableStateOf(loadStars())

    /** profileId -> Pair(hari terakhir main, panjang streak) */
    private var streaks by mutableStateOf(loadStreaks())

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
        saveProfiles(); saveStars(); saveStreaks()
    }

    fun resetProgress(id: String) {
        stars = stars - id
        streaks = streaks - id
        saveStars(); saveStreaks()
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

    /** Simpan hasil; mengembalikan jumlah stiker baru yang terbuka. */
    fun recordResult(profileId: String, topicKey: String, activity: Activity, earned: Int): Int {
        val before = stickersUnlocked(profileId)
        val key = "$topicKey:${activity.name}"
        val mine = stars[profileId].orEmpty()
        if (earned > (mine[key] ?: 0)) {
            stars = stars + (profileId to (mine + (key to earned)))
            saveStars()
        }
        touchStreak(profileId)
        return stickersUnlocked(profileId) - before
    }

    // ---------- Streak harian ----------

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

    // ---------- Pengaturan & batas waktu ----------

    fun updateSettings(s: Settings) {
        settings = s
        prefs.edit()
            .putBoolean("slow", s.slowSpeech)
            .putBoolean("translate", s.showTranslation)
            .putInt("limit", s.dailyLimitMin)
            .apply()
    }

    fun addUsage(ms: Long) {
        val t = today()
        if (usageDay != t) {
            usageDay = t
            usageMs = 0L
        }
        usageMs += ms
    }

    fun persistUsage() {
        prefs.edit().putLong("usage_day", usageDay).putLong("usage_ms", usageMs).apply()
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
                    avatar = o.optString("avatar", "0"),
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

    companion object {
        /** Nomor hari lokal (tanpa java.time supaya aman di Android 7). */
        fun today(): Long {
            val now = System.currentTimeMillis()
            return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
        }
    }
}
