package com.undip.dalangku.data.model

/**
 * Preferensi aksesibilitas pengguna, disimpan di DataStore.
 */
data class AccessibilitySettings(
    val autoVoiceGuide: Boolean = true,
    val hapticEnabled: Boolean = true,
    val speechRate: Float = 1.0f,
    val largeText: Boolean = false
)
