package com.zentra.mediaplayer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.zentra.mediaplayer.player.EqualizerManager
import com.zentra.mediaplayer.player.MediaPlayerManager

class MainActivity : ComponentActivity() {
    private lateinit var media: MediaPlayerManager
    private val equalizer = EqualizerManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        media = MediaPlayerManager(this)
        setContent { ZentraApp(media, equalizer) }
    }

    override fun onDestroy() {
        equalizer.close()
        media.release()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZentraApp(media: MediaPlayerManager, equalizer: EqualizerManager) {
    var selectedName by remember { mutableStateOf("No media selected") }
    var playing by remember { mutableStateOf(false) }
    var eqReady by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedName = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected media"
            media.play(uri)
            playing = true
            equalizer.attach(media.player.audioSessionId)
            eqReady = equalizer.bandCount() > 0
        }
    }

    DisposableEffect(media) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }
        }
        media.addListener(listener)
        onDispose { media.removeListener(listener) }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = { TopAppBar(title = { Text("Zentra Media Player") }) }) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("One player. Your media. Your control.", style = MaterialTheme.typography.titleMedium)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("NOW PLAYING", style = MaterialTheme.typography.labelMedium)
                        Text(selectedName, style = MaterialTheme.typography.titleLarge)
                        AndroidView(
                            factory = { context -> PlayerView(context).apply { player = media.player; useController = true } },
                            update = { it.player = media.player },
                            modifier = Modifier.fillMaxWidth().height(210.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { media.togglePlayback(); playing = media.player.isPlaying },
                                enabled = selectedName != "No media selected"
                            ) {
                                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play or pause")
                            }
                            Text(if (playing) "Playing" else "Paused / stopped")
                        }
                        Button(onClick = { picker.launch(arrayOf("audio/*", "video/*")) }) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Choose audio or video")
                        }
                    }
                }
                Text("EQUALIZER", style = MaterialTheme.typography.titleMedium)
                Text(if (eqReady) "Device equalizer is active. Adjust available bands below."
                    else "Select media first. Equalizer availability depends on your Android device.")
                if (eqReady) {
                    val count = equalizer.bandCount()
                    val range = equalizer.bandRange() ?: (-1500 to 1500)
                    repeat(count) { band ->
                        var level by remember(band) { mutableFloatStateOf(0f) }
                        Text("Band ${band + 1}: ${level.toInt()} dB")
                        Slider(
                            value = level,
                            onValueChange = { level = it; equalizer.setBand(band, (it * 100).toInt()) },
                            valueRange = (range.first / 100f)..(range.second / 100f)
                        )
                    }
                }
                HorizontalDivider()
                Text("PLANNED MODULES", style = MaterialTheme.typography.titleMedium)
                FeatureRow("Audio tools", "MP3/WAV trimming, splitting and export")
                FeatureRow("Video tools", "Video trimming, splitting and export")
                FeatureRow("Noise reduction", "Live and recorded-media denoising")
                FeatureRow("Advanced audio", "Voice clarity, limiter, compressor and presets")
                FeatureRow("Extended formats", "Additional codec support subject to licensing and device compatibility")
                Text("Starter build: editing and denoising modules are not implemented yet.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun FeatureRow(title: String, detail: String) {
    ListItem(headlineContent = { Text(title) }, supportingContent = { Text(detail) })
}
