package com.undip.dalangku.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.undip.dalangku.ui.components.BottomNavBar
import com.undip.dalangku.ui.components.DalangkuTopBar
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.InkText

/** Placeholder layar Studio Dalang — dikerjakan di Fase 4. */
@Composable
fun StudioScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Studio Dalang",
                showBackButton = false,
                showReadGuideButton = false
            )
        },
        bottomBar = { BottomNavBar(currentRoute = currentRoute, onNavigate = onNavigate) },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎙️", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Studio Dalang\nSegera hadir di Fase 4",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Placeholder layar Misi Budaya — dikerjakan di Fase 4. */
@Composable
fun MissionScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Misi Budaya",
                showBackButton = false,
                showReadGuideButton = false
            )
        },
        bottomBar = { BottomNavBar(currentRoute = currentRoute, onNavigate = onNavigate) },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎵", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Misi Budaya\nSegera hadir di Fase 4",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Placeholder layar Pengaturan Aksesibilitas — dikerjakan di Fase 4. */
@Composable
fun AccessibilityScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Pengaturan Aksesibilitas",
                showBackButton = true,
                onBackClick = onBack,
                showReadGuideButton = false
            )
        },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚙️", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Pengaturan Aksesibilitas\nSegera hadir di Fase 4",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Placeholder layar Daftar Rekaman — dikerjakan di Fase 4. */
@Composable
fun RecordingsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            DalangkuTopBar(
                title = "Hasil Karya",
                showBackButton = true,
                onBackClick = onBack,
                showReadGuideButton = false
            )
        },
        containerColor = DalangkuColors.current.ivoryBg
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎧", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Hasil Karya\nSegera hadir di Fase 4",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
