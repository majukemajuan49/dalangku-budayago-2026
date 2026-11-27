package com.undip.dalangku.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.undip.dalangku.R
import com.undip.dalangku.ui.components.PrimaryButton
import com.undip.dalangku.ui.theme.DalangkuColors
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.InkText
import com.undip.dalangku.ui.theme.MutedText

/**
 * Layar pembuka (splash / onboarding) DALANGKU.
 * Latar NavyPrimary, ilustrasi Semar, judul, tagline, tombol MULAI.
 */
@Composable
fun OpeningScreen(onMulaiClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DalangkuColors.current.navyPrimary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp)
        ) {
            // Ilustrasi Semar
            Image(
                painter = painterResource(id = R.drawable.img_semar),
                contentDescription = "Ilustrasi Semar, tokoh wayang kulit bijaksana",
                modifier = Modifier
                    .size(220.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.height(24.dp))

            // Judul aplikasi
            Text(
                text = "DALANGKU",
                style = MaterialTheme.typography.displaySmall,
                color = GoldHighlight,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(Modifier.height(8.dp))

            // Tagline
            Text(
                text = "Panggung Budaya Tanpa Batas",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            // Tombol MULAI — warna GoldHighlight, teks NavyPrimary (kontras tinggi)
            PrimaryButton(
                text = "MULAI",
                onClick = onMulaiClick,
                containerColor = GoldHighlight,
                contentColor = DalangkuColors.current.navyPrimary
            )
        }
    }
}
