package com.undip.dalangku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.data.model.AccessibilitySettings
import com.undip.dalangku.data.model.MissionOption
import com.undip.dalangku.data.model.MissionQuestion
import com.undip.dalangku.ui.components.BottomNavBar
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.components.WaveformVisual
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.DangerRed
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Layar Misi Budaya (3 soal berurutan: Gong, Kendang, Saron).
 * - Memutar bunyi .wav lokal via HybridAudioPlayer + WaveformVisual.
 * - 3 pilihan jawaban besar (A, B, C, minHeight 64dp) tanpa menurunkan kontras opsi lain.
 * - Umpan balik teks (LiveRegionMode.Polite), bacaan suara, dan getar opsional.
 * - Kartu ringkasan skor di akhir + tombol Ulangi Misi.
 */
@Composable
fun MissionScreen(
    questions: List<MissionQuestion>,
    audioPlayer: HybridAudioPlayer,
    settings: AccessibilitySettings,
    haptic: HapticFeedbackManager,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    val approvedQuestions = remember(questions) {
        questions.filter { it.reviewStatus == "approved" }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedKey by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }
    var isPlayingSound by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        audioPlayer.onPlaybackCompleted = {
            isPlayingSound = false
        }
        onDispose {
            audioPlayer.onPlaybackCompleted = null
            audioPlayer.stopAll()
        }
    }

    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Misi Budaya",
                showBackButton = false,
                showReadGuideButton = true,
                onReadGuideClick = onReadGuideClick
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (approvedQuestions.isEmpty()) {
                Text(
                    text = "Belum ada soal misi yang tersedia.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkText
                )
            } else if (isCompleted) {
                MissionSummaryView(
                    score = score,
                    total = approvedQuestions.size,
                    onRestart = {
                        haptic.tick()
                        audioPlayer.stopAll()
                        currentIndex = 0
                        selectedKey = null
                        score = 0
                        isCompleted = false
                        isPlayingSound = false
                    }
                )
            } else {
                val question = approvedQuestions[currentIndex]
                val hasAnswered = selectedKey != null
                val isCorrect = selectedKey == question.correctKey
                val progress = (currentIndex + 1).toFloat() / approvedQuestions.size.toFloat()

                // Indikator progres aksesibel
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pertanyaan ${currentIndex + 1} dari ${approvedQuestions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TealAccent,
                        modifier = Modifier.semantics {
                            heading()
                            liveRegion = LiveRegionMode.Polite
                        }
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = TealAccent,
                        trackColor = DalangkuColors.current.borderLine
                    )
                }

                // Pertanyaan
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkText
                )

                // Pemutar bunyi instrumen gamelan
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
                        WaveformVisual(
                            isPlaying = isPlayingSound,
                            height = 48.dp,
                            variant = "teal"
                        )
                        Button(
                            onClick = {
                                haptic.tick()
                                isPlayingSound = true
                                audioPlayer.playAsset(question.audioAsset)
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OchreAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Putar bunyi",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // 3 Pilihan Jawaban Besar (A, B, C)
                question.options.forEach { option ->
                    val isSelected = selectedKey == option.key
                    val isOptionCorrect = option.key == question.correctKey
                    MissionOptionCard(
                        option = option,
                        isSelected = isSelected,
                        hasAnswered = hasAnswered,
                        isOptionCorrect = isOptionCorrect,
                        onClick = {
                            if (!hasAnswered) {
                                selectedKey = option.key
                                isPlayingSound = false
                                val correct = option.key == question.correctKey
                                if (correct) {
                                    score += 1
                                    haptic.confirm()
                                } else {
                                    haptic.error()
                                }
                                val feedback = if (correct) {
                                    question.feedbackCorrect
                                } else {
                                    question.feedbackWrong
                                }
                                if (!audioPlayer.isTalkBackEnabled()) {
                                    audioPlayer.speakText(feedback, settings.speechRate)
                                }
                            }
                        }
                    )
                }

                // Umpan balik penjelasan instan
                if (hasAnswered) {
                    val feedbackText = if (isCorrect) {
                        question.feedbackCorrect
                    } else {
                        question.feedbackWrong
                    }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) {
                                DalangkuColors.current.infoSurface
                            } else {
                                DalangkuColors.current.pillSurface
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "Jawaban Tepat!" else "Coba Dengarkan Lagi",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) DalangkuColors.current.infoText else OchreAccent
                            )
                            Text(
                                text = feedbackText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkText,
                                modifier = Modifier.semantics {
                                    liveRegion = LiveRegionMode.Polite
                                }
                            )
                        }
                    }

                    val nextLabel = if (currentIndex + 1 < approvedQuestions.size) {
                        "Soal Berikutnya"
                    } else {
                        "Lihat Ringkasan Skor"
                    }
                    PrimaryButton(
                        text = nextLabel,
                        onClick = {
                            haptic.tick()
                            audioPlayer.stopAll()
                            isPlayingSound = false
                            if (currentIndex + 1 < approvedQuestions.size) {
                                currentIndex += 1
                                selectedKey = null
                            } else {
                                isCompleted = true
                                haptic.confirm()
                            }
                        },
                        containerColor = TealAccent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MissionOptionCard(
    option: MissionOption,
    isSelected: Boolean,
    hasAnswered: Boolean,
    isOptionCorrect: Boolean,
    onClick: () -> Unit
) {
    // Tetap penuh kontras (TANPA alpha = 0.55f) sesuai aturan DESIGN.md
    val borderColor = when {
        isSelected && isOptionCorrect -> TealAccent
        isSelected && !isOptionCorrect -> DangerRed
        hasAnswered && isOptionCorrect -> GoldHighlight
        else -> DalangkuColors.current.borderLine
    }
    val borderWidth = if (isSelected || (hasAnswered && isOptionCorrect)) 3.dp else 1.dp

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DalangkuColors.current.cardWhite
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .border(width = borderWidth, color = borderColor, shape = RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(DalangkuColors.current.pillSurface, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.letter,
                    style = MaterialTheme.typography.titleMedium,
                    color = OchreAccent
                )
            }

            Text(
                text = option.label,
                style = MaterialTheme.typography.titleMedium,
                color = InkText,
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Icon(
                    imageVector = if (isOptionCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = if (isOptionCorrect) "Pilihan benar" else "Pilihan belum tepat",
                    tint = if (isOptionCorrect) TealAccent else DangerRed,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun MissionSummaryView(
    score: Int,
    total: Int,
    onRestart: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Misi selesai",
                tint = GoldHighlight,
                modifier = Modifier.size(72.dp)
            )
            Text(
                text = "Misi Budaya Selesai!",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Skor kamu: $score dari $total",
                style = MaterialTheme.typography.displaySmall,
                color = TealAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Text(
                text = if (score == total) {
                    "Hebat! Kamu mengenali semua bunyi instrumen gamelan dengan tepat."
                } else {
                    "Bagus! Terus dengarkan dan kenali karakter bunyi gong, kendang, dan saron."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = DalangkuColors.current.mutedText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Ulangi Misi",
                onClick = onRestart,
                containerColor = OchreAccent
            )
        }
    }
}
