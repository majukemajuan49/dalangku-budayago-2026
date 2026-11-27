package com.undip.dalangku.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.data.model.RecordingItem
import com.undip.dalangku.data.repository.RecordingRepository
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.GuardianGateDialog
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.DangerRed
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.TealAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar Daftar Hasil Karya rekaman suara dalang.
 * - Putar/Jeda rekaman via HybridAudioPlayer.
 * - Hapus permanen (hapus file .m4a + indeks JSON) dengan dialog konfirmasi singkat.
 * - Ekspor melalui GuardianGateDialog sebelum memanggil Android Share Sheet via FileProvider.
 */
@Composable
fun RecordingsScreen(
    recordingRepository: RecordingRepository,
    audioPlayer: HybridAudioPlayer,
    haptic: HapticFeedbackManager,
    onBack: () -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    val context = LocalContext.current

    var recordings by remember { mutableStateOf(recordingRepository.getAll().reversed()) }
    var playingId by remember { mutableStateOf<String?>(null) }
    var itemToDelete by remember { mutableStateOf<RecordingItem?>(null) }
    var itemToExport by remember { mutableStateOf<RecordingItem?>(null) }
    var statusMessage by remember { mutableStateOf("") }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    }

    DisposableEffect(Unit) {
        audioPlayer.onPlaybackCompleted = {
            playingId = null
        }
        onDispose {
            audioPlayer.onPlaybackCompleted = null
            audioPlayer.stopAll()
        }
    }

    fun formatDuration(ms: Long): String {
        val sec = (ms / 1000L).coerceAtLeast(1L)
        return "%d:%02d".format(sec / 60, sec % 60)
    }

    // Dialog konfirmasi hapus permanen
    itemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = {
                Text("Hapus Rekaman?", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Text(
                    "Rekaman \"${target.title}\" akan dihapus permanen dari HP ini.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        if (playingId == target.id) {
                            audioPlayer.stopAll()
                            playingId = null
                        }
                        recordingRepository.delete(target.id)
                        recordings = recordingRepository.getAll().reversed()
                        haptic.error()
                        statusMessage = "Rekaman \"${target.title}\" telah dihapus."
                        itemToDelete = null
                    }
                ) {
                    Text("Ya, Hapus", color = DangerRed, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    // GuardianGateDialog sebelum ekspor Share Sheet
    itemToExport?.let { target ->
        GuardianGateDialog(
            recordingTitle = target.title,
            onConfirm = {
                itemToExport = null
                val file = recordingRepository.getRecordingFile(target.fileName)
                if (file.exists()) {
                    val uri = recordingRepository.getShareUri(target.fileName)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "audio/mp4"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, target.title)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Bagikan Karya Dalang")
                    )
                    haptic.confirm()
                } else {
                    haptic.error()
                    statusMessage = "File rekaman tidak ditemukan."
                }
            },
            onDismiss = { itemToExport = null }
        )
    }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Hasil Karya",
                showBackButton = true,
                onBackClick = {
                    audioPlayer.stopAll()
                    onBack()
                },
                showReadGuideButton = true,
                onReadGuideClick = onReadGuideClick
            )
        },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Rekaman Tersimpan (${recordings.size})",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )

            if (statusMessage.isNotBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.infoText,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            if (recordings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = DalangkuColors.current.mutedText,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Belum ada rekaman suara",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Kembali ke Studio Dalang dan rekam cerita pertamamu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DalangkuColors.current.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recordings, key = { it.id }) { item ->
                        val isPlayingThis = playingId == item.id
                        RecordingCard(
                            item = item,
                            formattedDate = dateFormatter.format(Date(item.createdAt)),
                            formattedDuration = formatDuration(item.durationMs),
                            isPlaying = isPlayingThis,
                            onPlayPauseClick = {
                                haptic.tick()
                                if (isPlayingThis) {
                                    audioPlayer.stopAll()
                                    playingId = null
                                } else {
                                    val file = recordingRepository.getRecordingFile(item.fileName)
                                    if (file.exists()) {
                                        audioPlayer.playFile(file)
                                        playingId = item.id
                                    } else {
                                        haptic.error()
                                        statusMessage = "File rekaman \"${item.title}\" tidak ditemukan."
                                    }
                                }
                            },
                            onDeleteClick = {
                                haptic.tick()
                                itemToDelete = item
                            },
                            onExportClick = {
                                haptic.tick()
                                audioPlayer.stopAll()
                                playingId = null
                                itemToExport = item
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingCard(
    item: RecordingItem,
    formattedDate: String,
    formattedDuration: String,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onExportClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkText
            )
            Text(
                text = "Durasi $formattedDuration · $formattedDate",
                style = MaterialTheme.typography.bodyMedium,
                color = DalangkuColors.current.mutedText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPlayPauseClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) TealAccent else OchreAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda ${item.title}" else "Putar ${item.title}",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isPlaying) "Jeda" else "Putar",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onExportClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Ekspor ${item.title}",
                        tint = TealAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Ekspor",
                        color = TealAccent,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus ${item.title}",
                        tint = DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
