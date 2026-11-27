package com.undip.dalangku.data.model

/**
 * Metadata kurasi budaya untuk setiap episode cerita.
 */
data class CulturalMetadata(
    val origin: String,
    val source: String,
    val license: String,
    val reviewer: String,
    val reviewStatus: String
)

/**
 * Pilihan percabangan cerita di akhir adegan.
 */
data class Choice(
    val id: String,
    val letter: String,
    val title: String,
    val description: String,
    val nextSceneId: String
)

/**
 * Satu adegan dalam episode cerita wayang.
 */
data class Scene(
    val sceneId: String,
    val headerLabel: String,
    val text: String,
    val audioAsset: String,
    val durationSec: Int,
    val learningGoal: String,
    val choicePrompt: String = "",
    val choices: List<Choice> = emptyList()
)

/**
 * Episode cerita wayang lengkap.
 * [isPlayable] diatur oleh [ContentRepository] berdasarkan validasi Cultural Gate.
 */
data class Episode(
    val episodeId: String,
    val episodeLabel: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val durationLabel: String,
    val contentType: String,
    val disclaimer: String,
    val culturalMetadata: CulturalMetadata,
    val startSceneId: String,
    val scenes: List<Scene>,
    val isPlayable: Boolean = false
)
