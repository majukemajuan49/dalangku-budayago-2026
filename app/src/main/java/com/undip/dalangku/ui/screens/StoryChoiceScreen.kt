package com.undip.dalangku.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.data.model.AccessibilitySettings
import com.undip.dalangku.data.model.Choice
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Layar pemilihan percabangan cerita (Pilihan A & B).
 *
 * Aturan DESIGN.md:
 * - JANGAN gunakan alpha=0.55f pada pilihan tidak terpilih.
 * - Pilihan aktif: border tebal 3dp GoldHighlight + ikon centang.
 * - Pilihan tidak aktif: border tipis, kontras tetap penuh.
 * - Status pilihan terpilih: liveRegion = Polite.
 */
@Composable
fun StoryChoiceScreen(
    choicePrompt: String,
    choices: List<Choice>,
    audioPlayer: HybridAudioPlayer,
    settings: AccessibilitySettings,
    haptic: HapticFeedbackManager,
    onLanjutkan: (nextSceneId: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedChoiceId by remember { mutableStateOf<String?>(null) }
    val selectedChoice = choices.find { it.id == selectedChoiceId }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Pilih Tindakan",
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
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Prompt pilihan
            Text(
                text = choicePrompt,
                style = MaterialTheme.typography.bodyLarge,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )

            // Pesan status pilihan (LiveRegion agar TalkBack membacakannya otomatis)
            Text(
                text = if (selectedChoice != null)
                    "Kamu memilih: ${selectedChoice.letter}. ${selectedChoice.title}"
                else
                    "Belum ada pilihan",
                style = MaterialTheme.typography.bodyMedium,
                color = DalangkuColors.current.mutedText,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                }
            )

            // Kartu pilihan A & B
            choices.forEachIndexed { index, choice ->
                val isSelected = selectedChoiceId == choice.id
                val accentColor = if (index == 0) OchreAccent else TealAccent

                ChoiceCard(
                    choice = choice,
                    isSelected = isSelected,
                    accentColor = accentColor,
                    onClick = {
                        selectedChoiceId = choice.id
                        haptic.tick()
                        // Bacakan umpan balik pemilihan
                        audioPlayer.speakText(
                            "Pilihan ${choice.letter}. ${choice.title}. ${choice.description}",
                            settings.speechRate
                        )
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            // Tombol Lanjutkan (aktif setelah memilih)
            PrimaryButton(
                text = "Lanjutkan",
                onClick = {
                    selectedChoice?.let {
                        haptic.confirm()
                        audioPlayer.stopAll()
                        onLanjutkan(it.nextSceneId)
                    }
                },
                enabled = selectedChoice != null,
                containerColor = TealAccent
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceCard(
    choice: Choice,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    // Border: tebal GoldHighlight jika dipilih, tipis BorderLine jika tidak
    // JANGAN pakai alpha < 1.0 pada konten kartu yang tidak dipilih (aturan DESIGN.md)
    val borderModifier = if (isSelected) {
        Modifier.border(width = 3.dp, color = GoldHighlight, shape = RoundedCornerShape(16.dp))
    } else {
        Modifier.border(width = 1.dp, color = DalangkuColors.current.borderLine, shape = RoundedCornerShape(16.dp))
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.1f) else DalangkuColors.current.cardWhite
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .then(borderModifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badge huruf pilihan
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp)
            ) {
                Text(
                    text = choice.letter,
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = choice.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText // Tetap full contrast, TIDAK di-alpha
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = choice.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.mutedText // Tetap full contrast
                )
            }

            // Ikon centang pada pilihan aktif
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Pilihan ${choice.letter} dipilih",
                    tint = GoldHighlight,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
