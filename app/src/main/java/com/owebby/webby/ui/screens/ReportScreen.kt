package com.owebby.webby.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Content
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Store
import com.owebby.webby.data.activitiesFor
import com.owebby.webby.ui.components.Avatar
import com.owebby.webby.ui.components.Pic
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.components.TopicArt
import com.owebby.webby.ui.theme.W

private val DAY_NAMES = listOf("Kam", "Jum", "Sab", "Min", "Sen", "Sel", "Rab") // hari ke-0 = Kamis 1 Jan 1970

/** Tahap 4: laporan belajar per anak untuk orang tua. Semua data lokal di HP. */
@Composable
fun ReportScreen(store: Store, profile: Profile, speaker: Speaker, recognizer: Boolean, onBack: () -> Unit) {
    val pid = profile.id
    val week = store.lastWeek(pid)
    val weekMin = week.sumOf { it.second.ms } / 60_000
    val weekActs = week.sumOf { it.second.activities }
    val weak = store.weakWords(pid, 8)

    Column(Modifier.fillMaxSize()) {
        TopBar("Laporan ${profile.name}", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(profile, 52.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(profile.name, style = MaterialTheme.typography.titleLarge)
                    Text("Level ${profile.level.title} · ${profile.level.ages}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(16.dp))

            // Ringkasan
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("$weekMin", "menit\nminggu ini", Modifier.weight(1f))
                Stat("$weekActs", "kegiatan\nminggu ini", Modifier.weight(1f))
                Stat("${store.streak(pid)}", "hari\nstreak", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${store.masteredCount(pid)}", "kata\ndikuasai", Modifier.weight(1f))
                Stat("${store.seenCount(pid)}", "kata\npernah dilatih", Modifier.weight(1f))
                Stat("${store.totalStars(pid)}", "bintang\ntotal", Modifier.weight(1f))
            }

            Section("Menit belajar 7 hari terakhir")
            Card {
                val maxMs = (week.maxOf { it.second.ms }).coerceAtLeast(60_000L)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    week.forEachIndexed { i, (day, log) ->
                        val min = log.ms / 60_000
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text("$min", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = W.Sub)
                            Spacer(Modifier.height(2.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight((log.ms.toFloat() / maxMs * 0.78f).coerceAtLeast(0.02f))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (i == week.lastIndex) W.Purple else W.Purple.copy(alpha = 0.45f))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (i == week.lastIndex) "Ini" else DAY_NAMES[(day % 7).toInt()],
                                fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = W.Sub,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Menit dihitung saat aplikasi terbuka dengan profil ini. Data mulai tercatat sejak versi ini.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Section("Sering salah · perlu dilatih")
            Card {
                if (weak.isEmpty()) {
                    Text("Belum ada. Kata yang sering salah akan muncul di sini.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    weak.forEachIndexed { i, (w, st) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { speaker.speak(w.en) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Pic(w, 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(w.en, style = MaterialTheme.typography.titleMedium)
                                Text(w.id, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text("salah ${st.wrong}×", color = W.Red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        if (i < weak.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(W.Line))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Ketuk kata untuk mendengar. Anak bisa melatihnya lewat \"Ulangi Kata\" di beranda.", style = MaterialTheme.typography.bodySmall)
                }
            }

            Section("Progres topik")
            Card {
                Content.topics.forEach { t ->
                    val got = store.topicStars(pid, t.key)
                    val max = t.activitiesFor(profile.level, recognizer).size * 3
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TopicArt(t.key, 30.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(t.en, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(96.dp), maxLines = 1)
                        Box(
                            Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(W.Line)
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(if (max == 0) 0f else (got.toFloat() / max).coerceIn(0f, 1f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(W.Green)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("$got/$max", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = W.Sub, modifier = Modifier.width(40.dp))
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(W.Card)
            .border(1.dp, W.Line, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = W.Purple)
        Text(label, fontSize = 12.sp, color = W.Sub, lineHeight = 15.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = W.Sub,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(W.Card)
            .border(1.dp, W.Line, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) { content() }
}
