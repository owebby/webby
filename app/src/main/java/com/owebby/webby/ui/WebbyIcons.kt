package com.owebby.webby.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Sailing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.owebby.webby.R
import com.owebby.webby.data.Activity
import com.owebby.webby.data.Level
import com.owebby.webby.data.Profile
import kotlin.math.abs

/*
 * Ikon UI Webby: Material Icons (Rounded) — standar yang sama dengan Ruangcamp,
 * menggantikan emoji di seluruh antarmuka.
 */

val Level.icon: ImageVector
    get() = when (this) {
        Level.LITTLE -> Icons.Rounded.ChildCare
        Level.EXPLORER -> Icons.Rounded.Explore
        Level.STAR -> Icons.Rounded.EmojiEvents
    }

val Activity.icon: ImageVector
    get() = when (this) {
        Activity.FLASHCARDS -> Icons.Rounded.Style
        Activity.LISTEN -> Icons.Rounded.Hearing
        Activity.MEMORY -> Icons.Rounded.Extension
        Activity.PICTURE -> Icons.Rounded.Abc
        Activity.SPELL -> Icons.Rounded.Spellcheck
        Activity.SENTENCE -> Icons.Rounded.Reorder
        Activity.SPEAK -> Icons.Rounded.Mic
        Activity.STORY -> Icons.AutoMirrored.Rounded.MenuBook
        Activity.REVIEW -> Icons.Rounded.Autorenew
    }

fun topicIcon(key: String): ImageVector = when (key) {
    "animals" -> Icons.Rounded.Pets
    "colors" -> Icons.Rounded.Palette
    "numbers" -> Icons.Rounded.Numbers
    "fruits" -> Icons.Rounded.ShoppingBasket
    "food" -> Icons.Rounded.Restaurant
    "body" -> Icons.Rounded.Face
    "family" -> Icons.Rounded.FamilyRestroom
    "home" -> Icons.Rounded.Home
    "school" -> Icons.Rounded.School
    "clothes" -> Icons.Rounded.Checkroom
    "transport" -> Icons.Rounded.DirectionsCar
    "actions" -> Icons.Rounded.DirectionsRun
    "abc" -> Icons.Rounded.SortByAlpha
    "feelings" -> Icons.Rounded.EmojiEmotions
    "greetings" -> Icons.Rounded.Forum
    "time" -> Icons.Rounded.Schedule
    "places" -> Icons.Rounded.Place
    "jobs" -> Icons.Rounded.Work
    else -> Icons.Rounded.Park
}

/**
 * Ilustrasi topik pilihan Noisy (res/drawable-nodpi/topic_*.webp).
 * Semua 19 topik sudah punya ilustrasi; null -> ikon Material [topicIcon] sebagai cadangan topik baru.
 */
fun topicArt(key: String): Int? = when (key) {
    "animals" -> R.drawable.topic_animals
    "colors" -> R.drawable.topic_colors
    "numbers" -> R.drawable.topic_numbers
    "fruits" -> R.drawable.topic_fruits
    "food" -> R.drawable.topic_food
    "body" -> R.drawable.topic_body
    "family" -> R.drawable.topic_family
    "home" -> R.drawable.topic_home
    "school" -> R.drawable.topic_school
    "clothes" -> R.drawable.topic_clothes
    "transport" -> R.drawable.topic_transport
    "actions" -> R.drawable.topic_actions
    "nature" -> R.drawable.topic_nature
    "abc" -> R.drawable.topic_abc
    "feelings" -> R.drawable.topic_feelings
    "greetings" -> R.drawable.topic_greetings
    "time" -> R.drawable.topic_time
    "places" -> R.drawable.topic_places
    "jobs" -> R.drawable.topic_jobs
    else -> null
}

/** Warna latar lembut avatar (avatar = emoji hewan). */
val AvatarColors: List<Color> = listOf(
    Color(0xFF6C4BE0), Color(0xFFFF7A59), Color(0xFF2EB67D), Color(0xFF2F80ED),
    Color(0xFFF2A100), Color(0xFFE84393), Color(0xFF00A8A8), Color(0xFF8E5A3C),
)

fun avatarColor(p: Profile): Color {
    val i = p.avatar.toIntOrNull() ?: abs(p.avatar.hashCode())
    return AvatarColors[i % AvatarColors.size].copy(alpha = 0.18f)
}

/** Stiker hadiah: ikon dalam lingkaran berwarna; diketuk = dibacakan namanya. */
data class Sticker(val icon: ImageVector, val name: String, val color: Color)

val Stickers: List<Sticker> = listOf(
    Sticker(Icons.Rounded.Pets, "paw", Color(0xFF8E5A3C)),
    Sticker(Icons.Rounded.Star, "star", Color(0xFFF2A100)),
    Sticker(Icons.Rounded.Favorite, "heart", Color(0xFFE84393)),
    Sticker(Icons.Rounded.WbSunny, "sun", Color(0xFFFFB300)),
    Sticker(Icons.Rounded.NightsStay, "moon", Color(0xFF3D3B8E)),
    Sticker(Icons.Rounded.Cloud, "cloud", Color(0xFF5DADE2)),
    Sticker(Icons.Rounded.Waves, "wave", Color(0xFF2F80ED)),
    Sticker(Icons.Rounded.LocalFlorist, "flower", Color(0xFFFF7A9C)),
    Sticker(Icons.Rounded.Park, "tree", Color(0xFF2EB67D)),
    Sticker(Icons.Rounded.Forest, "forest", Color(0xFF1E8449)),
    Sticker(Icons.Rounded.Spa, "lotus", Color(0xFFC06CF0)),
    Sticker(Icons.Rounded.Cake, "cake", Color(0xFFFF7A59)),
    Sticker(Icons.Rounded.Icecream, "ice cream", Color(0xFFF48FB1)),
    Sticker(Icons.Rounded.LocalPizza, "pizza", Color(0xFFE67E22)),
    Sticker(Icons.Rounded.Toys, "toy", Color(0xFF00A8A8)),
    Sticker(Icons.Rounded.SportsSoccer, "soccer ball", Color(0xFF34495E)),
    Sticker(Icons.Rounded.SportsBasketball, "basketball", Color(0xFFE67E22)),
    Sticker(Icons.Rounded.DirectionsBike, "bicycle", Color(0xFF27AE60)),
    Sticker(Icons.Rounded.Sailing, "sailboat", Color(0xFF2F80ED)),
    Sticker(Icons.Rounded.Flight, "airplane", Color(0xFF5D6D7E)),
    Sticker(Icons.Rounded.RocketLaunch, "rocket", Color(0xFF6C4BE0)),
    Sticker(Icons.Rounded.Anchor, "anchor", Color(0xFF1F618D)),
    Sticker(Icons.Rounded.Diamond, "diamond", Color(0xFF00A8A8)),
    Sticker(Icons.Rounded.Bolt, "lightning", Color(0xFFF2A100)),
    Sticker(Icons.Rounded.AutoAwesome, "sparkle", Color(0xFFC06CF0)),
    Sticker(Icons.Rounded.MusicNote, "music", Color(0xFFE84393)),
    Sticker(Icons.Rounded.Brush, "brush", Color(0xFFFF7A59)),
    Sticker(Icons.Rounded.Lightbulb, "light bulb", Color(0xFFF2A100)),
    Sticker(Icons.Rounded.Celebration, "party", Color(0xFF6C4BE0)),
    Sticker(Icons.Rounded.EmojiEvents, "trophy", Color(0xFFD4A017)),
)
