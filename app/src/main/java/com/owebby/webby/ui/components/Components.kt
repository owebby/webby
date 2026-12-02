package com.owebby.webby.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owebby.webby.data.Profile
import com.owebby.webby.data.Word
import com.owebby.webby.ui.Sticker
import com.owebby.webby.data.Content
import com.owebby.webby.ui.avatarColor
import com.owebby.webby.ui.topicArt
import com.owebby.webby.ui.topicArtFullBleed
import com.owebby.webby.ui.topicIcon
import com.owebby.webby.ui.theme.W
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class Mood { HAPPY, CHEER, SLEEPY }

/** Maskot Webby (laba-laba ungu), digambar dengan Canvas, bergoyang pelan. */
@Composable
fun Mascot(size: Dp, mood: Mood = Mood.HAPPY, modifier: Modifier = Modifier) {
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "bobv",
    )
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 108f
        fun p(x: Float, y: Float) = Offset(x * k, (y + bob * 2f) * k)
        val ink = Color(0xFF1E1B3A)
        val legColor = Color(0xFF4A3399)
        // benang
        drawLine(legColor, Offset(54 * k, 0f), p(54f, 34f), strokeWidth = 2 * k)
        // kaki
        val legs = listOf(
            floatArrayOf(38f, 50f, 28f, 42f, 24f, 48f), floatArrayOf(36f, 58f, 26f, 56f, 22f, 62f),
            floatArrayOf(37f, 65f, 28f, 70f, 26f, 77f), floatArrayOf(41f, 71f, 35f, 79f, 36f, 85f),
        )
        legs.forEach { l ->
            for (side in listOf(1f, -1f)) {
                fun x(v: Float) = if (side > 0) v else 108f - v
                val path = Path().apply {
                    moveTo(p(x(l[0]), l[1]).x, p(x(l[0]), l[1]).y)
                    quadraticBezierTo(p(x(l[2]), l[3]).x, p(x(l[2]), l[3]).y, p(x(l[4]), l[5]).x, p(x(l[4]), l[5]).y)
                }
                drawPath(path, legColor, style = Stroke(width = 3.5f * k, cap = StrokeCap.Round))
            }
        }
        // badan
        drawOval(W.Purple, topLeft = p(32f, 34f), size = Size(44 * k, 46 * k))
        // mata
        val eyeOpen = mood != Mood.SLEEPY
        listOf(46f, 62f).forEach { ex ->
            if (eyeOpen) {
                drawCircle(Color.White, 7 * k, p(ex, 46f))
                drawCircle(ink, 3.5f * k, p(ex + 1f, 47f))
                drawCircle(Color.White, 1.2f * k, p(ex + 2f, 45.5f))
            } else {
                val path = Path().apply {
                    moveTo(p(ex - 5, 47f).x, p(ex - 5, 47f).y)
                    quadraticBezierTo(p(ex, 50f).x, p(ex, 50f).y, p(ex + 5, 47f).x, p(ex + 5, 47f).y)
                }
                drawPath(path, ink, style = Stroke(width = 2.2f * k, cap = StrokeCap.Round))
            }
        }
        // pipi
        drawCircle(Color(0xFFFF8FB1), 3.5f * k, p(41f, 60f))
        drawCircle(Color(0xFFFF8FB1), 3.5f * k, p(67f, 60f))
        // mulut
        when (mood) {
            Mood.CHEER -> drawOval(ink, topLeft = p(49f, 58f), size = Size(10 * k, 8 * k))
            else -> {
                val path = Path().apply {
                    moveTo(p(48f, 61f).x, p(48f, 61f).y)
                    quadraticBezierTo(p(54f, 67f).x, p(54f, 67f).y, p(60f, 61f).x, p(60f, 61f).y)
                }
                drawPath(path, ink, style = Stroke(width = 2.5f * k, cap = StrokeCap.Round))
            }
        }
    }
}

/** Gambar sebuah kata: emoji/angka, atau lingkaran warna untuk topik Colors. */
@Composable
fun Pic(word: Word, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        val sw = word.swatch
        if (sw != null) {
            Box(
                Modifier
                    .size(size * 0.78f)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(sw))
                    .border(2.dp, W.Line, CircleShape)
            )
        } else {
            // Teks (angka, huruf "Aa", hari "Mon") vs emoji: ukuran font disesuaikan panjangnya.
            val isText = word.pic.all { it.isLetterOrDigit() }
            val k = when {
                !isText -> 0.68f
                word.pic.length <= 2 -> 0.6f
                else -> 0.36f
            }
            Text(
                word.pic,
                fontSize = (size.value * k).sp,
                fontWeight = FontWeight.ExtraBold,
                color = W.Purple,
                textAlign = TextAlign.Center,
                lineHeight = (size.value * 0.8f).sp,
            )
        }
    }
}

