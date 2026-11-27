package com.undip.dalangku.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.audio.VoiceRecorderManager
import com.undip.dalangku.data.repository.RecordingRepository
import com.undip.dalangku.ui.components.BottomNavBar
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.components.WaveformVisual
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.DangerRecordRed
import com.undip.dalangku.ui.theme.DangerRed
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.TealAccent
import java.io.File

/**
 * Layar Studio Dalang untuk merekam suara anak (maks 30 detik, .m4a lokal).
 * - Meminta izin RECORD_AUDIO tepat saat tombol Rekam ditekan.
 * - Menangani penolakan izin secara ramah tanpa crash.
 * - Menyediakan pratinjau Putar/Jeda, Hapus draf, Simpan permanen, dan akses ke Hasil Karya.
 */
@Composable
fun StudioScreen(
    recorderManager: VoiceRecorderManager,
    recordingRepository: RecordingRepository,
    audioPlayer: HybridAudioPlayer,
    haptic: HapticFeedbackManager,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onNavigateToRecordings: () -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    val context = LocalContext.current

    var isRecording by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var activeRecordingFile by remember { mutableStateOf<File?>(null) }
    var draftFile by remember { mutableStateOf<File?>(null) }
    var draftDurationMs by remember { mutableLongStateOf(0L) }
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    var statusMessage by remember {
        mutableStateOf("Tekan tombol Rekam Suara untuk mulai bercerita (maksimal 30 detik).")
    }

    // Dialog simpan dengan judul opsional
    var showSaveDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }

    fun startRecording() {
        audioPlayer.stopAll()
        isPreviewPlaying = false
        // Hapus draf lama yang belum disimpan jika merekam ulang
        draftFile?.takeIf { it.exists() }?.delete()
        draftFile = null
        draftDurationMs = 0L

        val targetFile = recordingRepository.createNewRecordingFile()
        activeRecordingFile = targetFile
        val started = recorderManager.start(targetFile)
        if (started) {
            isRecording = true
            elapsedMs = 0L
            permissionDenied = false
            haptic.confirm()
            statusMessage = "Sedang merekam suara. Tekan tombol Hentikan jika sudah selesai."
        } else {
            activeRecordingFile = null
            targetFile.takeIf { it.exists() }?.delete()
            haptic.error()
            statusMessage = "Maaf, mikrofon sedang tidak tersedia. Coba beberapa saat lagi."
        }
    }

    fun stopRecording() {
        val savedDraft = recorderManager.stop()
        activeRecordingFile = null
        isRecording = false
        if (savedDraft != null && savedDraft.exists()) {
            draftFile = savedDraft
            draftDurationMs = recorderManager.currentDurationMs.coerceAtLeast(1000L)
            elapsedMs = draftDurationMs
            haptic.confirm()
            statusMessage = "Rekaman selesai. Kamu bisa memutar pratinjau, menghapus, atau menyimpannya."
        } else {
            haptic.error()
            statusMessage = "Rekaman gagal disimpan. Silakan coba rekam ulang."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            startRecording()
        } else {
            permissionDenied = true
            haptic.error()
            statusMessage = "Izin mikrofon belum diberikan. Aktifkan izin mikrofon untuk merekam suara."
        }
    }

    // Callback timer & pemutaran
    DisposableEffect(Unit) {
        recorderManager.onTick = { ms ->
            elapsedMs = ms
        }
        recorderManager.onMaxDurationReached = {
            isRecording = false
            val finishedFile = activeRecordingFile
            activeRecordingFile = null
            if (finishedFile != null && finishedFile.exists()) {
                draftFile = finishedFile
                draftDurationMs = recorderManager.currentDurationMs.coerceAtLeast(1000L)
                elapsedMs = draftDurationMs
            }
            haptic.confirm()
            statusMessage = "Batas waktu 30 detik tercapai. Rekaman siap diputar atau disimpan."
        }
        recorderManager.onError = {
            isRecording = false
            haptic.error()
            statusMessage = "Terjadi gangguan saat merekam. Silakan coba lagi."
        }
        audioPlayer.onPlaybackCompleted = {
            isPreviewPlaying = false
        }

        onDispose {
            recorderManager.onTick = null
            recorderManager.onMaxDurationReached = null
            recorderManager.onError = null
            audioPlayer.onPlaybackCompleted = null
            if (recorderManager.state == VoiceRecorderManager.State.RECORDING) {
                recorderManager.cancel()
            } else {
                // Jika ada draf belum disimpan saat meninggalkan Studio, bersihkan agar tidak jadi file yatim
                draftFile?.takeIf { it.exists() }?.delete()
            }
            audioPlayer.stopAll()
        }
    }

    fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceIn(0L, 30L)
        return "%02d:%02d".format(totalSec / 60, totalSec % 60)
    }

    if (showSaveDialog) {
        val defaultTitle = "Rekaman Dalang ${recordingRepository.getAll().size + 1}"
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text(
                    text = "Simpan Karya Suara",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Beri judul untuk rekamanmu, atau biarkan kosong untuk memakai judul otomatis.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Judul rekaman (opsional)") },
                        placeholder = { Text(defaultTitle) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        val file = draftFile
                        if (file != null && file.exists()) {
                            val finalTitle = titleInput.trim().ifBlank { defaultTitle }
                            recordingRepository.save(
                                title = finalTitle,
                                fileName = file.name,
                                durationMs = draftDurationMs
                            )
                            draftFile = null
                            draftDurationMs = 0L
                            elapsedMs = 0L
                            titleInput = ""
                            showSaveDialog = false
                            haptic.confirm()
                            statusMessage = "Karya \"$finalTitle\" berhasil disimpan. Kamu bisa membukanya di Hasil Karya."
                        } else {
                            showSaveDialog = false
                        }
                    }
                ) {
                    Text("Simpan", color = TealAccent, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSaveDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Studio Dalang",
                showBackButton = false,
                showReadGuideButton = true,
                onReadGuideClick = {
                    if (!isRecording) {
                        onReadGuideClick()
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(currentRoute = currentRoute, onNavigate = onNavigate)
        },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Rekam Suara Dalangmu",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )

            // Status aksesibel dengan LiveRegion
            Card(
                colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.infoSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.infoText,
                    modifier = Modifier
                        .padding(16.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            // Kartu peringatan ramah jika izin mikrofon ditolak
            if (permissionDenied) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.pillSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Izin Mikrofon Diperlukan",
                            style = MaterialTheme.typography.titleSmall,
                            color = OchreAccent,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Studio Dalang membutuhkan izin mikrofon untuk merekam suaramu. Rekaman disimpan hanya di HP ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkText
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Minta Izin", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    )
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OchreAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Pengaturan", color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Timer & Waveform card
            Card(
                colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "${formatDuration(elapsedMs)} / 00:30",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (isRecording) DangerRecordRed else InkText,
                        textAlign = TextAlign.Center
                    )

                    WaveformVisual(
                        isPlaying = isRecording || isPreviewPlaying,
                        height = 56.dp,
                        variant = if (isRecording) "navy_gold" else "teal"
                    )

                    // Tombol Rekam / Hentikan besar
                    val recordButtonColor = if (isRecording) DangerRecordRed else OchreAccent
                    Button(
                        onClick = {
                            if (isRecording) {
                                stopRecording()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    startRecording()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = recordButtonColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(96.dp)
                            .semantics {
                                contentDescription = if (isRecording) {
                                    "Hentikan rekaman suara"
                                } else {
                                    "Mulai rekam suara dalang"
                                }
                            }
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Text(
                        text = if (isRecording) "Ketuk untuk Berhenti" else "Ketuk untuk Merekam",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isRecording) DangerRecordRed else InkText
                    )
                }
            }

            // Kontrol Pratinjau, Hapus, Simpan (muncul saat ada draf rekaman)
            val currentDraft = draftFile
            if (!isRecording && currentDraft != null && currentDraft.exists()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Pratinjau Rekaman (${formatDuration(draftDurationMs)})",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkText,
                            modifier = Modifier.semantics { heading() }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Putar / Jeda pratinjau
                            Button(
                                onClick = {
                                    haptic.tick()
                                    if (isPreviewPlaying) {
                                        audioPlayer.stopAll()
                                        isPreviewPlaying = false
                                    } else {
                                        audioPlayer.playFile(currentDraft)
                                        isPreviewPlaying = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OchreAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPreviewPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isPreviewPlaying) "Jeda" else "Putar",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            // Hapus draf
                            OutlinedButton(
                                onClick = {
                                    haptic.error()
                                    audioPlayer.stopAll()
                                    isPreviewPlaying = false
                                    currentDraft.delete()
                                    draftFile = null
                                    draftDurationMs = 0L
                                    elapsedMs = 0L
                                    statusMessage = "Draf rekaman dihapus. Siap merekam ulang."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null,
                                    tint = DangerRed,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Hapus",
                                    color = DangerRed,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        // Simpan permanen
                        PrimaryButton(
                            text = "Simpan Rekaman",
                            onClick = {
                                audioPlayer.stopAll()
                                isPreviewPlaying = false
                                titleInput = ""
                                showSaveDialog = true
                            },
                            containerColor = TealAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Tombol menuju Hasil Karya
            OutlinedButton(
                onClick = {
                    if (isRecording) stopRecording()
                    audioPlayer.stopAll()
                    onNavigateToRecordings()
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FolderOpen,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Lihat Hasil Karya",
                    color = TealAccent,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
