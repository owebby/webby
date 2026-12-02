package com.owebby.webby.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.data.Activity
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Stories
import com.owebby.webby.data.Story
import com.owebby.webby.data.Store
import com.owebby.webby.data.starsFor
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.RoundIconButton
import com.owebby.webby.ui.components.RoundProgress
import com.owebby.webby.ui.components.StarRow
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.games.Instruction
import com.owebby.webby.ui.games.PlayCtx
import com.owebby.webby.ui.games.SpeakRow
import com.owebby.webby.ui.games.TextTile
import com.owebby.webby.ui.games.TileState
import com.owebby.webby.ui.theme.W
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Daftar cerita. Cerita level Star terkunci untuk anak level Explorer. */
@Composable
fun StoriesScreen(store: Store, profile: Profile, onOpen: (Story) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopBar("Cerita", onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text("Baca dan dengarkan ceritanya, lalu jawab 3 pertanyaan.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Stories.all.forEach { st ->
                val open = profile.level.ordinal >= st.minLevel.ordinal
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .shadow(if (open) 2.dp else 0.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (open) W.Card else W.Bg)
                        .clickable(enabled = open) { onOpen(st) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(W.PurpleSoft),
                        contentAlignment = Alignment.Center,
                    ) { Text(st.pic, fontSize = 30.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(st.title, style = MaterialTheme.typography.titleMedium, color = if (open) W.Ink else W.Sub)
                        Text(
                            if (open) st.titleId else "Untuk level ${st.minLevel.title}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (open) StarRow(store.bestStars(profile.id, st.key, Activity.STORY))
                    else Icon(Icons.Rounded.Lock, "Terkunci", tint = W.Sub)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Baca cerita baris per baris (dibacakan), lalu soal pemahaman pilihan ganda. */
@Composable
fun StoryGame(story: Story, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    var line by remember { mutableIntStateOf(0) }
    var quiz by remember { mutableStateOf(false) }

    if (!quiz) {
        val l = story.lines[line]
        LaunchedEffect(line) {
            delay(300)
            ctx.ask(line == 0, "Dengarkan ceritanya ya. Ketuk panah untuk lanjut", l.en)
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RoundProgress(line + 1, story.lines.size)
            Spacer(Modifier.height(16.dp))
            AnimatedContent(
                targetState = l,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "line",
            ) { cur ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(W.Card)
                        .clickable { ctx.speaker.speak(cur.en) }
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(cur.pic, fontSize = 96.sp)
                    Spacer(Modifier.height(10.dp))
                    cur.speaker?.let {
                        Text(it, style = MaterialTheme.typography.titleMedium, color = W.Purple)
                    }
                    Text(
                        cur.en, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                        color = W.Ink, textAlign = TextAlign.Center, lineHeight = 32.sp,
                    )
                    if (ctx.showTranslation) {
                        Spacer(Modifier.height(6.dp))
                        Text(cur.id, fontSize = 17.sp, color = W.Sub, textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            SpeakRow(onSpeak = { ctx.speaker.speak(l.en) }, onSlow = { ctx.speaker.speak(l.en, slow = true) })
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundIconButton(
                    Icons.Rounded.ChevronLeft, "Sebelumnya", { if (line > 0) { ctx.tap(); line-- } },
                    size = 58.dp, bg = if (line > 0) W.Card else W.Bg, tint = if (line > 0) W.Ink else W.Locked,
                )
                Text(
                    "${line + 1} / ${story.lines.size}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (line < story.lines.lastIndex) {
                    RoundIconButton(Icons.Rounded.ChevronRight, "Berikutnya", { ctx.tap(); line++ }, size = 58.dp, bg = W.Yellow)
                } else {
                    BigButton("Jawab", { quiz = true }, color = W.Green, icon = Icons.Rounded.Quiz)
                }
            }
        }
    } else {
        StoryQuiz(story, ctx, onFinish)
    }
}

@Composable
private fun StoryQuiz(story: Story, ctx: PlayCtx, onFinish: (Int) -> Unit) {
    var idx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    val q = story.questions[idx]
    var solved by remember(idx) { mutableStateOf(false) }
    var wrong by remember(idx) { mutableStateOf(setOf<String>()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(idx) {
        delay(300)
        ctx.ask(idx == 0, "Sekarang jawab pertanyaannya ya", q.en)
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RoundProgress(idx, story.questions.size)
        Spacer(Modifier.height(12.dp))
        Instruction("Pertanyaan ${idx + 1} dari ${story.questions.size}")
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(W.PurpleSoft)
                .clickable { ctx.speaker.speak(q.en) }
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(q.en, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink, textAlign = TextAlign.Center)
            if (ctx.showTranslation) Text(q.id, color = W.Sub, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(18.dp))
        q.options.forEach { opt ->
            val state = when {
                solved && opt == q.answer -> TileState.RIGHT
                opt in wrong -> TileState.WRONG
                else -> TileState.IDLE
            }
            TextTile(
                opt, state,
                onClick = {
                    if (solved) return@TextTile
                    if (opt == q.answer) {
                        solved = true
                        ctx.praise(opt)
                        scope.launch {
                            delay(1700)
                            if (idx < story.questions.lastIndex) idx++ else onFinish(starsFor(mistakes))
                        }
                    } else {
                        if (opt !in wrong) mistakes++
                        wrong = wrong + opt
                        ctx.tryAgain()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                fontSize = 19,
            )
        }
    }
}

/** Akses cerita dari kunci Store ("story:<id>"). */
fun storyOf(key: String): Story? = Stories.byId(key.removePrefix("story:"))
