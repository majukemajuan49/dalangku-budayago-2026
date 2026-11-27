package com.undip.dalangku.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.io.File

/**
 * Wrapper [MediaRecorder] untuk merekam audio .m4a (AAC) maksimal 30 detik.
 *
 * State flow: IDLE → RECORDING → IDLE.
 * Timer bawaan MediaRecorder (setMaxDuration) + handler-based tick setiap 250 ms
 * untuk melaporkan durasi ke UI.
 */
class VoiceRecorderManager(private val context: Context) {

    enum class State { IDLE, RECORDING }

    var state: State = State.IDLE
        private set

    /** Durasi rekaman saat ini dalam milidetik (diperbarui tiap ~250 ms). */
    var currentDurationMs: Long = 0L
        private set

    var onTick: ((durationMs: Long) -> Unit)? = null
    var onMaxDurationReached: (() -> Unit)? = null
    var onError: ((Exception) -> Unit)? = null

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        const val MAX_DURATION_MS = 30_000
        private const val TICK_INTERVAL_MS = 250L
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (state == State.RECORDING) {
                currentDurationMs = System.currentTimeMillis() - startTimeMs
                onTick?.invoke(currentDurationMs)
                if (currentDurationMs >= MAX_DURATION_MS) {
                    stop()
                    onMaxDurationReached?.invoke()
                } else {
                    handler.postDelayed(this, TICK_INTERVAL_MS)
                }
            }
        }
    }

    // ──────────────────────────────────────────
    //  Mulai merekam
    // ──────────────────────────────────────────

    /**
     * Mulai merekam ke [file]. Mengembalikan true jika berhasil dimulai.
     */
    fun start(file: File): Boolean {
        if (state == State.RECORDING) return false
        return try {
            outputFile = file
            file.parentFile?.mkdirs()

            @Suppress("DEPRECATION")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }

            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128_000)
                setAudioSamplingRate(44_100)
                setMaxDuration(MAX_DURATION_MS)
                setOutputFile(file.absolutePath)
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        handler.post {
                            stop()
                            onMaxDurationReached?.invoke()
                        }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    handler.post {
                        cancel()
                        onError?.invoke(RuntimeException("MediaRecorder error"))
                    }
                }
                prepare()
                start()
            }

            recorder = mr
            startTimeMs = System.currentTimeMillis()
            currentDurationMs = 0L
            state = State.RECORDING
            handler.post(tickRunnable)
            true
        } catch (e: Exception) {
            cleanup()
            onError?.invoke(e)
            false
        }
    }

    // ──────────────────────────────────────────
    //  Hentikan rekaman (simpan file)
    // ──────────────────────────────────────────

    /**
     * Menghentikan rekaman dan mengembalikan file hasil.
     * Mengembalikan null jika tidak sedang merekam.
     */
    fun stop(): File? {
        if (state != State.RECORDING) return null
        return try {
            recorder?.stop()
            currentDurationMs = System.currentTimeMillis() - startTimeMs
            cleanup()
            outputFile
        } catch (e: Exception) {
            cleanup()
            // File mungkin rusak jika stop gagal — hapus
            outputFile?.takeIf { it.exists() }?.delete()
            onError?.invoke(e)
            null
        }
    }

    // ──────────────────────────────────────────
    //  Batalkan rekaman (hapus file)
    // ──────────────────────────────────────────

    fun cancel() {
        if (state == State.RECORDING) {
            try {
                recorder?.stop()
            } catch (_: Exception) { }
        }
        cleanup()
        outputFile?.takeIf { it.exists() }?.delete()
        outputFile = null
    }

    // ──────────────────────────────────────────
    //  Internal
    // ──────────────────────────────────────────

    private fun cleanup() {
        handler.removeCallbacks(tickRunnable)
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) { }
        recorder = null
        state = State.IDLE
    }
}
