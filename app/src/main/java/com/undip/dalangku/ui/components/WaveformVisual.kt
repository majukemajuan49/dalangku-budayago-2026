package com.undip.dalangku.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.undip.dalangku.ui.theme.GoldHighlight
import com.undip.dalangku.ui.theme.NavyPrimary
import com.undip.dalangku.ui.theme.TealAccent
import kotlin.math.sin

/**
 * Animasi bar waveform deterministik (tanpa FFT) untuk visualisasi audio.
 * Menggunakan sine phase-shift antar bar untuk memberi kesan gelombang suara.
 *
 * [variant] = "navy_gold" (pemutar cerita) atau "teal" (misi/studio).
 */
@Composable
fun WaveformVisual(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    barCount: Int = 24,
    variant: String = "navy_gold"
) {
    val barColor: Color
    val bgColor: Color
    when (variant) {
        "teal" -> {
            barColor = TealAccent
            bgColor = Color(0xFFEAF2EF)
        }
        else -> {
            barColor = GoldHighlight
            bgColor = NavyPrimary
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        drawRect(color = bgColor, size = size)

        val barWidth = (size.width / (barCount * 1.5f))
        val gap = barWidth * 0.5f
        val maxBarHeight = size.height * 0.85f
        val minBarHeight = size.height * 0.15f

        for (i in 0 until barCount) {
            val x = i * (barWidth + gap)
            val animPhase = if (isPlaying) phase else 0f
            val sineVal = sin(animPhase + i * 0.5f).toFloat()
            val barHeight = minBarHeight + (maxBarHeight - minBarHeight) * ((sineVal + 1f) / 2f)
            val top = (size.height - barHeight) / 2f

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}
