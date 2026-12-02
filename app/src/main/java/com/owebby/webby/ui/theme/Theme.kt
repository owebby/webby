package com.owebby.webby.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.owebby.webby.R

/** Font utama — sama dengan Ruangcamp (file .ttf identik). */
val JakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

/** Palet Webby — satu sumber warna untuk seluruh app. */
object W {
    val Bg = Color(0xFFF4F7FF)
    val Card = Color(0xFFFFFFFF)
    val Line = Color(0xFFE3E6F3)
    val Purple = Color(0xFF6C4BE0)
    val PurpleDark = Color(0xFF4A3399)
    val PurpleSoft = Color(0xFFEDE7FF)
    val Ink = Color(0xFF1E1B3A)
    val Sub = Color(0xFF6B6886)
    val Yellow = Color(0xFFFFD54F)
    val Star = Color(0xFFFFB300)
    val Green = Color(0xFF2EB67D)
    val GreenSoft = Color(0xFFDDF6EA)
    val Red = Color(0xFFFF5C5C)
    val RedSoft = Color(0xFFFFE3E3)
    val Locked = Color(0xFFD9DCE8)
}

private fun jk(size: Int, weight: FontWeight, color: androidx.compose.ui.graphics.Color = W.Ink) =
    TextStyle(fontFamily = JakartaSans, fontSize = size.sp, fontWeight = weight, color = color)

// Semua gaya teks memakai Plus Jakarta Sans. Text() tanpa style mewarisi bodyLarge.
private val typography = Typography(
    headlineLarge = jk(30, FontWeight.ExtraBold),
    headlineMedium = jk(24, FontWeight.ExtraBold),
    headlineSmall = jk(22, FontWeight.Bold),
    titleLarge = jk(20, FontWeight.Bold),
    titleMedium = jk(17, FontWeight.Bold),
    titleSmall = jk(15, FontWeight.SemiBold),
    bodyLarge = jk(16, FontWeight.Medium),
    bodyMedium = jk(14, FontWeight.Medium, W.Sub),
    bodySmall = jk(12, FontWeight.Medium, W.Sub),
    labelLarge = jk(16, FontWeight.Bold),
    labelMedium = jk(14, FontWeight.SemiBold),
    labelSmall = jk(12, FontWeight.SemiBold),
)

@Composable
fun WebbyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = W.Purple,
            onPrimary = Color.White,
            secondary = W.Yellow,
            background = W.Bg,
            surface = W.Card,
            onSurface = W.Ink,
            error = W.Red,
        ),
        typography = typography,
        content = content,
    )
}
