package com.owebby.webby

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Activity
import com.owebby.webby.data.Content
import com.owebby.webby.data.Store
import com.owebby.webby.ui.components.TopBar
import com.owebby.webby.ui.games.FlashcardsGame
import com.owebby.webby.ui.games.ListenGame
import com.owebby.webby.ui.games.MemoryGame
import com.owebby.webby.ui.games.PictureGame
import com.owebby.webby.ui.games.PlayCtx
import com.owebby.webby.ui.games.SentenceGame
import com.owebby.webby.ui.games.SpeakGame
import com.owebby.webby.ui.games.SpellGame
import com.owebby.webby.ui.screens.EditProfileScreen
import com.owebby.webby.ui.screens.HomeScreen
import com.owebby.webby.ui.screens.ParentGateScreen
import com.owebby.webby.ui.screens.ParentScreen
import com.owebby.webby.ui.screens.ProfilesScreen
import com.owebby.webby.ui.screens.ResultScreen
import com.owebby.webby.ui.screens.SleepScreen
import com.owebby.webby.ui.screens.StickersScreen
import com.owebby.webby.ui.screens.TopicScreen
import com.owebby.webby.ui.theme.W

/** Daftar layar. Navigasi = tumpukan sederhana (tanpa library navigasi). */
sealed interface Screen {
    data object Profiles : Screen
    data class EditProfile(val id: String?, val firstRun: Boolean = false) : Screen
    data object Home : Screen
    data class TopicS(val key: String) : Screen
    data class Play(val key: String, val activity: Activity, val nonce: Long = System.nanoTime()) : Screen
    data class Result(val key: String, val activity: Activity, val stars: Int, val newStickers: Int) : Screen
    data object Stickers : Screen
    data class Gate(val then: Screen) : Screen
    data object Parent : Screen
}

