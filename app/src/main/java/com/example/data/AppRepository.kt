package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val dao: VideoSuiteDao) {

    // --- AI Projects ---
    val allProjects: Flow<List<VideoProject>> = dao.getAllProjects()

    suspend fun createProject(
        prompt: String,
        style: String,
        durationSeconds: Int,
        aspectRatio: String
    ): VideoProject {
        // Fetch storyboard from Gemini API (or local sandbox fallback)
        val scenes = GeminiClient.generateStoryboard(prompt, style, durationSeconds, aspectRatio)
        
        // Serialize scenes to JSON
        val scenesJson = serializeScenes(scenes)
        
        val newProject = VideoProject(
            prompt = prompt,
            aspectRatio = aspectRatio,
            style = style,
            durationSeconds = durationSeconds,
            scenesJson = scenesJson
        )
        
        val id = dao.insertProject(newProject)
        return newProject.copy(id = id.toInt())
    }

    suspend fun deleteProject(id: Int) {
        dao.deleteProjectById(id)
    }

    suspend fun updateProject(project: VideoProject) {
        dao.insertProject(project)
    }

    // --- Video Downloads ---
    val allDownloads: Flow<List<DownloadedVideo>> = dao.getAllDownloads()

    suspend fun insertDownload(download: DownloadedVideo): Int {
        return dao.insertDownload(download).toInt()
    }

    suspend fun updateDownloadProgress(id: Int, status: String, progress: Float, speed: String) {
        dao.updateDownloadStatus(id, status, progress, speed)
    }

    suspend fun deleteDownload(id: Int) {
        dao.deleteDownloadById(id)
    }

    // --- Video Conversions ---
    val allConversions: Flow<List<ConvertedVideo>> = dao.getAllConversions()

    suspend fun insertConversion(conversion: ConvertedVideo): Int {
        return dao.insertConversion(conversion).toInt()
    }

    suspend fun deleteConversion(id: Int) {
        dao.deleteConversionById(id)
    }

    // --- JSON Serialization Helpers ---
    // A robust, lightweight custom JSON serializer/deserializer to avoid external library dependency issues.
    fun serializeScenes(scenes: List<Scene>): String {
        val array = org.json.JSONArray()
        for (scene in scenes) {
            val obj = org.json.JSONObject().apply {
                put("sceneNumber", scene.sceneNumber)
                put("title", scene.title)
                put("visualDescription", scene.visualDescription)
                put("voiceoverText", scene.voiceoverText)
                put("durationSeconds", scene.durationSeconds.toDouble())
                put("sfx", scene.sfx)
                put("transition", scene.transition)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun deserializeScenes(json: String): List<Scene> {
        val list = mutableListOf<Scene>()
        try {
            val array = org.json.JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Scene(
                        sceneNumber = obj.optInt("sceneNumber", i + 1),
                        title = obj.optString("title", "Scene ${i + 1}"),
                        visualDescription = obj.optString("visualDescription", ""),
                        voiceoverText = obj.optString("voiceoverText", ""),
                        durationSeconds = obj.optDouble("durationSeconds", 5.0).toFloat(),
                        sfx = obj.optString("sfx", ""),
                        transition = obj.optString("transition", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
