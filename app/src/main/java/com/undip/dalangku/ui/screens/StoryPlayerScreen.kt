package com.undip.dalangku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.data.model.AccessibilitySettings
import com.undip.dalangku.data.model.Scene
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.components.WaveformVisual
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.TealAccent
import kotlinx.coroutines.delay
import kotlin.math.max

/**
 * Layar pemutar adegan cerita.
 * - Anti-TalkBack: auto-play hanya jika autoVoiceGuide aktif dan TalkBack tidak aktif.
 * - WaveformVisual, progress bar, kontrol Play/Pause, Ulangi Adegan, Ulangi Instruksi.
 * - Tombol bawah: "Pilih tindakan" (jika ada choices) atau "Selesai".
 */
@Composable
fun StoryPlayerScreen(
    scene: Scene,
    audioPlayer: HybridAudioPlayer,
    settings: AccessibilitySettings,
    haptic: HapticFeedbackManager,
    onChooseAction: () -> Unit,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var progressFraction by remember { mutableFloatStateOf(0f) }
    var elapsedMs by remember { mutableLongStateOf(0L) }

    val hasChoices = scene.choices.isNotEmpty()
    val usesAssetAudio = scene.audioAsset.isNotBlank()
    val fallbackTotalMs = max(1000L, scene.durationSec * 1000L)

    // Auto-play hanya jika autoVoiceGuide aktif DAN TalkBack tidak aktif
    LaunchedEffect(scene.sceneId) {
        if (settings.autoVoiceGuide && !audioPlayer.isTalkBackEnabled()) {
            isPlaying = true
            elapsedMs = 0L
            progressFraction = 0f
            audioPlayer.playOrSpeak(
                audioAsset = scene.audioAsset,
                fallbackText = scene.text,
                speechRate = settings.speechRate
            )
        }
    }

    // Progress bar ticker
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(300L)
            if (usesAssetAudio) {
                val dur = max(1L, audioPlayer.durationMs.takeIf { it > 0 } ?: fallbackTotalMs)
                elapsedMs = audioPlayer.currentPositionMs
                progressFraction = (elapsedMs.toFloat() / dur).coerceIn(0f, 1f)
            } else {
                elapsedMs = (elapsedMs + 300L).coerceAtMost(fallbackTotalMs)
                progressFraction = (elapsedMs.toFloat() / fallbackTotalMs).coerceIn(0f, 1f)
            }
        }
    }

    // Callback & pembersihan saat keluar layar
    DisposableEffect(scene.sceneId) {
        audioPlayer.onPlaybackCompleted = {
            isPlaying = false
            progressFraction = 1f
        }
        onDispose {
            audioPlayer.onPlaybackCompleted = null
            audioPlayer.stopAll()
        }
    }

    fun formatTime(ms: Long): String {
        val sec = ms / 1000
        return "%d:%02d".format(sec / 60, sec % 60)
    }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = scene.headerLabel,
                showBackButton = true,
                onBackClick = {
                    audioPlayer.stopAll()
                    onBack()
                },
                showReadGuideButton = false
            )
        },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Teks narasi besar
            Text(
                text = scene.text,
                style = MaterialTheme.typography.bodyLarge,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )

            // Waveform visual
            WaveformVisual(isPlaying = isPlaying, height = 56.dp)

            // Progress bar + timer
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = TealAccent,
                    trackColor = DalangkuColors.current.borderLine
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(elapsedMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = DalangkuColors.current.mutedText,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                    val totalMs = max(1L, audioPlayer.durationMs.takeIf { it > 0 }
                        ?: (scene.durationSec * 1000L))
                    Text(
                        text = formatTime(totalMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = DalangkuColors.current.mutedText
                    )
                }
            }

            // Kontrol audio utama (Putar/Jeda) + Ulangi Adegan + Ulangi Instruksi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ulangi Instruksi
                OutlinedButton(
                    onClick = {
                        haptic.tick()
                        audioPlayer.speakText(
                            scene.choicePrompt.ifBlank { scene.text },
                            settings.speechRate
                        )
                        isPlaying = true
                    },
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = null,
                        tint = DalangkuColors.current.navyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = " Instruksi",
                        style = MaterialTheme.typography.labelLarge,
                        color = DalangkuColors.current.navyPrimary
                    )
                }

                // Play / Pause utama
                IconButton(
                    onClick = {
                        haptic.tick()
                        if (isPlaying) {
                            if (usesAssetAudio) audioPlayer.pause() else audioPlayer.stopAll()
                            isPlaying = false
                        } else {
                            if (usesAssetAudio && audioPlayer.currentPositionMs > 0L) {
                                audioPlayer.resume()
                            } else {
                                elapsedMs = 0L
                                progressFraction = 0f
                                audioPlayer.playOrSpeak(
                                    audioAsset = scene.audioAsset,
                                    fallbackText = scene.text,
                                    speechRate = settings.speechRate
                                )
                            }
                            isPlaying = true
                        }
                    },
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda narasi" else "Putar narasi",
                        tint = TealAccent,
                        modifier = Modifier.size(48.dp)
                    )
                }

                // Ulangi Adegan
                FilledTonalButton(
                    onClick = {
                        haptic.tick()
                        audioPlayer.stopAll()
                        elapsedMs = 0L
                        progressFraction = 0f
                        audioPlayer.playOrSpeak(
                            audioAsset = scene.audioAsset,
                            fallbackText = scene.text,
                            speechRate = settings.speechRate
                        )
                        isPlaying = true
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = DalangkuColors.current.pillSurface,
                        contentColor = DalangkuColors.current.ochreAccent
                    ),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = " Ulangi",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Tombol bawah
            if (hasChoices) {
                PrimaryButton(
                    text = "Pilih tindakan",
                    onClick = {
                        haptic.confirm()
                        audioPlayer.stopAll()
                        onChooseAction()
                    },
                    containerColor = TealAccent
                )
            } else {
                PrimaryButton(
                    text = "Selesai",
                    onClick = {
                        haptic.confirm()
                        audioPlayer.stopAll()
                        onFinished()
                    },
                    containerColor = DalangkuColors.current.ochreAccent
                )
            }
        }
    }
}
