package com.undip.dalangku.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.data.model.AccessibilitySettings
import com.undip.dalangku.data.repository.SettingsRepository
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.TealAccent
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Layar Pengaturan Aksesibilitas DALANGKU.
 * - Terhubung langsung ke SettingsRepository (DataStore).
 * - Mengatur: Instruksi Suara Otomatis, Isyarat Getar, Kecepatan Narasi, Mode Teks Besar (1.25x).
 * - Menyediakan dialog "Panduan Pendamping" untuk guru SLB dan orang tua.
 */
@Composable
fun AccessibilityScreen(
    settings: AccessibilitySettings,
    settingsRepository: SettingsRepository,
    haptic: HapticFeedbackManager,
    onBack: () -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var showCompanionGuide by remember { mutableStateOf(false) }

    if (showCompanionGuide) {
        CompanionGuideDialog(onDismiss = { showCompanionGuide = false })
    }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Pengaturan Aksesibilitas",
                showBackButton = true,
                onBackClick = onBack,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sesuaikan Kenyamanan",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )

            // 1. Toggle Instruksi Suara Otomatis
            SettingSwitchCard(
                title = "Instruksi Suara Otomatis",
                description = "Putar narasi cerita otomatis saat adegan dibuka (nonaktif saat TalkBack aktif).",
                checked = settings.autoVoiceGuide,
                onCheckedChange = { enabled ->
                    haptic.tick()
                    scope.launch { settingsRepository.setAutoVoiceGuide(enabled) }
                }
            )

            // 2. Toggle Isyarat Getar
            SettingSwitchCard(
                title = "Isyarat Getar",
                description = "Berikan getaran lembut saat memilih tindakan atau menjawab misi.",
                checked = settings.hapticEnabled,
                onCheckedChange = { enabled ->
                    scope.launch {
                        settingsRepository.setHapticEnabled(enabled)
                        if (enabled) {
                            haptic.isEnabled = true
                            haptic.tick()
                        }
                    }
                }
            )

            // 3. Kecepatan Narasi (0.8x / 1.0x / 1.2x)
            Card(
                colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kecepatan Narasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkText,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Atur tempo pembacaan suara cerita dan umpan balik.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DalangkuColors.current.mutedText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val rates = listOf(
                            0.8f to "Pelan\n0.8x",
                            1.0f to "Normal\n1.0x",
                            1.2f to "Cepat\n1.2x"
                        )
                        rates.forEach { (rate, label) ->
                            val selected = abs(settings.speechRate - rate) < 0.05f
                            val borderColor = if (selected) GoldHighlight else DalangkuColors.current.borderLine
                            val borderWidth = if (selected) 3.dp else 1.dp

                            Card(
                                onClick = {
                                    haptic.tick()
                                    scope.launch { settingsRepository.setSpeechRate(rate) }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) {
                                        DalangkuColors.current.infoSurface
                                    } else {
                                        DalangkuColors.current.cardWhite
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) TealAccent else InkText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Toggle Mode Teks Besar (1.25x)
            SettingSwitchCard(
                title = "Mode Teks Besar (1.25x)",
                description = "Perbesar seluruh teks aplikasi untuk membantu penglihatan low vision.",
                checked = settings.largeText,
                onCheckedChange = { enabled ->
                    haptic.tick()
                    scope.launch { settingsRepository.setLargeText(enabled) }
                }
            )

            Spacer(Modifier.height(4.dp))

            // 5. Kartu Panduan Pendamping
            PrimaryButton(
                text = "Panduan Pendamping (Guru / Wali)",
                onClick = {
                    haptic.tick()
                    showCompanionGuide = true
                },
                containerColor = DalangkuColors.current.navyPrimary
            )
        }
    }
}

@Composable
private fun SettingSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.mutedText
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = TealAccent
                )
            )
        }
    }
}

@Composable
private fun CompanionGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = TealAccent,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Panduan Pendamping",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Ramah TalkBack: Saat TalkBack aktif, narasi tidak diputar otomatis agar tidak bertabrakan dengan pembaca layar. Anak dapat menekan tombol Putar secara sadar.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "2. Pembeda Konten Budaya: Cerita bertanda KISAH ADAPTASI bukan pakem tradisi asli. Episode yang belum disetujui dalang peninjau tetap terkunci.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "3. Privasi Anak 100% Luring: Semua rekaman Studio Dalang tersimpan lokal di HP ini tanpa internet dan hanya dapat diekspor setelah konfirmasi pendamping.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Tutup", color = TealAccent, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
