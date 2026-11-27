package com.undip.dalangku.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SpatialAudio
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.TealAccent

/**
 * Bottom Navigation Bar untuk 4 tab utama DALANGKU.
 * Target sentuh min 48dp, indikator aktif TealAccent.
 */
@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    data class NavItem(
        val route: String,
        val label: String,
        val icon: ImageVector,
        val contentDescription: String
    )

    val items = listOf(
        NavItem("home", "Beranda", Icons.Filled.Home, "Beranda"),
        NavItem("story_list", "Cerita", Icons.Filled.TheaterComedy, "Panggung Cerita"),
        NavItem("studio", "Studio", Icons.Filled.SpatialAudio, "Studio Dalang"),
        NavItem("mission", "Misi", Icons.Filled.MusicNote, "Misi Budaya")
    )

    NavigationBar(
        containerColor = DalangkuColors.current.cardWhite,
        contentColor = InkText
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) onNavigate(item.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.contentDescription,
                        modifier = Modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = TealAccent,
                    indicatorColor = TealAccent,
                    unselectedIconColor = DalangkuColors.current.mutedText,
                    unselectedTextColor = DalangkuColors.current.mutedText
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            )
        }
    }
}
