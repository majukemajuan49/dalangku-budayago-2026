package com.undip.dalangku.data.model

/**
 * Satu opsi jawaban dalam soal Misi Budaya.
 */
data class MissionOption(
    val key: String,
    val letter: String,
    val label: String
)

/**
 * Soal Misi Budaya (mengenali instrumen gamelan).
 */
data class MissionQuestion(
    val id: String,
    val instrumentKey: String,
    val audioAsset: String,
    val prompt: String,
    val options: List<MissionOption>,
    val correctKey: String,
    val feedbackCorrect: String,
    val feedbackWrong: String,
    val reviewStatus: String
)
