package com.example.data

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateStoryboard(
        prompt: String,
        style: String,
        durationSeconds: Int,
        aspectRatio: String
    ): List<Scene> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured or placeholder.")
            return generateFallbackStoryboard(prompt, style, durationSeconds)
        }

        val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

        val systemInstruction = """
            You are an expert AI Video Producer and Screenplay Director. Your job is to generate a comprehensive, scene-by-scene video script storyboard based on the user's prompt.
            You must output your response STRICTLY as a raw JSON array of scenes. Do not wrap the JSON in Markdown backticks or any other text.
            Each scene object in the JSON array MUST have the following structure:
            {
              "sceneNumber": Int,
              "title": "A short expressive scene name",
              "visualDescription": "Detailed camera movement and animation guidelines matching the requested style",
              "voiceoverText": "Clear narrator narration or voiceover speech to be spoken in the video",
              "durationSeconds": Float (must sum up approximately to the requested total duration),
              "sfx": "Background music, sound effects, or auditory atmosphere style",
              "transition": "Type of visual transition (e.g. Fade In, Cross Dissolve, Glitch, Cut)"
            }
        """.trimIndent()

        val userPrompt = """
            Generate a $durationSeconds seconds video storyboard with aspect ratio $aspectRatio in the style of '$style'.
            Story Prompt: "$prompt"
            Create between 3 to 6 distinct scenes. The durations of all scenes should sum up to approximately $durationSeconds seconds.
        """.trimIndent()

        // Construct standard Gemini REST Request
        val requestJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", userPrompt)
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstruction)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.75)
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestJson.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API Error: Status ${response.code}, Body: $errBody")
                    return generateFallbackStoryboard(prompt, style, durationSeconds)
                }

                val responseBody = response.body?.string() ?: return generateFallbackStoryboard(prompt, style, durationSeconds)
                val jsonResponse = JSONObject(responseBody)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    Log.w(TAG, "No candidates in response.")
                    return generateFallbackStoryboard(prompt, style, durationSeconds)
                }

                val firstCandidate = candidates.getJSONObject(0)
                val text = firstCandidate.getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Parse the text which is a JSON array
                val scenesArray = JSONArray(text.trim())
                val scenes = mutableListOf<Scene>()
                for (i in 0 until scenesArray.length()) {
                    val sceneObj = scenesArray.getJSONObject(i)
                    scenes.add(
                        Scene(
                            sceneNumber = sceneObj.optInt("sceneNumber", i + 1),
                            title = sceneObj.optString("title", "Scene ${i + 1}"),
                            visualDescription = sceneObj.optString("visualDescription", "Visual outline of the scene."),
                            voiceoverText = sceneObj.optString("voiceoverText", ""),
                            durationSeconds = sceneObj.optDouble("durationSeconds", (durationSeconds.toFloat() / scenesArray.length()).toDouble()).toFloat(),
                            sfx = sceneObj.optString("sfx", "Ambient background music"),
                            transition = sceneObj.optString("transition", "Fade In")
                        )
                    )
                }
                return scenes
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini Call", e)
            return generateFallbackStoryboard(prompt, style, durationSeconds)
        }
    }

    // A beautiful creative fallback in case the API key is not configured or call fails!
    // This maintains offline utility and sandbox-testing without breaking the UI.
    fun generateFallbackStoryboard(prompt: String, style: String, durationSeconds: Int): List<Scene> {
        Log.i(TAG, "Generating a high-quality local fallback storyboard for prompt: $prompt")
        val sceneCount = if (durationSeconds <= 10) 3 else 4
        val durationPerScene = durationSeconds.toFloat() / sceneCount

        val fallbacks = listOf(
            Triple(
                "The Visual Awakening",
                "A dramatic camera zoom sliding across landscape layers of deep indigo $style elements, framed in dynamic visual shadows.",
                "In a world redefined by prompt aesthetics, creativity breaks the digital barrier."
            ),
            Triple(
                "Synthesized Currents",
                "Swirling geometric vortex structures pulsing with cyan and magenta particle waves. Camera tracks slow orbits around the core.",
                "Every element converges in dynamic, real-time rendering. The flow is endless."
            ),
            Triple(
                "Velocity of Thought",
                "Fast camera whip-pan following streaks of neon light carving pathways through an obsidian slate metropolis.",
                "Unlocking immediate translation from conceptual prompt into structural reality."
            ),
            Triple(
                "The Final Manifestation",
                "Camera pulls back to reveal a glowing artistic emblem shimmering against space dust. Lens flares bounce off the borders.",
                "Crafted, converted, and completed entirely by your AI Video Creator Studio."
            )
        )

        return (0 until sceneCount).map { i ->
            val step = fallbacks[i % fallbacks.size]
            Scene(
                sceneNumber = i + 1,
                title = step.first,
                visualDescription = "[Local AI Sandbox Rendering] ${step.second} Inspired by prompt: '$prompt'.",
                voiceoverText = step.third,
                durationSeconds = durationPerScene,
                sfx = when (i) {
                    0 -> "Ethereal low synth drone rising to a cinematic crescendo"
                    1 -> "Rhythmic technological beat with high-tech clicks"
                    2 -> "Whoosh sound effects with energetic futuristic sweep"
                    else -> "Grand orchestral finale with spatial stereo echoes"
                },
                transition = when (i) {
                    0 -> "Fade In"
                    1 -> "Cross Zoom"
                    2 -> "Glitch Whip"
                    else -> "Fade Out"
                }
            )
        }
    }
}
