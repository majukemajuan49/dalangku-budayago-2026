package com.undip.dalangku.data.model

/**
 * Item rekaman audio dalang yang tersimpan di penyimpanan lokal.
 */
data class RecordingItem(
    val id: String,
    val title: String,
    val fileName: String,
    val createdAt: Long,
    val durationMs: Long
)
