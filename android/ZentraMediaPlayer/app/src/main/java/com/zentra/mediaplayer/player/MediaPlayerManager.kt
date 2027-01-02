package com.zentra.mediaplayer.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/** Owns the ExoPlayer instance. Call release() when the Activity is destroyed. */
class MediaPlayerManager(context: Context) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()
    fun play(uri: Uri) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = true
    }
    fun togglePlayback() {
        if (player.isPlaying) player.pause() else player.play()
    }
    fun release() = player.release()
    fun addListener(listener: Player.Listener) = player.addListener(listener)
    fun removeListener(listener: Player.Listener) = player.removeListener(listener)
}
