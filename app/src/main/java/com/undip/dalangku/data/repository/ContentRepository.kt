package com.undip.dalangku.data.repository

import android.content.Context
import com.undip.dalangku.data.model.Choice
import com.undip.dalangku.data.model.CulturalMetadata
import com.undip.dalangku.data.model.Episode
import com.undip.dalangku.data.model.MissionOption
import com.undip.dalangku.data.model.MissionQuestion
import com.undip.dalangku.data.model.Scene
import org.json.JSONObject

/**
 * Repository konten cerita dan misi budaya.
 * Memuat JSON dari assets/content/ menggunakan org.json bawaan Android.
 * Menerapkan validasi Cultural Gate:
 * - review_status == "approved" agar episode dapat diputar.
 * - Validasi graf next_scene_id (semua rujukan mengarah ke scene_id yang ada).
 * Episode yang tidak lolos tetap dikembalikan dengan isPlayable = false.
 */
class ContentRepository(private val context: Context) {

    private var cachedEpisodes: List<Episode>? = null
    private var cachedMissions: List<MissionQuestion>? = null

    // ──────────────────────────────────────────
    //  Episodes
    // ──────────────────────────────────────────

    fun getEpisodes(): List<Episode> {
        cachedEpisodes?.let { return it }
        val json = loadAssetText("content/episodes.json")
        val root = JSONObject(json)
        val arr = root.getJSONArray("episodes")
        val episodes = mutableListOf<Episode>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val episode = parseEpisode(obj)
            episodes.add(episode)
        }
        cachedEpisodes = episodes
        return episodes
    }

    fun getEpisodeById(episodeId: String): Episode? =
        getEpisodes().find { it.episodeId == episodeId }

    fun getSceneById(episodeId: String, sceneId: String): Scene? =
        getEpisodeById(episodeId)?.scenes?.find { it.sceneId == sceneId }

    // ──────────────────────────────────────────
    //  Missions
    // ──────────────────────────────────────────

    fun getMissions(): List<MissionQuestion> {
        cachedMissions?.let { return it }
        val json = loadAssetText("content/missions.json")
        val root = JSONObject(json)
        val arr = root.getJSONArray("questions")
        val missions = mutableListOf<MissionQuestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            missions.add(parseMission(obj))
        }
        cachedMissions = missions
        return missions
    }

    // ──────────────────────────────────────────
    //  Parsing helpers
    // ──────────────────────────────────────────

    private fun parseEpisode(obj: JSONObject): Episode {
        val metaObj = obj.getJSONObject("cultural_metadata")
        val culturalMetadata = CulturalMetadata(
            origin = metaObj.optString("origin", ""),
            source = metaObj.optString("source", ""),
            license = metaObj.optString("license", ""),
            reviewer = metaObj.optString("reviewer", ""),
            reviewStatus = metaObj.optString("review_status", "pending_review")
        )

        val scenesArr = obj.optJSONArray("scenes")
        val scenes = mutableListOf<Scene>()
        if (scenesArr != null) {
            for (i in 0 until scenesArr.length()) {
                scenes.add(parseScene(scenesArr.getJSONObject(i)))
            }
        }

        val startSceneId = obj.optString("start_scene_id", "")
        val isApproved = culturalMetadata.reviewStatus == "approved"
        val isGraphValid = validateSceneGraph(startSceneId, scenes)
        val isPlayable = isApproved && isGraphValid && scenes.isNotEmpty()

        return Episode(
            episodeId = obj.optString("episode_id", ""),
            episodeLabel = obj.optString("episode_label", ""),
            title = obj.optString("title", ""),
            subtitle = obj.optString("subtitle", ""),
            summary = obj.optString("summary", ""),
            durationLabel = obj.optString("duration_label", ""),
            contentType = obj.optString("content_type", ""),
            disclaimer = obj.optString("disclaimer", ""),
            culturalMetadata = culturalMetadata,
            startSceneId = startSceneId,
            scenes = scenes,
            isPlayable = isPlayable
        )
    }

    private fun parseScene(obj: JSONObject): Scene {
        val choicesArr = obj.optJSONArray("choices")
        val choices = mutableListOf<Choice>()
        if (choicesArr != null) {
            for (i in 0 until choicesArr.length()) {
                val c = choicesArr.getJSONObject(i)
                choices.add(
                    Choice(
                        id = c.optString("id", ""),
                        letter = c.optString("letter", ""),
                        title = c.optString("title", ""),
                        description = c.optString("description", ""),
                        nextSceneId = c.optString("next_scene_id", "")
                    )
                )
            }
        }
        return Scene(
            sceneId = obj.optString("scene_id", ""),
            headerLabel = obj.optString("header_label", ""),
            text = obj.optString("text", ""),
            audioAsset = obj.optString("audio_asset", ""),
            durationSec = obj.optInt("duration_sec", 0),
            learningGoal = obj.optString("learning_goal", ""),
            choicePrompt = obj.optString("choice_prompt", ""),
            choices = choices
        )
    }

    private fun parseMission(obj: JSONObject): MissionQuestion {
        val optsArr = obj.getJSONArray("options")
        val options = mutableListOf<MissionOption>()
        for (i in 0 until optsArr.length()) {
            val o = optsArr.getJSONObject(i)
            options.add(
                MissionOption(
                    key = o.optString("key", ""),
                    letter = o.optString("letter", ""),
                    label = o.optString("label", "")
                )
            )
        }
        return MissionQuestion(
            id = obj.optString("id", ""),
            instrumentKey = obj.optString("instrument_key", ""),
            audioAsset = obj.optString("audio_asset", ""),
            prompt = obj.optString("prompt", ""),
            options = options,
            correctKey = obj.optString("correct_key", ""),
            feedbackCorrect = obj.optString("feedback_correct", ""),
            feedbackWrong = obj.optString("feedback_wrong", ""),
            reviewStatus = obj.optString("review_status", "pending_review")
        )
    }

    // ──────────────────────────────────────────
    //  Cultural Gate — validasi graf adegan
    // ──────────────────────────────────────────

    /**
     * Memvalidasi bahwa [startSceneId] ada di dalam [scenes] dan
     * setiap next_scene_id dari pilihan merujuk ke scene_id yang valid.
     */
    private fun validateSceneGraph(startSceneId: String, scenes: List<Scene>): Boolean {
        if (startSceneId.isBlank() || scenes.isEmpty()) return false
        val sceneIds = scenes.map { it.sceneId }.toSet()
        if (startSceneId !in sceneIds) return false
        for (scene in scenes) {
            for (choice in scene.choices) {
                if (choice.nextSceneId !in sceneIds) return false
            }
        }
        return true
    }

    // ──────────────────────────────────────────
    //  Utilitas
    // ──────────────────────────────────────────

    private fun loadAssetText(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }
}
