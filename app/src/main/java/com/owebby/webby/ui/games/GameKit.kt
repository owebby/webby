package com.owebby.webby.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.SlowMotionVideo
import com.owebby.webby.ui.components.BigButton
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale
import com.owebby.webby.audio.Sfx
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Word
import com.owebby.webby.data.Content
import com.owebby.webby.ui.theme.W

/** Hal-hal yang dibutuhkan semua permainan. */
class PlayCtx(
    val speaker: Speaker,
    val sfx: Sfx,
    val showTranslation: Boolean,
    /** Catat hasil per kata (benar di percobaan pertama / salah) untuk Ulangi Kata & laporan. */
    val record: (Word, Boolean) -> Unit = { _, _ -> },
) {
    fun praise(prefix: String? = null) {
        sfx.play(Sfx.Kind.CORRECT)
        val p = Content.praise.random()
        speaker.speak(if (prefix != null) "$prefix. $p" else p)
    }

    fun tryAgain() {
        sfx.play(Sfx.Kind.WRONG)
        speaker.speak(Content.tryAgain.random())
    }

    /** Soal pertama: petunjuk Indonesia dulu, lalu teks Inggris. Soal berikutnya: Inggris saja. */
    fun ask(first: Boolean, hintId: String, en: String) {
        if (first) speaker.hintThen(hintId, en) else speaker.speak(en)
    }

    fun tap() = sfx.play(Sfx.Kind.TAP, 0.4f)
}

/** Animasi "pop" saat jawaban benar. */
@Composable
fun popScale(active: Boolean): Float {
    val v by animateFloatAsState(
        if (active) 1.06f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pop",
    )
    return v
}

/** Kotak petunjuk berbahasa Indonesia di atas soal. */
@Composable
fun Instruction(text: String) {
    Text(
        text,
        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
        color = W.Sub,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    )
}

/** Tombol dengar (normal) dan pelan. */
@Composable
fun SpeakRow(onSpeak: () -> Unit, onSlow: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BigButton(
            "Dengar", onSpeak, Modifier.weight(1f),
            color = W.PurpleSoft, textColor = W.Purple, icon = Icons.AutoMirrored.Rounded.VolumeUp,
        )
        BigButton(
            "Pelan", onSlow, Modifier.weight(1f),
            color = W.PurpleSoft, textColor = W.Purple, icon = Icons.Rounded.SlowMotionVideo,
        )
    }
}

enum class TileState { IDLE, RIGHT, WRONG, USED }

/** Ubin teks yang bisa diketuk (huruf / kata). */
@Composable
fun TextTile(
    text: String,
    state: TileState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: Int = 22,
) {
    val (bg, border, fg) = when (state) {
        TileState.IDLE -> Triple(W.Card, W.Line, W.Ink)
        TileState.RIGHT -> Triple(W.GreenSoft, W.Green, W.Ink)
        TileState.WRONG -> Triple(W.RedSoft, W.Red, W.Ink)
        TileState.USED -> Triple(W.Bg, W.Bg, Color.Transparent)
    }
    Box(
        modifier
            .scale(popScale(state == TileState.RIGHT))
            .shadow(if (state == TileState.USED) 0.dp else 2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(2.dp, border, RoundedCornerShape(16.dp))
            .clickable(enabled = state != TileState.USED, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = fontSize.sp, fontWeight = FontWeight.ExtraBold, color = fg)
    }
}

/** FlowRow sederhana (rata tengah) tanpa API eksperimental. */
@Composable
fun SimpleFlow(modifier: Modifier = Modifier, spacing: Dp = 8.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val sp = spacing.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(loose) }
        val rows = mutableListOf<List<Placeable>>()
        var cur = mutableListOf<Placeable>()
        var w = 0
        placeables.forEach { p ->
            if (cur.isNotEmpty() && w + sp + p.width > constraints.maxWidth) {
                rows += cur; cur = mutableListOf(); w = 0
            }
            w += (if (cur.isEmpty()) 0 else sp) + p.width
            cur += p
        }
        if (cur.isNotEmpty()) rows += cur
        val heights = rows.map { r -> r.maxOf { it.height } }
        val total = heights.sum() + sp * (rows.size - 1).coerceAtLeast(0)
        layout(constraints.maxWidth, total.coerceAtLeast(constraints.minHeight)) {
            var y = 0
            rows.forEachIndexed { ri, r ->
                val rowW = r.sumOf { it.width } + sp * (r.size - 1)
                var x = ((constraints.maxWidth - rowW) / 2).coerceAtLeast(0)
                r.forEach { it.placeRelative(x, y); x += it.width + sp }
                y += heights[ri] + sp
            }
        }
    }
}