/** Tombol utama besar berwarna. */
@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = W.Purple,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val bg = if (enabled) color else W.Locked
    val fg = if (enabled) textColor else W.Sub
    Row(
        modifier
            .height(58.dp)
            .shadow(if (enabled) 3.dp else 0.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = fg, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Tombol bulat berisi ikon (speaker, kunci, navigasi kartu, dll). */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    bg: Color = W.Card,
    tint: Color = W.Ink,
) {
    Box(
        modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** Bilah atas. Tombol kembali = chevron kiri polos, seperti Ruangcamp. */
@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(start = if (onBack != null) 4.dp else 20.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.ChevronLeft, "Kembali", tint = W.Ink, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.width(2.dp))
        }
        Text(
            title,
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
fun StarRow(count: Int, max: Int = 3, size: Dp = 20.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        repeat(max) { i ->
            Icon(
                Icons.Rounded.Star, null,
                tint = if (i < count) W.Star else W.Locked,
                modifier = Modifier.size(size),
            )
        }
    }
}

/** Pil kecil: ikon + angka (bintang, streak). */
@Composable
fun Chip(text: String, icon: ImageVector? = null, tint: Color = W.Star, bg: Color = W.Card) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, W.Line, RoundedCornerShape(50))
            .padding(start = if (icon != null) 8.dp else 12.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = W.Ink)
    }
}

/** Avatar anak: emoji hewan dalam lingkaran berlatar lembut. */
@Composable
fun Avatar(profile: Profile, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColor(profile)),
        contentAlignment = Alignment.Center,
    ) {
        Text(Content.avatarOf(profile.avatar), fontSize = (size.value * 0.56f).sp)
    }
}

/** Ilustrasi topik (gambar dari Noisy), atau ikon Material kalau belum ada. */
@Composable
fun TopicArt(key: String, size: Dp, modifier: Modifier = Modifier, bg: Color = Color.White) {
    val art = topicArt(key)
    val full = topicArtFullBleed(key)
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (full) Color.Transparent else bg),
        contentAlignment = Alignment.Center,
    ) {
        if (art != null) {
            Image(
                painterResource(art), null,
                contentScale = ContentScale.Crop,
                modifier = if (full) Modifier.size(size).scale(1.12f) else Modifier.size(size * 0.74f),
            )
        } else {
            Icon(topicIcon(key), null, tint = W.Purple, modifier = Modifier.size(size * 0.5f))
        }
    }
}

/** Stiker: ikon putih dalam lingkaran berwarna (abu-abu kalau masih terkunci). */
@Composable
fun StickerBadge(sticker: Sticker, size: Dp, unlocked: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(if (unlocked) sticker.color else W.Locked),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            sticker.icon, if (unlocked) sticker.name else null,
            tint = if (unlocked) Color.White else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

/** Motif jaring laba-laba untuk punggung kartu memory (identitas Webby). */
@Composable
fun WebPattern(modifier: Modifier = Modifier, color: Color = Color.White.copy(alpha = 0.55f)) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension * 0.42f
        val spokes = 8
        val stroke = 1.6.dp.toPx()
        for (i in 0 until spokes) {
            val ang = (Math.PI * 2 * i / spokes).toFloat()
            drawLine(color, c, Offset(c.x + r * cos(ang), c.y + r * sin(ang)), stroke)
        }
        for (ring in 1..3) {
            val rr = r * ring / 3f
            val path = Path()
            for (i in 0..spokes) {
                val ang = (Math.PI * 2 * i / spokes).toFloat()
                val pt = Offset(c.x + rr * cos(ang), c.y + rr * sin(ang))
                if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(path, color, style = Stroke(stroke))
        }
    }
}

/** Bilah kemajuan ronde. */
@Composable
fun RoundProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    val frac = if (total == 0) 0f else done.toFloat() / total
    Box(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(50))
            .background(W.Line)
    ) {
        Box(
            Modifier
                .fillMaxWidth(frac)
                .height(12.dp)
                .clip(RoundedCornerShape(50))
                .background(W.Green)
        )
    }
}

/** Animasi "geleng" untuk jawaban salah. Panggil shake() lalu pasang modifier offset. */
class Shaker {
    val anim = Animatable(0f)
    suspend fun shake() {
        for (v in listOf(14f, -12f, 9f, -6f, 3f, 0f)) anim.animateTo(v, tween(45))
    }
}

@Composable
fun rememberShaker() = remember { Shaker() }

fun Modifier.shakeWith(s: Shaker) = this.offset { IntOffset(s.anim.value.roundToInt(), 0) }