@Composable
fun WebbyApp(store: Store, speaker: Speaker) {
    val context = LocalContext.current
    val recognizer = remember { Speaker.recognizerAvailable(context) }
    val stack = remember {
        mutableStateListOf<Screen>(
            if (store.profiles.isEmpty()) Screen.EditProfile(null, firstRun = true) else Screen.Profiles
        )
    }
    var currentId by remember { mutableStateOf<String?>(null) }
    var greetedId by remember { mutableStateOf<String?>(null) } // sapaan "Hello" hanya sekali per profil
    val profile = store.profile(currentId)

    SideEffect { speaker.slowByDefault = store.settings.slowSpeech }

    fun go(s: Screen) = stack.add(s)
    fun back() {
        speaker.stop()
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
    fun resetTo(vararg s: Screen) {
        stack.clear(); stack.addAll(s)
    }
    /** Ganti layar teratas (mis. Play -> Result) supaya tombol kembali tidak masuk ke permainan lagi. */
    fun replaceTop(s: Screen) {
        stack.removeAt(stack.lastIndex); stack.add(s)
    }

    BackHandler(enabled = stack.size > 1) { back() }

    val top = stack.last()
    val sleeping = store.isOverLimit && top !is Screen.Gate && top !is Screen.Parent && top !is Screen.EditProfile

    Column(
        Modifier
            .fillMaxSize()
            .background(W.Bg)
            .safeDrawingPadding()
    ) {
        if (sleeping) {
            SideEffect { speaker.stop() }
            SleepScreen(onParent = { go(Screen.Gate(Screen.Parent)) })
            return@Column
        }
        AnimatedContent(
            targetState = top,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen",
        ) { screen ->
            when (screen) {
                Screen.Profiles -> ProfilesScreen(
                    store,
                    onPick = { currentId = it.id; go(Screen.Home) },
                    onAdd = { go(Screen.Gate(Screen.EditProfile(null))) },
                    onParent = { go(Screen.Gate(Screen.Parent)) },
                )

                is Screen.EditProfile -> {
                    val existing = store.profile(screen.id)
                    EditProfileScreen(
                        existing = existing,
                        firstRun = screen.firstRun,
                        onSave = { name, avatar, level ->
                            if (existing == null) {
                                val p = store.addProfile(name, avatar, level)
                                if (screen.firstRun) {
                                    currentId = p.id
                                    resetTo(Screen.Profiles, Screen.Home)
                                } else back()
                            } else {
                                store.updateProfile(existing.copy(name = name, avatar = avatar, level = level))
                                back()
                            }
                        },
                        onDelete = if (existing == null) null else { ->
                            store.deleteProfile(existing.id)
                            if (currentId == existing.id) currentId = null
                            if (store.profiles.isEmpty()) resetTo(Screen.EditProfile(null, firstRun = true))
                            else back()
                        },
                        onBack = if (screen.firstRun) null else ({ back() }),
                    )
                }

                Screen.Home -> profile?.let { p ->
                    HomeScreen(
                        store, p, speaker,
                        greet = greetedId != p.id,
                        onGreeted = { greetedId = p.id },
                        onTopic = { go(Screen.TopicS(it.key)) },
                        onStickers = { go(Screen.Stickers) },
                        onSwitch = { resetTo(Screen.Profiles) },
                        onInstallVoice = {
                            runCatching { context.startActivity(speaker.installVoiceIntent()) }
                        },
                    )
                } ?: ProfilesFallback { resetTo(Screen.Profiles) }

                is Screen.TopicS -> profile?.let { p ->
                    TopicScreen(
                        store, p, Content.topic(screen.key), recognizer,
                        onPlay = { go(Screen.Play(screen.key, it)) },
                        onBack = { back() },
                    )
                } ?: ProfilesFallback { resetTo(Screen.Profiles) }

                is Screen.Play -> profile?.let { p ->
                    val topic = Content.topic(screen.key)
                    val ctx = PlayCtx(speaker, store.settings.showTranslation)
                    val finish: (Int) -> Unit = { stars ->
                        val newStickers = store.recordResult(p.id, topic.key, screen.activity, stars)
                        replaceTop(Screen.Result(topic.key, screen.activity, stars, newStickers))
                    }
                    Column(Modifier.fillMaxSize()) {
                        TopBar("${screen.activity.emoji}  ${screen.activity.title}", { back() })
                        when (screen.activity) {
                            Activity.FLASHCARDS -> FlashcardsGame(topic, ctx, finish)
                            Activity.LISTEN -> ListenGame(topic, p.level, ctx, finish)
                            Activity.MEMORY -> MemoryGame(topic, p.level, ctx, finish)
                            Activity.PICTURE -> PictureGame(topic, ctx, finish)
                            Activity.SPELL -> SpellGame(topic, p.level, ctx, finish)
                            Activity.SENTENCE -> SentenceGame(topic, ctx, finish)
                            Activity.SPEAK -> SpeakGame(topic, ctx, finish)
                        }
                    }
                } ?: ProfilesFallback { resetTo(Screen.Profiles) }

                is Screen.Result -> ResultScreen(
                    stars = screen.stars,
                    newStickers = screen.newStickers,
                    speaker = speaker,
                    onAgain = { replaceTop(Screen.Play(screen.key, screen.activity)) },
                    onDone = { back() },
                )

                Screen.Stickers -> profile?.let { p ->
                    StickersScreen(store, p, speaker, onBack = { back() })
                } ?: ProfilesFallback { resetTo(Screen.Profiles) }

                is Screen.Gate -> ParentGateScreen(
                    onPass = { replaceTop(screen.then) },
                    onBack = { back() },
                )

                Screen.Parent -> ParentScreen(
                    store,
                    onEditProfile = { go(Screen.EditProfile(it?.id)) },
                    onBack = { back() },
                )
            }
        }
    }
}

/** Pengaman: kalau profil aktif hilang (mis. dihapus), kembali ke pemilihan profil. */
@Composable
private fun ProfilesFallback(onReset: () -> Unit) {
    SideEffect { onReset() }
}
