package com.owebby.webby.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.audio.Sfx
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Activity
import com.owebby.webby.data.Content
import com.owebby.webby.data.Level
import com.owebby.webby.data.MISSION_TARGET
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Store
import com.owebby.webby.data.Topic
import com.owebby.webby.data.activitiesFor
import com.owebby.webby.ui.components.Avatar
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.Chip
import com.owebby.webby.ui.components.Mascot
import com.owebby.webby.ui.components.Mood
import com.owebby.webby.ui.components.StarRow
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.components.TopicArt
import com.owebby.webby.ui.icon
import com.owebby.webby.ui.theme.W
import kotlinx.coroutines.delay
import kotlin.random.Random

// ---------------------------------------------------------------------
// Beranda anak: misi harian, ulangi kata, cerita, stiker, Peta Petualangan
// ---------------------------------------------------------------------
@Composable
fun HomeScreen(
    store: Store,
    profile: Profile,
    speaker: Speaker,
    sfx: Sfx,
    recognizer: Boolean,
    greet: Boolean,
    onGreeted: () -> Unit,
    onTopic: (Topic) -> Unit,
    onStickers: () -> Unit,
    onSwitch: () -> Unit,
    onInstallVoice: () -> Unit,
    onReview: () -> Unit,
    onStories: () -> Unit,
) {
    LaunchedEffect(profile.id) {
        if (greet) {
            delay(300)
            speaker.speak("Hello, ${profile.name}! Let's learn English!")
            onGreeted()
        }
    }
    val pid = profile.id
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        // Kepala: avatar, nama, level, streak, bintang
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(profile, 48.dp, Modifier.clickable(onClick = onSwitch))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Hai, ${profile.name}!", style = MaterialTheme.typography.titleLarge, maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(profile.level.icon, null, tint = W.Sub, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(profile.level.title, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Chip("${store.streak(pid)}", Icons.Rounded.LocalFireDepartment, tint = Color(0xFFFF7A00))
            Spacer(Modifier.width(6.dp))
            Chip("${store.totalStars(pid)}", Icons.Rounded.Star)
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

        // Misi harian
        MissionCard(store.missionToday(pid))
        Spacer(Modifier.height(12.dp))

        // Ulangi kata & cerita
        val weak = store.weakWords(pid, 8)
        if (weak.isNotEmpty()) {
            HomeCard(
                Icons.Rounded.Autorenew, Color(0xFFFF7A59), "Ulangi Kata",
                "${weak.size} kata perlu dilatih lagi", onReview,
            )
            Spacer(Modifier.height(12.dp))
        }
        if (profile.level != Level.LITTLE) {
            HomeCard(
                Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF2F80ED), "Cerita",
                "Baca cerita pendek, lalu jawab pertanyaannya", onStories,
            )
            Spacer(Modifier.height(12.dp))
        }

        // Buku stiker
        val unlocked = store.stickersUnlocked(pid)
        val toNext = Content.STARS_PER_STICKER - store.totalStars(pid) % Content.STARS_PER_STICKER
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
            Mascot(60.dp, Mood.CHEER)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Buku Stiker", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    if (unlocked >= Content.STICKER_COUNT) "Semua stiker sudah terkumpul!"
                    else "$unlocked/${Content.STICKER_COUNT} stiker · $toNext bintang lagi untuk stiker baru",
                    color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp,
                )
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = Color.White, modifier = Modifier.size(30.dp))
        }

        Spacer(Modifier.height(22.dp))
        Text("Peta Petualangan", style = MaterialTheme.typography.titleLarge)
        val lockOn = store.settings.sequential && profile.level == Level.LITTLE
        Text(
            if (lockOn) "Kumpulkan 3 bintang untuk membuka topik berikutnya"
            else "Pilih topik mana saja",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        AdventurePath(
            store, profile, recognizer, lockOn,
            onTopic = onTopic,
            onLocked = {
                sfx.play(Sfx.Kind.WRONG, 0.4f)
                speaker.hint("Topik ini masih terkunci. Kumpulkan tiga bintang di topik sebelumnya dulu ya")
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MissionCard(doneRaw: Int) {
    val done = doneRaw.coerceAtMost(MISSION_TARGET)
    val complete = done >= MISSION_TARGET
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (complete) W.GreenSoft else W.Card)
            .border(1.dp, if (complete) W.Green else W.Line, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (complete) W.Green else W.Yellow),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (complete) Icons.Rounded.TaskAlt else Icons.Rounded.Flag, null,
                tint = if (complete) Color.White else W.Ink, modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Misi hari ini", style = MaterialTheme.typography.titleMedium)
            Text(
                if (complete) "Misi selesai! Streak kamu bertambah."
                else "Selesaikan $MISSION_TARGET kegiatan (±5 menit)",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(MISSION_TARGET) { i ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i < done) W.Green else W.Line)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCard(icon: ImageVector, color: Color, title: String, sub: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(W.Card)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = W.Sub)
    }
}

/** Jalur zig-zag topik. Little + mode berurutan: topik terbuka setelah 3 bintang di topik sebelumnya. */
@Composable
private fun AdventurePath(
    store: Store,
    profile: Profile,
    recognizer: Boolean,
    lockOn: Boolean,
    onTopic: (Topic) -> Unit,
    onLocked: () -> Unit,
) {
    val topics = Content.topics
    val pid = profile.id
    val got = topics.map { store.topicStars(pid, it.key) }
    val max = topics.map { it.activitiesFor(profile.level, recognizer).size * 3 }
    val unlocked = topics.indices.map { i ->
        !lockOn || i == 0 || got[i - 1] >= 3 || got[i] > 0
    }
    // "Sekarang": topik terbuka pertama yang belum penuh bintangnya
    val current = topics.indices.firstOrNull { unlocked[it] && got[it] < max[it] } ?: -1

    val rowH = 136.dp
    val node = 88.dp
    val colW = 140.dp
    val fracs = listOf(0.5f, 0.76f, 0.5f, 0.24f)
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        1f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulsev",
    )

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(rowH * topics.size)
    ) {
        val w = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val pts = topics.indices.map { i ->
                Offset(w.toPx() * fracs[i % fracs.size], (rowH * i).toPx() + node.toPx() / 2)
            }
            for (i in 1 until pts.size) {
                val a = pts[i - 1]
                val b = pts[i]
                val path = Path().apply {
                    moveTo(a.x, a.y)
                    cubicTo(a.x, (a.y + b.y) / 2, b.x, (a.y + b.y) / 2, b.x, b.y)
                }
                val reached = unlocked[i]
                drawPath(
                    path,
                    if (reached) W.Purple.copy(alpha = 0.35f) else W.Locked,
                    style = Stroke(
                        width = 6.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 18f)),
                    ),
                )
            }
        }
        topics.forEachIndexed { i, t ->
            val cx = w * fracs[i % fracs.size]
            Column(
                Modifier
                    .offset(x = cx - colW / 2, y = rowH * i)
                    .width(colW),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (i == current) {
                        Box(
                            Modifier
                                .size(node)
                                .scale(pulse)
                                .clip(CircleShape)
                                .background(W.Purple.copy(alpha = 0.18f))
                        )
                    }
                    Box(
                        Modifier
                            .size(node)
                            .shadow(if (unlocked[i]) 4.dp else 0.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (unlocked[i]) Color(t.color) else W.Locked)
                            .border(3.dp, if (i == current) W.Purple else Color.White, CircleShape)
                            .clickable { if (unlocked[i]) onTopic(t) else onLocked() },
                        contentAlignment = Alignment.Center,
                    ) {
                        TopicArt(t.key, 68.dp, Modifier.alpha(if (unlocked[i]) 1f else 0.35f))
                    }
                    if (!unlocked[i]) {
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(W.Sub),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.Lock, "Terkunci", tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    t.en, style = MaterialTheme.typography.titleSmall, maxLines = 1,
                    color = if (unlocked[i]) W.Ink else W.Sub,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, null, tint = if (got[i] > 0) W.Star else W.Locked, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("${got[i]}/${max[i]}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = W.Sub)
                }
            }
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
    recognizer: Boolean,
    onPlay: (Activity) -> Unit,
    onBack: () -> Unit,
) {
    val activities = topic.activitiesFor(profile.level, recognizer)
    Column(Modifier.fillMaxSize()) {
        TopBar(topic.en, onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(topic.color))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopicArt(topic.key, 84.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(topic.en, style = MaterialTheme.typography.headlineMedium)
                    Text("${topic.id} · ${topic.words.size} kata", color = W.Ink.copy(alpha = 0.7f))
                }
            }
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
                    ) { Icon(a.icon, null, tint = W.Ink, modifier = Modifier.size(28.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.title, style = MaterialTheme.typography.titleMedium)
                        Text(a.hint, style = MaterialTheme.typography.bodyMedium)
                    }
                    StarRow(best)
                }
            }
            if (profile.level == Level.STAR && !recognizer && !topic.isAbc) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Kegiatan Ucapkan disembunyikan: HP ini belum punya pengenal suara (aplikasi Google).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------------------------------------------------------------------
