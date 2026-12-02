package com.owebby.webby.ui.games

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.owebby.webby.data.Level
import com.owebby.webby.data.Topic
import com.owebby.webby.data.Word
import com.owebby.webby.data.starsFor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Mic
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.Pic
import com.owebby.webby.ui.components.rememberShaker
import com.owebby.webby.ui.components.shakeWith
import com.owebby.webby.ui.theme.W
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// =====================================================================
// 5. EJA KATA — susun huruf acak
// =====================================================================
@Composable
fun SpellGame(topic: Topic, level: Level, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    val maxLen = if (level == Level.STAR) 10 else 6
    val rounds = remember {
        topic.spellable(maxLen).ifEmpty { topic.spellable(12) }.shuffled().take(5)
    }
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val target = rounds[idx]
    val letters = target.en.lowercase()
    val tiles = remember(idx) {
        var t = letters.toList().withIndex().toList().shuffled()
        // pastikan urutan acak tidak sama persis dengan jawabannya
        if (letters.length > 1 && t.map { it.value }.joinToString("") == letters) t = t.reversed()
        t
    }
    var placed by remember(idx) { mutableIntStateOf(0) }
    var used by remember(idx) { mutableStateOf(setOf<Int>()) }
    var missed by remember(idx) { mutableStateOf(false) }
    var done by remember(idx) { mutableStateOf(false) }
    val shaker = rememberShaker()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(idx) {
        delay(400)
        ctx.ask(idx == 0, "Dengarkan, lalu susun hurufnya", target.en)
    }

    GameColumn(idx, rounds.size) {
        Instruction("Dengarkan, lalu susun hurufnya")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pic(target, 110.dp)
            if (ctx.showTranslation) {
                Text(target.id, style = MaterialTheme.typography.titleMedium, color = W.Sub, modifier = Modifier.padding(start = 12.dp))
            }
        }
        SpeakRow(onSpeak = { ctx.speaker.speak(target.en) }, onSlow = { ctx.speaker.speak(target.en, slow = true) })
        Spacer(Modifier.height(20.dp))

        // Slot jawaban
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val slot = min(52.dp, maxWidth / letters.length - 6.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .shakeWith(shaker),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) {
                letters.forEachIndexed { i, ch ->
                    val filled = i < placed
                    Box(
                        Modifier
                            .size(slot, slot * 1.2f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (filled) (if (done) W.GreenSoft else W.PurpleSoft) else W.Card)
                            .border(2.dp, if (filled) W.Purple else W.Line, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (filled) Text(ch.toString(), fontSize = (slot.value * 0.5f).sp, fontWeight = FontWeight.ExtraBold, color = W.Ink)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        // Ubin huruf
        SimpleFlow(Modifier.fillMaxWidth(), spacing = 10.dp) {
            tiles.forEach { (i, ch) ->
                TextTile(
                    ch.toString(),
                    if (i in used) TileState.USED else TileState.IDLE,
                    onClick = {
                        if (done || i in used) return@TextTile
                        if (ch == letters[placed]) {
                            used = used + i
                            placed++
                            if (placed == letters.length) {
                                done = true
                                if (!missed) ctx.record(target, true)
                                ctx.praise(target.en)
                                scope.launch {
                                    delay(1800)
                                    if (idx < rounds.lastIndex) idx++ else onFinish(starsFor(mistakes))
                                }
                            } else {
                                ctx.tap()
                                ctx.speaker.speak(ch.uppercase())
                            }
                        } else {
                            ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.WRONG, 0.4f)
                            if (!missed) { mistakes++; missed = true; ctx.record(target, false) }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { shaker.shake() }
                        }
                    },
                    fontSize = 26,
                )
            }
        }
    }
}

// =====================================================================
// 6. SUSUN KALIMAT — susun potongan kata
// =====================================================================
@Composable
fun SentenceGame(topic: Topic, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    val rounds = remember { topic.sentences.shuffled() }
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val target = rounds[idx]
    val tokens = target.tokens
    val tiles = remember(idx) {
        var t = tokens.withIndex().toList().shuffled()
        if (tokens.size > 1 && t.map { it.value } == tokens) t = t.reversed()
        t
    }
    var placed by remember(idx) { mutableIntStateOf(0) }
    var used by remember(idx) { mutableStateOf(setOf<Int>()) }
    var missed by remember(idx) { mutableStateOf(false) }
    var done by remember(idx) { mutableStateOf(false) }
    val shaker = rememberShaker()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(idx) {
        delay(400)
        ctx.ask(idx == 0, "Dengarkan, lalu susun katanya jadi kalimat", target.en)
    }

    GameColumn(idx, rounds.size) {
        Instruction("Dengarkan, lalu susun katanya jadi kalimat")
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(W.PurpleSoft)
                .padding(14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("“${target.id}”", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(12.dp))
        SpeakRow(onSpeak = { ctx.speaker.speak(target.en) }, onSlow = { ctx.speaker.speak(target.en, slow = true) })
        Spacer(Modifier.height(16.dp))

        // Kalimat yang sedang disusun
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .shadow(2.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(if (done) W.GreenSoft else W.Card)
                .padding(12.dp)
                .shakeWith(shaker),
            contentAlignment = Alignment.Center,
        ) {
            if (placed == 0) {
                Text("…", fontSize = 24.sp, color = W.Sub)
            } else {
                SimpleFlow(Modifier.fillMaxWidth(), spacing = 6.dp) {
                    tokens.take(placed).forEach {
                        Text(it, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))

        SimpleFlow(Modifier.fillMaxWidth(), spacing = 10.dp) {
            tiles.forEach { (i, tok) ->
                TextTile(
                    tok,
                    if (i in used) TileState.USED else TileState.IDLE,
                    onClick = {
                        if (done || i in used) return@TextTile
                        if (tok.equals(tokens[placed], ignoreCase = true)) {
                            used = used + i
                            placed++
                            if (placed == tokens.size) {
                                done = true
                                ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.CORRECT)
                                ctx.speaker.speak(target.en)
                                ctx.speaker.speakNext(com.owebby.webby.data.Content.praise.random())
                                scope.launch {
                                    delay(3000)
                                    if (idx < rounds.lastIndex) idx++ else onFinish(starsFor(mistakes))
                                }
                            } else {
                                ctx.tap()
                            }
                        } else {
                            ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.WRONG, 0.4f)
                            if (!missed) { mistakes++; missed = true }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scope.launch { shaker.shake() }
                        }
                    },
                    fontSize = 20,
                )
            }
        }
    }
}

// =====================================================================
// 7. UCAPKAN — latihan bicara dengan pengenal suara HP
// =====================================================================
private data class SayItem(val text: String, val word: Word?, val meaning: String)

/** Normalisasi untuk membandingkan ucapan. */
private fun norm(s: String): List<String> =
    s.lowercase().replace(Regex("[^a-z0-9' ]"), " ").split(" ").filter { it.isNotBlank() }

private fun matches(heard: String, item: SayItem): Boolean {
    val h = norm(heard)
    val t = norm(item.text)
    if (t.isEmpty()) return false
    if (t.size == 1) {
        val alt = item.word?.pic?.takeIf { p -> p.all { it.isDigit() } } // "two" bisa dikenali sebagai "2"
        return t[0] in h || (alt != null && alt in h)
    }
    val hit = t.count { it in h }
    return hit.toFloat() / t.size >= 0.6f
}

@Composable
fun SpeakGame(topic: Topic, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    val items = remember {
        topic.words.shuffled().take(3).map { SayItem(it.en, it, it.id) } +
            topic.sentences.shuffled().take(2).map { SayItem(it.en, null, it.id) }
    }
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val item = items[idx]
    var attempts by remember(idx) { mutableIntStateOf(0) }
    var heard by remember(idx) { mutableStateOf<String?>(null) }
    var ok by remember(idx) { mutableStateOf(false) }
    var unavailable by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun next(countMistake: Boolean) {
        if (countMistake) mistakes++
        if (idx < items.lastIndex) idx++ else onFinish(starsFor(mistakes))
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        val results = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
        if (res.resultCode != Activity.RESULT_OK || results.isEmpty()) {
            heard = "(tidak terdengar, coba lagi)"
            return@rememberLauncherForActivityResult
        }
        heard = results.first()
        if (results.any { matches(it, item) }) {
            ok = true
            item.word?.let { w -> if (attempts == 0) ctx.record(w, true) }
            ctx.praise()
            scope.launch {
                delay(1700)
                next(countMistake = attempts > 0)
            }
        } else {
            if (attempts == 0) item.word?.let { w -> ctx.record(w, false) }
            attempts++
            ctx.tryAgain()
        }
    }

    LaunchedEffect(idx) {
        delay(400)
        ctx.ask(idx == 0, "Dengarkan dulu, lalu tekan tombol mikrofon dan ucapkan", item.text)
    }

    GameColumn(idx, items.size) {
        Instruction("Dengarkan dulu, lalu tekan tombol mikrofon dan ucapkan")
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(3.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(if (ok) W.GreenSoft else W.Card)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item.word?.let { Pic(it, 110.dp) }
            Text(
                item.text,
                fontSize = if (item.word != null) 38.sp else 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = W.Ink,
                textAlign = TextAlign.Center,
            )
            if (ctx.showTranslation) Text(item.meaning, fontSize = 17.sp, color = W.Sub, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(16.dp))
        SpeakRow(onSpeak = { ctx.speaker.speak(item.text) }, onSlow = { ctx.speaker.speak(item.text, slow = true) })
        Spacer(Modifier.height(20.dp))

        if (unavailable) {
            Text(
                "Pengenal suara tidak tersedia di HP ini. Pasang/aktifkan aplikasi Google untuk fitur ini.",
                color = W.Red, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            BigButton("Selesai", { onFinish(1) }, Modifier.fillMaxWidth())
        } else {
            BigButton(
                if (ok) "Hebat!" else "Ucapkan",
                onClick = {
                    if (ok) return@BigButton
                    ctx.speaker.stop()
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                        .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: ${item.text}")
                        .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                        .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    try {
                        launcher.launch(intent)
                    } catch (e: ActivityNotFoundException) {
                        unavailable = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                color = if (ok) W.Green else W.Purple,
                icon = if (ok) Icons.Rounded.Check else Icons.Rounded.Mic,
            )
            heard?.let {
                Spacer(Modifier.height(12.dp))
                Text("Webby mendengar: “$it”", color = W.Sub, textAlign = TextAlign.Center)
            }
            if (attempts >= 2 && !ok) {
                Spacer(Modifier.height(12.dp))
                BigButton("Lewati", { next(countMistake = true) }, Modifier.fillMaxWidth(), color = W.Card, textColor = W.Ink, icon = Icons.Rounded.ChevronRight)
            }
        }
    }
}
