package com.owebby.webby.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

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

private val typography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = W.Ink),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = W.Ink),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold, color = W.Ink),
    bodyLarge = TextStyle(fontSize = 16.sp, color = W.Ink),
    bodyMedium = TextStyle(fontSize = 14.sp, color = W.Sub),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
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
