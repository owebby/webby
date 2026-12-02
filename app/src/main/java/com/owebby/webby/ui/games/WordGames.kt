package com.owebby.webby.ui.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.data.Level
import com.owebby.webby.data.Topic
import com.owebby.webby.data.Word
import com.owebby.webby.data.starsFor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.WebPattern
import com.owebby.webby.ui.components.Pic
import com.owebby.webby.ui.components.RoundIconButton
import com.owebby.webby.ui.components.RoundProgress
import com.owebby.webby.ui.theme.W
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// =====================================================================
// 1. KARTU KATA — lihat, dengar, tirukan
// =====================================================================
@Composable
fun FlashcardsGame(topic: Topic, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    val words = topic.words
    var i by remember { mutableIntStateOf(0) }
    val word = words[i]
    LaunchedEffect(i) {
        delay(250)
        ctx.ask(i == 0, "Lihat gambarnya, dengarkan, lalu tirukan ya", word.speech)
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RoundProgress(i + 1, words.size)
        Spacer(Modifier.height(16.dp))
        AnimatedContent(
            targetState = word,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "card",
        ) { w ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(W.Card)
                    .clickable { ctx.speaker.speak(w.speech) }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Pic(w, 170.dp)
                Spacer(Modifier.height(12.dp))
                Text(w.en, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink, textAlign = TextAlign.Center)
                w.hint?.let { Text(it, fontSize = 40.sp) } // gambar petunjuk huruf (ABC)
                if (ctx.showTranslation) {
                    Text(w.id, fontSize = 20.sp, color = W.Sub, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        SpeakRow(onSpeak = { ctx.speaker.speak(word.speech) }, onSlow = { ctx.speaker.speak(word.speech, slow = true) })
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Icons.Rounded.ChevronLeft, "Sebelumnya", { if (i > 0) { ctx.tap(); i-- } }, size = 58.dp, bg = if (i > 0) W.Card else W.Bg, tint = if (i > 0) W.Ink else W.Locked)
            Text(
                "${i + 1} / ${words.size}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            if (i < words.lastIndex) {
                RoundIconButton(Icons.Rounded.ChevronRight, "Berikutnya", { ctx.tap(); i++ }, size = 58.dp, bg = W.Yellow)
            } else {
                BigButton("Selesai", { onFinish(3) }, color = W.Green, icon = Icons.Rounded.Check)
            }
        }
    }
}

// =====================================================================
// 2. DENGAR & PILIH — dengar kata, ketuk gambar
// =====================================================================
@Composable
fun ListenGame(
    topic: Topic,
    level: Level,
    ctx: PlayCtx,
    onFinish: (Int) -> Unit,
    /** Kalau diisi (sesi Ulangi Kata): soal hanya dari kata-kata ini. */
    targets: List<Word>? = null,
) {
    val optionCount = if (level == Level.LITTLE) 3 else 4
    val rounds = remember { targets ?: topic.words.shuffled().take(6) }
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val target = rounds[idx]
    val options = remember(idx) {
        (listOf(target) + topic.words.filter { it != target }.shuffled().take(optionCount - 1)).shuffled()
    }
    var solved by remember(idx) { mutableStateOf(false) }
    var wrong by remember(idx) { mutableStateOf(setOf<Word>()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(idx) {
        delay(400)
        ctx.ask(idx == 0, "Dengarkan, lalu ketuk gambar yang benar", target.en)
    }

    GameColumn(idx, rounds.size) {
        Instruction("Dengarkan, lalu ketuk gambar yang benar")
        SpeakRow(onSpeak = { ctx.speaker.speak(target.en) }, onSlow = { ctx.speaker.speak(target.en, slow = true) })
        Spacer(Modifier.height(20.dp))
        OptionGrid(options) { w, mod ->
            val state = when {
                solved && w == target -> TileState.RIGHT
                w in wrong -> TileState.WRONG
                else -> TileState.IDLE
            }
            PicOption(w, state, showLabel = solved && w == target, modifier = mod) {
                if (solved) return@PicOption
                if (w == target) {
                    solved = true
                    if (wrong.isEmpty()) ctx.record(target, true)
                    ctx.praise(target.en)
                    scope.launch {
                        delay(1600)
                        if (idx < rounds.lastIndex) idx++ else onFinish(starsFor(mistakes))
                    }
                } else {
                    if (wrong.isEmpty()) ctx.record(target, false)
                    if (w !in wrong) mistakes++
                    wrong = wrong + w
                    ctx.tryAgain()
                }
            }
        }
    }
}

// =====================================================================
// 3. TEBAK KATA — lihat gambar, pilih tulisan
// =====================================================================
@Composable
fun PictureGame(topic: Topic, ctx: PlayCtx, onFinish: (Int) -> Unit, targets: List<Word>? = null) {
    val rounds = remember { targets ?: topic.words.shuffled().take(6) }
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val target = rounds[idx]
    val options = remember(idx) {
        (listOf(target) + topic.words.filter { it != target }.shuffled().take(3)).shuffled()
    }
    var solved by remember(idx) { mutableStateOf(false) }
    var wrong by remember(idx) { mutableStateOf(setOf<Word>()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { ctx.speaker.hint("Ini apa ya? Pilih tulisan yang benar") }

    GameColumn(idx, rounds.size) {
        Instruction("Ini apa ya? Pilih tulisan yang benar")
        Box(
            Modifier
                .fillMaxWidth()
                .shadow(3.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(W.Card)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) { Pic(target, 150.dp) }
        Spacer(Modifier.height(20.dp))
        options.forEach { w ->
            val state = when {
                solved && w == target -> TileState.RIGHT
                w in wrong -> TileState.WRONG
                else -> TileState.IDLE
            }
            TextTile(
                w.en, state,
                onClick = {
                    if (solved) return@TextTile
                    if (w == target) {
                        solved = true
                        if (wrong.isEmpty()) ctx.record(target, true)
                        ctx.praise(target.en)
                        scope.launch {
                            delay(1600)
                            if (idx < rounds.lastIndex) idx++ else onFinish(starsFor(mistakes))
                        }
                    } else {
                        if (wrong.isEmpty()) ctx.record(target, false)
                        if (w !in wrong) mistakes++
                        wrong = wrong + w
                        ctx.tryAgain()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
            )
        }
        if (solved && ctx.showTranslation) {
            Text("= ${target.id}", style = MaterialTheme.typography.titleMedium, color = W.Sub, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

// =====================================================================
// 4. COCOKKAN KARTU — memory: gambar ↔ kata
// =====================================================================
private data class MemCard(val word: Word, val isPic: Boolean)

@Composable
fun MemoryGame(topic: Topic, level: Level, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    val pairCount = if (level == Level.LITTLE) 4 else 6
    val pairs = remember { topic.words.shuffled().take(pairCount) }
    val cards = remember { pairs.flatMap { listOf(MemCard(it, true), MemCard(it, false)) }.shuffled() }
    var open by remember { mutableStateOf(listOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Word>()) }
    var mistakes by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { ctx.speaker.hint("Buka dua kartu. Cari gambar dan katanya") }

    fun tap(i: Int) {
        val c = cards[i]
        if (busy || i in open || c.word in matched) return
        ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.FLIP, 0.5f)
        ctx.speaker.speak(c.word.en)
        val nowOpen = open + i
        open = nowOpen
        if (nowOpen.size == 2) {
            val a = cards[nowOpen[0]]
            val b = cards[nowOpen[1]]
            if (a.word == b.word) {
                ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.CORRECT, 0.5f)
                matched = matched + a.word
                open = emptyList()
                if (matched.size == pairs.size) {
                    busy = true
                    scope.launch {
                        delay(700)
                        ctx.praise()
                        delay(1300)
                        val stars = when {
                            mistakes <= pairCount / 2 -> 3
                            mistakes <= pairCount -> 2
                            else -> 1
                        }
                        onFinish(stars)
                    }
                }
            } else {
                busy = true
                mistakes++
                scope.launch {
                    delay(600)
                    ctx.sfx.play(com.owebby.webby.audio.Sfx.Kind.WRONG, 0.4f)
                    delay(400)
                    open = emptyList()
                    busy = false
                }
            }
        }
    }

    GameColumn(matched.size, pairs.size) {
        Instruction("Buka 2 kartu: cari gambar dan katanya")
        Spacer(Modifier.height(8.dp))
        cards.indices.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { i ->
                    val c = cards[i]
                    val faceUp = i in open || c.word in matched
                    val done = c.word in matched
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(0.78f)
                            .shadow(if (done) 0.dp else 3.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                when {
                                    done -> W.GreenSoft
                                    faceUp -> W.Card
                                    else -> W.Purple
                                }
                            )
                            .border(2.dp, if (done) W.Green else W.Line, RoundedCornerShape(18.dp))
                            .clickable { tap(i) }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            !faceUp -> WebPattern(Modifier.fillMaxSize())
                            c.isPic -> Pic(c.word, 56.dp)
                            else -> Text(
                                c.word.en,
                                fontSize = if (c.word.en.length > 7) 12.sp else 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = W.Ink,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

// =====================================================================
// Bagian bersama
// =====================================================================

/** Kerangka standar: progres di atas, isi bisa di-scroll. */
@Composable
fun GameColumn(done: Int, total: Int, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RoundProgress(done, total)
        Spacer(Modifier.height(12.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}

/** Grid 2 kolom untuk 3–4 pilihan gambar. */
@Composable
fun OptionGrid(options: List<Word>, item: @Composable (Word, Modifier) -> Unit) {
    options.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (row.size == 1) Spacer(Modifier.weight(0.5f))
            row.forEach { w -> item(w, Modifier.weight(1f)) }
            if (row.size == 1) Spacer(Modifier.weight(0.5f))
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun PicOption(word: Word, state: TileState, showLabel: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val (bg, border) = when (state) {
        TileState.RIGHT -> W.GreenSoft to W.Green
        TileState.WRONG -> W.RedSoft to W.Red
        else -> W.Card to W.Line
    }
    Column(
        modifier
            .aspectRatio(1f)
            .scale(popScale(state == TileState.RIGHT))
            .shadow(3.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .border(3.dp, border, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Pic(word, if (showLabel) 76.dp else 96.dp)
        if (showLabel) {
            Text(word.en, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink)
        }
    }
}
