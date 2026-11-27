package com.undip.dalangku

import android.content.Context
import com.undip.dalangku.audio.HapticFeedbackManager
import com.undip.dalangku.audio.HybridAudioPlayer
import com.undip.dalangku.audio.VoiceRecorderManager
import com.undip.dalangku.data.repository.ContentRepository
import com.undip.dalangku.data.repository.RecordingRepository
import com.undip.dalangku.data.repository.SettingsRepository

/**
 * Container dependensi manual (tanpa Hilt/Dagger).
 * Dibuat sekali di [DalangkuApplication] dan diakses dari Activity/ViewModel.
 */
class AppContainer(context: Context) {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(context) }

    val contentRepository: ContentRepository by lazy { ContentRepository(context) }

    val recordingRepository: RecordingRepository by lazy { RecordingRepository(context) }

    val hybridAudioPlayer: HybridAudioPlayer by lazy { HybridAudioPlayer(context) }

    val voiceRecorderManager: VoiceRecorderManager by lazy { VoiceRecorderManager(context) }

    val hapticFeedbackManager: HapticFeedbackManager by lazy { HapticFeedbackManager(context) }
}
