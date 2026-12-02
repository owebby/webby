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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import com.owebby.webby.ui.AvatarColors
import com.owebby.webby.ui.Stickers
import com.owebby.webby.ui.icon
import com.owebby.webby.ui.topicIcon
import com.owebby.webby.ui.components.Avatar
import com.owebby.webby.ui.components.BigButton
import com.owebby.webby.ui.components.StickerBadge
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
            RoundIconButton(Icons.Rounded.Lock, "Orang tua", onParent, size = 44.dp, tint = W.Sub)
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
                        Avatar(p, 68.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(p.name, style = MaterialTheme.typography.titleLarge)
                        LevelLabel(p.level)
                        Spacer(Modifier.height(8.dp))
                        Chip("${store.totalStars(p.id)}", Icons.Rounded.Star)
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
    // avatar = emoji hewan; profil build #3 (indeks warna) dipetakan ke hewan
    var avatar by remember { mutableStateOf(existing?.avatar?.let { Content.avatarOf(it) } ?: Content.avatars.first()) }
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
                        "Halo! Aku Webby.\nAyo buat profil untuk si kecil.",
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
                        val sel = a == avatar
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(if (sel) W.PurpleSoft else W.Card)
                                .border(3.dp, if (sel) W.Purple else W.Line, CircleShape)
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
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (sel) W.Purple else W.Bg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(l.icon, null, tint = if (sel) Color.White else W.Sub, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            l.ages + " · " + Activity.entries.filter { it.minLevel == l }.joinToString { it.title },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (sel) Icon(Icons.Rounded.Check, "Dipilih", tint = W.Purple)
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
// Buku stiker
// ---------------------------------------------------------------------
@Composable
fun StickersScreen(store: Store, profile: Profile, speaker: Speaker, onBack: () -> Unit) {
    val unlocked = store.stickersUnlocked(profile.id)
    Column(Modifier.fillMaxSize()) {
        TopBar("Buku Stiker", onBack) { Chip("$unlocked/${Content.STICKER_COUNT}") }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text(
                "Kumpulkan ${Content.STARS_PER_STICKER} bintang untuk membuka 1 stiker.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))
            Stickers.withIndex().chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { (i, st) ->
                        val open = i < unlocked
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(W.Card)
                                .border(1.dp, W.Line, RoundedCornerShape(18.dp))
                                .clickable(enabled = open) { speaker.speak(st.name) }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            StickerBadge(st, 52.dp, open)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (open) st.name else "?",
                                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (open) W.Ink else W.Sub, maxLines = 1,
                            )
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Label level: ikon + nama level. */
@Composable
private fun LevelLabel(level: Level) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(level.icon, null, tint = W.Sub, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(level.title, style = MaterialTheme.typography.bodyMedium)
    }
}
