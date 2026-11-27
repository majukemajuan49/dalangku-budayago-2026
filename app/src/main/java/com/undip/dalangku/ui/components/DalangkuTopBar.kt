package com.undip.dalangku.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.undip.dalangku.ui.theme.DalangkuColors

/**
 * TopBar standar DALANGKU.
 * - Tombol kembali opsional (target sentuh 48dp×48dp).
 * - Judul layar dengan semantics heading().
 * - Tombol "Baca Petunjuk" (ikon RecordVoiceOver) opsional.
 * - [actions] untuk tombol tambahan di kanan (mis. ikon Aksesibilitas di HomeScreen).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DalangkuTopBar(
    title: String,
    backgroundColor: Color = DalangkuColors.current.navyPrimary,
    contentColor: Color = Color.White,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    showReadGuideButton: Boolean = true,
    onReadGuideClick: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = contentColor,
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = contentColor
                    )
                }
            }
        },
        actions = {
            actions()
            if (showReadGuideButton) {
                IconButton(
                    onClick = onReadGuideClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Baca petunjuk halaman ini",
                        tint = contentColor
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = backgroundColor
        )
    )
}
