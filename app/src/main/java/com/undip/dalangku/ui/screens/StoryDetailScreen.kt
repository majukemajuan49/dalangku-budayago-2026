package com.undip.dalangku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.data.model.Episode
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.PillSurface
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Detail episode cerita — disclaimer adaptasi, kartu metadata Cultural Gate, tombol Mulai.
 */
@Composable
fun StoryDetailScreen(
    episode: Episode,
    onBack: () -> Unit,
    onMulaiMendengar: () -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Detail Cerita",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Badge jenis materi
            val badgeLabel = if (episode.contentType == "adaptation") "KISAH ADAPTASI" else "FAKTA BUDAYA"
            val badgeColor = if (episode.contentType == "adaptation") OchreAccent else TealAccent
            Box(
                modifier = Modifier
                    .background(badgeColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }

            // Label episode
            Text(
                text = episode.episodeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = OchreAccent
            )

            // Judul
            Text(
                text = episode.title,
                style = MaterialTheme.typography.displaySmall,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )

            // Subtitle & durasi
            Text(
                text = episode.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = DalangkuColors.current.mutedText
            )
            Text(
                text = "⏱ ${episode.durationLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = DalangkuColors.current.mutedText
            )

            // Ringkasan
            Text(
                text = episode.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = InkText
            )

            // Kotak catatan pembeda (disclaimer adaptasi vs pakem)
            if (episode.disclaimer.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PillSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Catatan Penting",
                            style = MaterialTheme.typography.titleSmall,
                            color = OchreAccent,
                            modifier = Modifier.semantics { heading() }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = episode.disclaimer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkText
                        )
                    }
                }
            }

            // Kartu metadata Cultural Gate
            CulturalGateCard(episode = episode)

            Spacer(Modifier.height(8.dp))

            // Tombol Mulai Mendengar
            PrimaryButton(
                text = "Mulai Mendengar",
                onClick = onMulaiMendengar,
                containerColor = TealAccent
            )
        }
    }
}

@Composable
private fun CulturalGateCard(episode: Episode) {
    val meta = episode.culturalMetadata
    Card(
        colors = CardDefaults.cardColors(
            containerColor = DalangkuColors.current.infoSurface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Metadata Budaya & Persetujuan",
                style = MaterialTheme.typography.titleSmall,
                color = DalangkuColors.current.infoText,
                modifier = Modifier.semantics { heading() }
            )
            HorizontalDivider(color = DalangkuColors.current.borderLine)
            MetadataRow("Asal Budaya", meta.origin)
            MetadataRow("Sumber", meta.source)
            MetadataRow("Izin / Lisensi", meta.license)
            MetadataRow("Peninjau", meta.reviewer)
            MetadataRow(
                "Status Persetujuan",
                if (meta.reviewStatus == "approved") "✅ Disetujui" else "⏳ Menunggu Tinjauan"
            )
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = DalangkuColors.current.infoText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = InkText
        )
    }
}
