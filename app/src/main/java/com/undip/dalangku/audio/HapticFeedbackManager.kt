package com.undip.dalangku.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Wrapper getar (haptic feedback) aman untuk API 26–35.
 * Menggunakan [VibratorManager] pada API 31+ dan [Vibrator] pada API lebih rendah.
 * Selalu mematuhi flag [isEnabled]; jika false, semua getaran dilewati.
 */
class HapticFeedbackManager(context: Context) {

    var isEnabled: Boolean = true

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    /**
     * Getaran pendek untuk umpan balik pemilihan (tick).
     */
    fun tick() {
        vibrateOnce(40L)
    }

    /**
     * Getaran konfirmasi (misalnya jawaban benar, simpan berhasil).
     */
    fun confirm() {
        vibrateOnce(80L)
    }

    /**
     * Getaran kesalahan / peringatan (misalnya jawaban salah, hapus rekaman).
     */
    fun error() {
        vibratePattern(longArrayOf(0L, 60L, 60L, 60L))
    }

    // ──────────────────────────────────────────
    //  Internal
    // ──────────────────────────────────────────

    private fun vibrateOnce(durationMs: Long) {
        if (!isEnabled) return
        vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun vibratePattern(pattern: LongArray) {
        if (!isEnabled) return
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }
}
