package com.undip.dalangku.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.R
import com.undip.dalangku.ui.components.BottomNavBar
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.OchreAccent
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Layar Beranda DALANGKU.
 * Header NavyPrimary, 3 kartu menu besar, BottomNavBar.
 */
@Composable
fun HomeScreen(
    onNavigateToStory: () -> Unit,
    onNavigateToStudio: () -> Unit,
    onNavigateToMission: () -> Unit,
    onNavigateToAccessibility: () -> Unit,
    onCurrentRouteChange: (String) -> Unit,
    currentRoute: String,
    onReadGuideClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            HomeHeader(
                onAccessibilityClick = onNavigateToAccessibility,
                onReadGuideClick = onReadGuideClick
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    onCurrentRouteChange(route)
                }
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
            // Sapaan
            Text(
                text = "Sugeng rawuh!",
                style = MaterialTheme.typography.headlineMedium,
                color = InkText,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Pilih aktivitas untuk memulai petualangan budaya wayang.",
                style = MaterialTheme.typography.bodyLarge,
                color = DalangkuColors.current.mutedText
            )

            Spacer(Modifier.height(4.dp))

            // 3 Kartu Menu Besar
            MenuCard(
                icon = Icons.Filled.AutoStories,
                iconTint = OchreAccent,
                title = "Panggung Cerita",
                subtitle = "Dengarkan lakon wayang dan buat pilihanmu",
                onClick = onNavigateToStory
            )
            MenuCard(
                icon = Icons.Filled.MicNone,
                iconTint = TealAccent,
                title = "Studio Dalang",
                subtitle = "Rekam suaramu dan simpan karya dalangmu",
                onClick = onNavigateToStudio
            )
            MenuCard(
                icon = Icons.Filled.MusicNote,
                iconTint = GoldHighlight,
                title = "Misi Budaya",
                subtitle = "Kenali instrumen gamelan lewat tantangan suara",
                onClick = onNavigateToMission
            )
        }
    }
}

@Composable
private fun HomeHeader(
    onAccessibilityClick: () -> Unit,
    onReadGuideClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DalangkuColors.current.navyPrimary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo + nama
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_gunungan),
                    contentDescription = "Logo Gunungan DALANGKU",
                    modifier = Modifier.size(36.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "DALANGKU",
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldHighlight,
                    modifier = Modifier.semantics { heading() }
                )
            }
            // Tombol ikon kanan
            Row {
                IconButton(
                    onClick = onReadGuideClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Baca petunjuk halaman ini",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onAccessibilityClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Accessibility,
                        contentDescription = "Buka pengaturan aksesibilitas",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DalangkuColors.current.cardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(40.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DalangkuColors.current.mutedText
                )
            }
        }
    }
}