// Hasil satu ronde (dengan konfeti)
// ---------------------------------------------------------------------
@Composable
fun ResultScreen(
    stars: Int,
    newStickers: Int,
    speaker: Speaker,
    sfx: Sfx,
    onAgain: () -> Unit,
    onDone: () -> Unit,
) {
    val scales = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        sfx.play(Sfx.Kind.STAR, 0.7f)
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
    Box(Modifier.fillMaxSize()) {
        if (stars >= 2) Confetti(Modifier.fillMaxSize())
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
                    Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Star, null, tint = W.Locked, modifier = Modifier.size(76.dp))
                        Icon(Icons.Rounded.Star, null, tint = W.Star, modifier = Modifier.size(76.dp).scale(scales[i].value))
                    }
                }
            }
            if (newStickers > 0) {
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CardGiftcard, null, tint = W.Purple, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Kamu dapat $newStickers stiker baru!",
                        style = MaterialTheme.typography.titleLarge,
                        color = W.Purple,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(36.dp))
            BigButton("Main lagi", onAgain, Modifier.fillMaxWidth(), color = W.Yellow, textColor = W.Ink, icon = Icons.Rounded.Replay)
            Spacer(Modifier.height(12.dp))
            BigButton("Selesai", onDone, Modifier.fillMaxWidth())
        }
    }
}

