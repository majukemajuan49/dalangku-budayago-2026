package com.undip.dalangku.audio

import android.content.Context
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.accessibility.AccessibilityManager
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import java.io.File
import java.util.Locale
import java.util.UUID

/**
 * Pemutar audio hibrida: Media3 ExoPlayer untuk file lokal (aset/rekaman)
 * dan fallback Android TextToSpeech (id-ID) jika audio_asset kosong.
 *
 * Fitur:
 * - AudioFocus management (duck/pause on transient loss).
 * - Deteksi TalkBack aktif via AccessibilityManager.
 * - [stopAll] dan [release] untuk pembersihan saat pindah layar / ON_STOP.
 */
class HybridAudioPlayer(private val context: Context) {

    // ── ExoPlayer ───────────────────────────
    private var exoPlayer: ExoPlayer? = null

    // ── TTS ─────────────────────────────────
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    // ── AudioFocus ──────────────────────────
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    // ── Listener ────────────────────────────
    var onPlaybackCompleted: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale.forLanguageTag("id-ID")
            }
        }
    }

    // ──────────────────────────────────────────
    //  API Utama
    // ──────────────────────────────────────────

    /**
     * Memutar file audio dari assets ATAU teks lewat TTS, tergantung [audioAsset].
     * Jika [audioAsset] tidak kosong, putar via ExoPlayer.
     * Jika kosong, bacakan [fallbackText] via TTS dengan [speechRate].
     */
    fun playOrSpeak(audioAsset: String, fallbackText: String, speechRate: Float = 1.0f) {
        if (audioAsset.isNotBlank()) {
            playAsset(audioAsset)
        } else {
            speakText(fallbackText, speechRate)
        }
    }

    /**
     * Memutar file audio dari folder assets/ (misal "audio/gamelan_gong.wav").
     */
    @OptIn(UnstableApi::class)
    fun playAsset(assetPath: String) {
        stopAll()
        requestAudioFocus()
        val player = getOrCreateExoPlayer()
        val uri = "asset:///$assetPath"
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.play()
    }

    /**
     * Memutar file rekaman lokal dari filesDir.
     */
    @OptIn(UnstableApi::class)
    fun playFile(file: File) {
        stopAll()
        requestAudioFocus()
        val player = getOrCreateExoPlayer()
        player.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file)))
        player.prepare()
        player.play()
    }

    /**
     * Membacakan teks via TTS id-ID.
     */
    fun speakText(text: String, speechRate: Float = 1.0f) {
        stopAll()
        requestAudioFocus()
        val engine = tts ?: return
        if (!ttsReady) return
        engine.setSpeechRate(speechRate)
        val utteranceId = UUID.randomUUID().toString()
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(uid: String?) {}
            override fun onDone(uid: String?) {
                abandonAudioFocus()
                onPlaybackCompleted?.invoke()
            }
            @Deprecated("Deprecated in Java")
            override fun onError(uid: String?) {
                abandonAudioFocus()
            }
        })
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    // ──────────────────────────────────────────
    //  Kontrol pemutaran ExoPlayer
    // ──────────────────────────────────────────

    fun pause() { exoPlayer?.pause() }

    fun resume() { exoPlayer?.play() }

    val isPlaying: Boolean get() = exoPlayer?.isPlaying == true || tts?.isSpeaking == true

    val currentPositionMs: Long get() = exoPlayer?.currentPosition ?: 0L

    val durationMs: Long get() = exoPlayer?.duration?.coerceAtLeast(0) ?: 0L

    fun seekTo(positionMs: Long) { exoPlayer?.seekTo(positionMs) }

    // ──────────────────────────────────────────
    //  Hentikan semua & bersihkan
    // ──────────────────────────────────────────

    fun stopAll() {
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        tts?.stop()
        abandonAudioFocus()
    }

    fun release() {
        stopAll()
        exoPlayer?.release()
        exoPlayer = null
        tts?.shutdown()
        tts = null
        ttsReady = false
    }

    // ──────────────────────────────────────────
    //  TalkBack detection
    // ──────────────────────────────────────────

    fun isTalkBackEnabled(): Boolean {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        return am?.isTouchExplorationEnabled == true
    }

    // ──────────────────────────────────────────
    //  Internal helpers
    // ──────────────────────────────────────────

    private fun getOrCreateExoPlayer(): ExoPlayer {
        exoPlayer?.let { return it }
        val player = ExoPlayer.Builder(context).build()
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    abandonAudioFocus()
                    onPlaybackCompleted?.invoke()
                }
            }
        })
        exoPlayer = player
        return player
    }

    private fun requestAudioFocus() {
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                        exoPlayer?.pause()
                        tts?.stop()
                    }
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        exoPlayer?.volume = 0.3f
                    }
                    AudioManager.AUDIOFOCUS_GAIN -> {
                        exoPlayer?.volume = 1.0f
                        exoPlayer?.play()
                    }
                }
            }
            .build()
        focusRequest = request
        audioManager.requestAudioFocus(request)
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }
}
