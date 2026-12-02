package com.owebby.webby.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.owebby.webby.R

/** Efek suara pendek (dibuat sendiri, tersimpan di res/raw). */
class Sfx(context: Context) {

    enum class Kind { CORRECT, WRONG, STAR, TAP, FLIP }

    /** Diatur dari pengaturan orang tua. */
    var enabled: Boolean = true

    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val ids: Map<Kind, Int> = mapOf(
        Kind.CORRECT to pool.load(context, R.raw.sfx_correct, 1),
        Kind.WRONG to pool.load(context, R.raw.sfx_wrong, 1),
        Kind.STAR to pool.load(context, R.raw.sfx_star, 1),
        Kind.TAP to pool.load(context, R.raw.sfx_tap, 1),
        Kind.FLIP to pool.load(context, R.raw.sfx_flip, 1),
    )

    fun play(kind: Kind, volume: Float = 0.6f) {
        if (!enabled) return
        ids[kind]?.let { pool.play(it, volume, volume, 1, 0, 1f) }
    }

    fun release() = pool.release()
}
