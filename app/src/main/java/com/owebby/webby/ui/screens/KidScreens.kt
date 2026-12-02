package com.owebby.webby.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Activity
import com.owebby.webby.data.Content
import com.owebby.webby.data.Level
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Store
import com.owebby.webby.data.Topic
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.Chip
import com.owebby.webby.ui.components.Mascot
import com.owebby.webby.ui.components.Mood
import com.owebby.webby.ui.components.RoundIconButton
import com.owebby.webby.ui.components.StarRow
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.theme.W
import kotlinx.coroutines.delay

// ---------------------------------------------------------------------
// Pilih profil anak
// ---------------------------------------------------------------------
@Composable
fun ProfilesScreen(
    store: Store,
    onPick: (Profile) -> Unit,
    onAdd: () -> Unit,
    onParent: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            RoundIconButton("🔒", onParent, size = 44.dp)
        }
        Mascot(140.dp)
        Text("Webby", style = MaterialTheme.typography.headlineLarge, color = W.Purple)
        Text("Siapa yang mau belajar hari ini?", style = MaterialTheme.typography.bodyLarge, color = W.Sub)
        Spacer(Modifier.height(24.dp))
        store.profiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { p ->
                    Column(
                        Modifier
                            .weight(1f)
                            .shadow(3.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(W.Card)
                            .clickable { onPick(p) }
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(p.avatar, fontSize = 54.sp)
                        Text(p.name, style = MaterialTheme.typography.titleLarge)
                        Text("${p.level.emoji} ${p.level.title}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Chip("⭐ ${store.totalStars(p.id)}")
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
        }
        if (store.profiles.size < 4) {
            BigButton("+ Tambah anak", onAdd, Modifier.fillMaxWidth(), color = W.Card, textColor = W.Purple)
        }
    }
}

// ---------------------------------------------------------------------
// Buat / ubah profil anak
// ---------------------------------------------------------------------
@Composable
fun EditProfileScreen(
    existing: Profile?,
    firstRun: Boolean,
    onSave: (name: String, avatar: String, level: Level) -> Unit,
    onDelete: (() -> Unit)?,
    onBack: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var avatar by remember { mutableStateOf(existing?.avatar ?: Content.avatars.first()) }
    var level by remember { mutableStateOf(existing?.level ?: Level.LITTLE) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopBar(if (existing == null) "Profil baru" else "Ubah profil", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            if (firstRun) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mascot(90.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Halo! Aku Webby 👋\nAyo buat profil untuk si kecil.",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
            Label("Nama")
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 16) name = it },
                singleLine = true,
                placeholder = { Text("Nama anak") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(18.dp))
            Label("Pilih teman")
            Content.avatars.chunked(5).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { a ->
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (a == avatar) W.PurpleSoft else W.Card)
                                .border(3.dp, if (a == avatar) W.Purple else W.Line, CircleShape)
                                .clickable { avatar = a },
                            contentAlignment = Alignment.Center,
                        ) { Text(a, fontSize = 30.sp) }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(8.dp))
            Label("Level")
            Level.entries.forEach { l ->
                val sel = l == level
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (sel) W.PurpleSoft else W.Card)
                        .border(2.dp, if (sel) W.Purple else W.Line, RoundedCornerShape(18.dp))
                        .clickable { level = l }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(l.emoji, fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            l.ages + " · " + Activity.entries.filter { it.minLevel == l }.joinToString { it.title },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (sel) Text("✓", fontSize = 22.sp, color = W.Purple, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(20.dp))
            BigButton(
                "Simpan",
                { onSave(name, avatar, level) },
                Modifier.fillMaxWidth(),
                enabled = name.isNotBlank(),
            )
            if (onDelete != null) {
                Spacer(Modifier.height(12.dp))
                if (!confirmDelete) {
                    BigButton("Hapus profil", { confirmDelete = true }, Modifier.fillMaxWidth(), color = W.Card, textColor = W.Red)
                } else {
                    Text(
                        "Yakin hapus ${existing?.name}? Semua bintang & stikernya ikut hilang.",
                        color = W.Red, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigButton("Batal", { confirmDelete = false }, Modifier.weight(1f), color = W.Card, textColor = W.Ink)
                        BigButton("Ya, hapus", onDelete, Modifier.weight(1f), color = W.Red)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
}

// ---------------------------------------------------------------------
// Beranda anak: daftar topik
// ---------------------------------------------------------------------
@Composable
fun HomeScreen(
    store: Store,
    profile: Profile,
    speaker: Speaker,
    greet: Boolean,
    onGreeted: () -> Unit,
    onTopic: (Topic) -> Unit,
    onStickers: () -> Unit,
    onSwitch: () -> Unit,
    onInstallVoice: () -> Unit,
) {
    LaunchedEffect(profile.id) {
        if (greet) {
            delay(300)
            speaker.speak("Hello, ${profile.name}! Let's learn English!")
            onGreeted()
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(W.Card)
                    .clickable(onClick = onSwitch),
                contentAlignment = Alignment.Center,
            ) { Text(profile.avatar, fontSize = 28.sp) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Hai, ${profile.name}!", style = MaterialTheme.typography.titleLarge)
                Text("${profile.level.emoji} ${profile.level.title}", style = MaterialTheme.typography.bodyMedium)
            }
            Chip("🔥 ${store.streak(profile.id)}")
            Spacer(Modifier.width(6.dp))
            Chip("⭐ ${store.totalStars(profile.id)}")
        }
        Spacer(Modifier.height(14.dp))

        if (speaker.status == Speaker.Status.MISSING_VOICE || speaker.status == Speaker.Status.NO_ENGINE) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(W.RedSoft)
                    .padding(14.dp),
            ) {
                Text("Suara bahasa Inggris belum terpasang di HP ini.", fontWeight = FontWeight.Bold, color = W.Ink)
                Text("Webby butuh suara itu untuk membacakan kata.", color = W.Sub)
                Spacer(Modifier.height(8.dp))
                BigButton("Pasang suara", onInstallVoice, Modifier.fillMaxWidth(), color = W.Red)
            }
            Spacer(Modifier.height(14.dp))
        }

        // Kartu stiker
        val unlocked = store.stickersUnlocked(profile.id)
        val total = store.totalStars(profile.id)
        val toNext = Content.STARS_PER_STICKER - total % Content.STARS_PER_STICKER
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(3.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(W.Purple)
                .clickable(onClick = onStickers)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Mascot(64.dp, Mood.CHEER)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Buku Stiker", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    if (unlocked >= Content.stickers.size) "Semua stiker terkumpul! 🏆"
                    else "$unlocked/${Content.stickers.size} stiker · $toNext ⭐ lagi untuk stiker baru",
                    color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp,
                )
            }
            Text("›", color = Color.White, fontSize = 34.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text("Pilih topik", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))

        val maxPerTopic = Activity.entries.count { it.availableFor(profile.level) } * 3
        Content.topics.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { t ->
                    val got = store.topicStars(profile.id, t.key)
                    Column(
                        Modifier
                            .weight(1f)
                            .shadow(3.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(t.color))
                            .clickable { onTopic(t) }
                            .padding(14.dp),
                    ) {
                        Text(t.emoji, fontSize = 42.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(t.en, style = MaterialTheme.typography.titleMedium)
                        Text(t.id, fontSize = 13.sp, color = W.Ink.copy(alpha = 0.65f))
                        Spacer(Modifier.height(8.dp))
                        Text("⭐ $got / $maxPerTopic", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = W.Ink)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

// ---------------------------------------------------------------------
// Halaman topik: daftar kegiatan sesuai level
// ---------------------------------------------------------------------
@Composable
fun TopicScreen(
    store: Store,
    profile: Profile,
    topic: Topic,
    recognizerAvailable: Boolean,
    onPlay: (Activity) -> Unit,
    onBack: () -> Unit,
) {
    val activities = Activity.entries.filter {
        it.availableFor(profile.level) && (it != Activity.SPEAK || recognizerAvailable)
    }
    Column(Modifier.fillMaxSize()) {
        TopBar("${topic.emoji}  ${topic.en}", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text("${topic.id} · ${topic.words.size} kata", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            activities.forEach { a ->
                val best = store.bestStars(profile.id, topic.key, a)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .shadow(2.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(W.Card)
                        .clickable { onPlay(a) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(topic.color)),
                        contentAlignment = Alignment.Center,
                    ) { Text(a.emoji, fontSize = 28.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.title, style = MaterialTheme.typography.titleMedium)
                        Text(a.hint, style = MaterialTheme.typography.bodyMedium)
                    }
                    StarRow(best)
                }
            }
            if (profile.level == Level.STAR && !recognizerAvailable) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "🎤 Ucapkan disembunyikan: HP ini belum punya pengenal suara (aplikasi Google).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------------------------------------------------------------------
// Hasil satu ronde
// ---------------------------------------------------------------------
@Composable
fun ResultScreen(
    stars: Int,
    newStickers: Int,
    speaker: Speaker,
    onAgain: () -> Unit,
    onDone: () -> Unit,
) {
    val scales = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        speaker.speak(
            when (stars) {
                3 -> "Perfect! Three stars!"
                2 -> "Great job! Two stars!"
                else -> "Good try! Keep practicing!"
            }
        )
        for (i in 0 until stars) {
            delay(250)
            scales[i].animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Mascot(160.dp, Mood.CHEER)
        Spacer(Modifier.height(8.dp))
        Text(
            when (stars) {
                3 -> "Sempurna!"
                2 -> "Hebat!"
                else -> "Bagus, terus latihan!"
            },
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) { i ->
                Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Text("★", fontSize = 64.sp, color = W.Locked)
                    Text("★", fontSize = 64.sp, color = W.Star, modifier = Modifier.scale(scales[i].value))
                }
            }
        }
        if (newStickers > 0) {
            Spacer(Modifier.height(20.dp))
            Text(
                "🎁 Kamu dapat $newStickers stiker baru!",
                style = MaterialTheme.typography.titleLarge,
                color = W.Purple,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(36.dp))
        BigButton("Main lagi 🔁", onAgain, Modifier.fillMaxWidth(), color = W.Yellow, textColor = W.Ink)
        Spacer(Modifier.height(12.dp))
        BigButton("Pilih kegiatan lain", onDone, Modifier.fillMaxWidth())
    }
}

// ---------------------------------------------------------------------
// Buku stiker
// ---------------------------------------------------------------------
@Composable
fun StickersScreen(store: Store, profile: Profile, speaker: Speaker, onBack: () -> Unit) {
    val unlocked = store.stickersUnlocked(profile.id)
    Column(Modifier.fillMaxSize()) {
        TopBar("Buku Stiker", onBack) { Chip("$unlocked/${Content.stickers.size}") }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text(
                "Kumpulkan ${Content.STARS_PER_STICKER} ⭐ untuk membuka 1 stiker.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            Content.stickers.withIndex().chunked(5).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (i, s) ->
                        val open = i < unlocked
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (open) W.Card else W.Locked.copy(alpha = 0.5f))
                                .border(2.dp, if (open) W.Yellow else W.Line, RoundedCornerShape(18.dp))
                                .clickable(enabled = open) { speaker.speak(stickerName(s)) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (open) s else "?", fontSize = if (open) 34.sp else 22.sp, color = W.Sub, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/** Nama Inggris stiker supaya ketukan stiker juga jadi latihan kosakata. */
private fun stickerName(s: String): String = when (s) {
    "🐶" -> "dog"; "🐱" -> "cat"; "🐰" -> "rabbit"; "🦊" -> "fox"; "🐻" -> "bear"
    "🐼" -> "panda"; "🐨" -> "koala"; "🐯" -> "tiger"; "🦁" -> "lion"; "🐮" -> "cow"
    "🐷" -> "pig"; "🐸" -> "frog"; "🐵" -> "monkey"; "🐔" -> "chicken"; "🐧" -> "penguin"
    "🐦" -> "bird"; "🦉" -> "owl"; "🦄" -> "unicorn"; "🐝" -> "bee"; "🦋" -> "butterfly"
    "🐢" -> "turtle"; "🐙" -> "octopus"; "🐬" -> "dolphin"; "🐳" -> "whale"; "🦀" -> "crab"
    "🌻" -> "sunflower"; "🍦" -> "ice cream"; "🚀" -> "rocket"; "🌈" -> "rainbow"; "🏆" -> "trophy"
    else -> "sticker"
}
