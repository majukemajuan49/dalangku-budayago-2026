package com.undip.dalangku.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.undip.dalangku.data.model.RecordingItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Repository CRUD rekaman audio dalang (.m4a).
 *
 * File audio disimpan di `context.filesDir/recordings/`.
 * Indeks metadata disimpan di `context.filesDir/recordings_index.json`.
 * Saat menghapus rekaman, file fisik .m4a ikut dihapus.
 */
class RecordingRepository(private val context: Context) {

    private val recordingsDir: File
        get() = File(context.filesDir, "recordings").also { it.mkdirs() }

    private val indexFile: File
        get() = File(context.filesDir, "recordings_index.json")

    // ──────────────────────────────────────────
    //  Baca semua rekaman
    // ──────────────────────────────────────────

    fun getAll(): List<RecordingItem> {
        if (!indexFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(indexFile.readText())
            val list = mutableListOf<RecordingItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    RecordingItem(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        fileName = obj.optString("file_name"),
                        createdAt = obj.optLong("created_at", 0L),
                        durationMs = obj.optLong("duration_ms", 0L)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ──────────────────────────────────────────
    //  Simpan rekaman baru
    // ──────────────────────────────────────────

    /**
     * Menyimpan entri rekaman baru ke indeks. File .m4a sudah harus ada di [recordingsDir].
     * @return RecordingItem yang baru disimpan.
     */
    fun save(title: String, fileName: String, durationMs: Long): RecordingItem {
        val item = RecordingItem(
            id = UUID.randomUUID().toString(),
            title = title,
            fileName = fileName,
            createdAt = System.currentTimeMillis(),
            durationMs = durationMs
        )
        val list = getAll().toMutableList()
        list.add(item)
        writeIndex(list)
        return item
    }

    // ──────────────────────────────────────────
    //  Hapus rekaman (file fisik + indeks)
    // ──────────────────────────────────────────

    fun delete(recordingId: String): Boolean {
        val list = getAll().toMutableList()
        val item = list.find { it.id == recordingId } ?: return false

        // Hapus file fisik .m4a
        val file = File(recordingsDir, item.fileName)
        if (file.exists()) file.delete()

        list.removeAll { it.id == recordingId }
        writeIndex(list)
        return true
    }

    // ──────────────────────────────────────────
    //  Akses file rekaman
    // ──────────────────────────────────────────

    fun getRecordingFile(fileName: String): File = File(recordingsDir, fileName)

    /**
     * Menghasilkan file baru untuk rekaman berikutnya.
     */
    fun createNewRecordingFile(): File {
        val name = "recording_${UUID.randomUUID()}.m4a"
        return File(recordingsDir, name)
    }

    /**
     * Menghasilkan content URI via FileProvider untuk berbagi file rekaman ke luar.
     */
    fun getShareUri(fileName: String): Uri {
        val file = File(recordingsDir, fileName)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    // ──────────────────────────────────────────
    //  Tulis indeks ke file JSON
    // ──────────────────────────────────────────

    private fun writeIndex(list: List<RecordingItem>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("file_name", item.fileName)
                put("created_at", item.createdAt)
                put("duration_ms", item.durationMs)
            }
            arr.put(obj)
        }
        indexFile.writeText(arr.toString(2))
    }
}
