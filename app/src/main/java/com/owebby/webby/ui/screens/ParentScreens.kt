package com.owebby.webby.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Store
import com.owebby.webby.ui.components.Avatar
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.Mascot
import com.owebby.webby.ui.components.Mood
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.theme.W
import kotlin.random.Random

// ---------------------------------------------------------------------
// Gerbang orang tua: soal perkalian, dijawab lewat keypad
// ---------------------------------------------------------------------
@Composable
fun ParentGateScreen(onPass: () -> Unit, onBack: () -> Unit) {
    val a = remember { Random.nextInt(6, 10) }
    val b = remember { Random.nextInt(6, 10) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Khusus orang tua", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Text("Jawab untuk melanjutkan", style = MaterialTheme.typography.bodyLarge, color = W.Sub)
            Spacer(Modifier.height(8.dp))
            Text("$a × $b = ?", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (wrong) W.RedSoft else W.Card)
                    .border(2.dp, if (wrong) W.Red else W.Line, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(input.ifEmpty { " " }, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink)
            }
            Spacer(Modifier.height(16.dp))
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "DEL", "0", "OK")
            keys.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { k ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (k == "OK") W.Purple else W.Card)
                                .clickable {
                                    wrong = false
                                    when (k) {
                                        "DEL" -> input = input.dropLast(1)
                                        "OK" -> if (input.toIntOrNull() == a * b) onPass() else {
                                            wrong = true; input = ""
                                        }
                                        else -> if (input.length < 3) input += k
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (k == "DEL") {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, "Hapus", tint = W.Ink)
                            } else {
                                Text(
                                    k, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                                    color = if (k == "OK") androidx.compose.ui.graphics.Color.White else W.Ink,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------
// Panel orang tua
// ---------------------------------------------------------------------
@Composable
fun ParentScreen(
    store: Store,
    indonesianVoice: Boolean,
    onEditProfile: (Profile?) -> Unit,
    onReport: (Profile) -> Unit,
    onBack: () -> Unit,
) {
    val s = store.settings
    var resetTarget by remember { mutableStateOf<Profile?>(null) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Panel orang tua", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Section("Profil anak")
            store.profiles.forEach { p ->
                Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${p.level.title} · ${store.totalStars(p.id)} bintang · streak ${store.streak(p.id)} hari",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        SmallLink("Laporan") { onReport(p) }
                        SmallLink("Ubah") { onEditProfile(p) }
                        SmallLink("Reset", W.Red) { resetTarget = p }
                    }
                    if (resetTarget?.id == p.id) {
                        Spacer(Modifier.height(10.dp))
                        Text("Hapus semua bintang & streak ${p.name}?", color = W.Red)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BigButton("Batal", { resetTarget = null }, Modifier.weight(1f), color = W.Bg, textColor = W.Ink)
                            BigButton("Reset", { store.resetProgress(p.id); resetTarget = null }, Modifier.weight(1f), color = W.Red)
                        }
                    }
                }
            }
            if (store.profiles.size < 4) {
                BigButton("+ Tambah profil", { onEditProfile(null) }, Modifier.fillMaxWidth(), color = W.Card, textColor = W.Purple)
            }

            Section("Suara & bahasa")
            Card {
                ToggleRow(
                    "Suara lebih lambat",
                    "Cocok untuk anak yang baru mulai",
                    s.slowSpeech,
                ) { store.updateSettings(s.copy(slowSpeech = it)) }
                Spacer(Modifier.height(12.dp))
                ToggleRow(
                    "Tampilkan arti Indonesia",
                    "Matikan kalau anak sudah lebih mahir",
                    s.showTranslation,
                ) { store.updateSettings(s.copy(showTranslation = it)) }
                Spacer(Modifier.height(12.dp))
                ToggleRow(
                    "Bacakan petunjuk (Bahasa Indonesia)",
                    if (indonesianVoice) "Untuk anak yang belum lancar membaca"
                    else "Suara Indonesia belum terpasang di HP: Pengaturan > Text-to-speech",
                    s.voiceHints,
                ) { store.updateSettings(s.copy(voiceHints = it)) }
                Spacer(Modifier.height(12.dp))
                ToggleRow(
                    "Efek suara",
                    "Bunyi saat jawaban benar, salah, dan dapat bintang",
                    s.sfx,
                ) { store.updateSettings(s.copy(sfx = it)) }
            }

            Section("Peta Petualangan")
            Card {
                ToggleRow(
                    "Topik terbuka berurutan",
                    "Khusus level Little: topik berikutnya terbuka setelah 3 bintang",
                    s.sequential,
                ) { store.updateSettings(s.copy(sequential = it)) }
            }

            Section("Batas waktu main per hari")
            Card {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 15, 30, 60).forEach { m ->
                        val sel = s.dailyLimitMin == m
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) W.Purple else W.Bg)
                                .clickable { store.updateSettings(s.copy(dailyLimitMin = m)) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (m == 0) "Bebas" else "$m mnt",
                                color = if (sel) androidx.compose.ui.graphics.Color.White else W.Ink,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Terpakai hari ini: ${store.usageMs / 60_000} menit",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Section("Tentang Webby")
            Card {
                Text(
                    "Webby bekerja sepenuhnya offline: tanpa iklan, tanpa akun, dan tidak mengirim data anak ke mana pun. " +
                        "Kegiatan Ucapkan memakai pengenal suara Google yang ada di HP. " +
                        "Laporan belajar tersimpan di HP ini saja.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(32.dp))
        }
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
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(W.Card)
            .border(1.dp, W.Line, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) { content() }
}

@Composable
private fun SmallLink(text: String, color: androidx.compose.ui.graphics.Color = W.Purple, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@Composable
private fun ToggleRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = W.Purple),
        )
    }
}

// ---------------------------------------------------------------------
// Waktu main habis
// ---------------------------------------------------------------------
@Composable
fun SleepScreen(onParent: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Mascot(170.dp, Mood.SLEEPY)
        Spacer(Modifier.height(16.dp))
        Text("Webby tidur dulu", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Waktu bermain hari ini sudah habis.\nSampai jumpa besok, ya!",
            style = MaterialTheme.typography.bodyLarge,
            color = W.Sub,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        BigButton("Orang tua", onParent, color = W.Card, textColor = W.Ink, icon = Icons.Rounded.Lock)
    }
}
