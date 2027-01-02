package com.zentra.mediaplayer.player

import android.media.audiofx.Equalizer

/** Android system equalizer. Availability and band count depend on the device audio engine. */
class EqualizerManager {
    private var equalizer: Equalizer? = null
    fun attach(audioSessionId: Int) {
        close()
        equalizer = try { Equalizer(0, audioSessionId).apply { enabled = true } }
        catch (_: Exception) { null }
    }
    fun bandCount(): Int = equalizer?.numberOfBands?.toInt() ?: 0
    fun bandRange(): Pair<Int, Int>? = equalizer?.bandLevelRange?.let {
        it[0].toInt() to it[1].toInt()
    }
    fun setBand(band: Int, levelMb: Int) {
        val eq = equalizer ?: return
        if (band in 0 until eq.numberOfBands.toInt()) {
            val range = eq.bandLevelRange
            eq.setBandLevel(band.toShort(),
                levelMb.coerceIn(range[0].toInt(), range[1].toInt()).toShort())
        }
    }
    fun close() {
        try { equalizer?.release() } catch (_: Exception) { }
        equalizer = null
    }
}
