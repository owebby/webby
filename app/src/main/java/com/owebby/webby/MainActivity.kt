package com.owebby.webby

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.owebby.webby.audio.Sfx
import com.owebby.webby.audio.Speaker
import com.owebby.webby.data.Store
import com.owebby.webby.ui.theme.WebbyTheme

class MainActivity : ComponentActivity() {

    private lateinit var store: Store
    private lateinit var speaker: Speaker
    private lateinit var sfx: Sfx

    // Penghitung waktu main (untuk batas harian). Hanya jalan saat app tampil di layar.
    private val handler = Handler(Looper.getMainLooper())
    private var ticks = 0
    private val tick = object : Runnable {
        override fun run() {
            store.addUsage(1_000L)
            if (++ticks % 15 == 0) store.persistUsage()
            handler.postDelayed(this, 1_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        store = Store(applicationContext)
        speaker = Speaker(applicationContext)
        sfx = Sfx(applicationContext)
        setContent {
            WebbyTheme {
                WebbyApp(store, speaker, sfx)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(tick, 1_000L)
    }

    override fun onPause() {
        handler.removeCallbacks(tick)
        store.persistUsage()
        speaker.stop()
        super.onPause()
    }

    override fun onDestroy() {
        speaker.shutdown()
        sfx.release()
        super.onDestroy()
    }
}
