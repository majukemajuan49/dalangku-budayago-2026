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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.data.model.Episode
import com.undip.dalangku.ui.components.BottomNavBar
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.PillSurface
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Daftar episode cerita dengan Cultural Gate.
 * Episode approved → dapat diklik. Non-approved → terkunci dengan badge + penjelasan.
 */
@Composable
fun StoryListScreen(
    episodes: List<Episode>,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onEpisodeClick: (Episode) -> Unit,
    onBack: () -> Unit,
    onReadGuideClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Panggung Cerita",
                showBackButton = true,
                onBackClick = onBack,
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
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Pilih Lakon",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Hanya lakon yang sudah disetujui dalang peninjau yang dapat dimainkan.",
                style = MaterialTheme.typography.bodyMedium,
                color = DalangkuColors.current.mutedText
            )

            Spacer(Modifier.height(4.dp))

            episodes.forEach { episode ->
                EpisodeCard(
                    episode = episode,
                    onClick = { if (episode.isPlayable) onEpisodeClick(episode) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeCard(episode: Episode, onClick: () -> Unit) {
    val cardBg = if (episode.isPlayable) DalangkuColors.current.cardWhite
                 else Color(0xFFF5F0E8)

    Card(
        onClick = onClick,
        enabled = episode.isPlayable,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBg,
            disabledContainerColor = cardBg,
            disabledContentColor = InkText
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (episode.isPlayable) 2.dp else 0.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Ikon status
            if (episode.isPlayable) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Episode dapat diputar",
                    tint = TealAccent,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Episode terkunci — menunggu tinjauan budaya",
                    tint = DalangkuColors.current.mutedText,
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                // Badge label episode
                Row(
                    modifier = Modifier
                        .background(
                            color = if (episode.isPlayable) OchreAccent else DalangkuColors.current.mutedText,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = episode.episodeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (episode.isPlayable) InkText else DalangkuColors.current.mutedText
                )
                Text(
                    text = episode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.mutedText
                )

                if (!episode.isPlayable) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .background(PillSurface, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Menunggu persetujuan dalang peninjau budaya. Belum dapat diputar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OchreAccent
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = episode.durationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = DalangkuColors.current.mutedText
                )
            }
        }
    }
}