private class Piece(val x: Float, val speed: Float, val size: Float, val color: Color, val spin: Float, val delay: Float)

/** Konfeti sederhana jatuh dari atas (±3 detik). */
@Composable
private fun Confetti(modifier: Modifier) {
    val colors = listOf(W.Purple, W.Yellow, W.Green, W.Red, Color(0xFF2F80ED), Color(0xFFFF8FB1))
    val pieces = remember {
        List(70) {
            Piece(
                x = Random.nextFloat(),
                speed = 0.6f + Random.nextFloat() * 0.6f,
                size = 6f + Random.nextFloat() * 8f,
                color = colors.random(),
                spin = Random.nextFloat() * 720f,
                delay = Random.nextFloat() * 0.35f,
            )
        }
    }
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(modifier) {
        val p = t.value
        pieces.forEach { pc ->
            val local = ((p - pc.delay) / (1f - pc.delay)).coerceIn(0f, 1f)
            if (local <= 0f || local >= 1f) return@forEach
            val y = -40f + (size.height + 80f) * local * pc.speed * 1.4f
            val x = pc.x * size.width + kotlin.math.sin(local * 12f + pc.x * 10f) * 24f
            val s = pc.size.dp.toPx()
            rotate(pc.spin * local, Offset(x, y)) {
                drawRoundRect(
                    pc.color.copy(alpha = 1f - local * 0.6f),
                    topLeft = Offset(x - s / 2, y - s / 4),
                    size = Size(s, s / 2),
                    cornerRadius = CornerRadius(s / 6, s / 6),
                )
            }
        }
    }
}
