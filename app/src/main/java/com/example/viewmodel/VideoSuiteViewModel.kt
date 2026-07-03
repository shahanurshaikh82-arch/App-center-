package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class VideoSearchResult(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val duration: String,
    val author: String,
    val views: String,
    val url: String,
    val thumbnailUrl: String,
    val sizeBytes: Long
)

class VideoSuiteViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "VideoSuiteViewModel"
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.videoSuiteDao())

    // --- AI Maker States ---
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating = _isGenerating.asStateFlow()

    private val _activeProject = MutableStateFlow<VideoProject?>(null)
    val activeProject = _activeProject.asStateFlow()

    private val _activeScenes = MutableStateFlow<List<Scene>>(emptyList())
    val activeScenes = _activeScenes.asStateFlow()

    val projects: StateFlow<List<VideoProject>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Player States
    private val _isPlayerPlaying = MutableStateFlow(false)
    val isPlayerPlaying = _isPlayerPlaying.asStateFlow()

    private val _playingSceneIndex = MutableStateFlow(0)
    val playingSceneIndex = _playingSceneIndex.asStateFlow()

    private val _sceneProgress = MutableStateFlow(0f) // 0.0 to 1.0 representing active scene progress
    val sceneProgress = _sceneProgress.asStateFlow()

    private var playerJob: Job? = null

    // Export states
    private val _exportProgress = MutableStateFlow<Float?>(null) // null when not exporting
    val exportProgress = _exportProgress.asStateFlow()

    private val _exportLog = MutableStateFlow("")
    val exportLog = _exportLog.asStateFlow()

    // --- Converter States ---
    private val _isConverting = MutableStateFlow(false)
    val isConverting = _isConverting.asStateFlow()

    private val _conversionProgress = MutableStateFlow(0f)
    val conversionProgress = _conversionProgress.asStateFlow()

    private val _conversionLogs = MutableStateFlow<List<String>>(emptyList())
    val conversionLogs = _conversionLogs.asStateFlow()

    private val _conversionSource = MutableStateFlow<DownloadedVideo?>(null)
    val conversionSource = _conversionSource.asStateFlow()

    val conversionsHistory: StateFlow<List<ConvertedVideo>> = repository.allConversions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Downloader States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<VideoSearchResult>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    val downloads: StateFlow<List<DownloadedVideo>> = repository.allDownloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val downloadJobs = mutableMapOf<Int, Job>()

    // --- Tips Catalog ---
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _tipsSearchQuery = MutableStateFlow("")
    val tipsSearchQuery = _tipsSearchQuery.asStateFlow()

    val tips: StateFlow<List<TipItem>> = combine(_selectedCategory, _tipsSearchQuery) { category, query ->
        val list = getPrepopulatedTips()
        list.filter { tip ->
            val matchesCategory = (category == "All" || tip.category.lowercase() == category.lowercase())
            val matchesQuery = (query.isEmpty() || tip.title.contains(query, ignoreCase = true) || tip.introduction.contains(query, ignoreCase = true))
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), getPrepopulatedTips())

    init {
        // Initialize with default search results
        searchVideos("trending animation clips")
    }

    // ==========================================
    // AI MAKER ACTIONS
    // ==========================================

    fun generateVideoProject(prompt: String, style: String, duration: Int, ratio: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            try {
                val project = withContext(Dispatchers.IO) {
                    repository.createProject(prompt, style, duration, ratio)
                }
                selectProject(project)
                startPlayer()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate AI storyboard", e)
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun selectProject(project: VideoProject) {
        _activeProject.value = project
        _activeScenes.value = repository.deserializeScenes(project.scenesJson)
        stopPlayer()
    }

    fun updateActiveScene(sceneIndex: Int, updatedScene: Scene) {
        val currentProject = _activeProject.value ?: return
        val currentScenes = _activeScenes.value.toMutableList()
        if (sceneIndex in currentScenes.indices) {
            currentScenes[sceneIndex] = updatedScene
            _activeScenes.value = currentScenes
            
            // Save to database
            viewModelScope.launch(Dispatchers.IO) {
                val updatedJson = repository.serializeScenes(currentScenes)
                val updatedProject = currentProject.copy(scenesJson = updatedJson)
                repository.updateProject(updatedProject)
                _activeProject.value = updatedProject
            }
        }
    }

    fun deleteProject(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProject(id)
            if (_activeProject.value?.id == id) {
                _activeProject.value = null
                _activeScenes.value = emptyList()
                stopPlayer()
            }
        }
    }

    // AI Scene Player Loop
    fun togglePlayer() {
        if (_isPlayerPlaying.value) {
            pausePlayer()
        } else {
            startPlayer()
        }
    }

    private fun startPlayer() {
        val scenes = _activeScenes.value
        if (scenes.isEmpty()) return

        _isPlayerPlaying.value = true
        playerJob?.cancel()
        playerJob = viewModelScope.launch {
            if (_playingSceneIndex.value >= scenes.size) {
                _playingSceneIndex.value = 0
            }

            while (_playingSceneIndex.value < scenes.size && _isPlayerPlaying.value) {
                val currentScene = scenes[_playingSceneIndex.value]
                val totalSteps = 50 // Progress increments
                val stepDelay = (currentScene.durationSeconds * 1000 / totalSteps).toLong()

                for (step in 1..totalSteps) {
                    if (!_isPlayerPlaying.value) break
                    _sceneProgress.value = step.toFloat() / totalSteps
                    delay(stepDelay)
                }

                if (_isPlayerPlaying.value) {
                    _playingSceneIndex.value++
                    _sceneProgress.value = 0f
                }
            }

            if (_playingSceneIndex.value >= scenes.size) {
                _isPlayerPlaying.value = false
                _playingSceneIndex.value = 0
                _sceneProgress.value = 0f
            }
        }
    }

    private fun pausePlayer() {
        _isPlayerPlaying.value = false
        playerJob?.cancel()
    }

    fun stopPlayer() {
        _isPlayerPlaying.value = false
        playerJob?.cancel()
        _playingSceneIndex.value = 0
        _sceneProgress.value = 0f
    }

    fun setPlayingSceneIndex(index: Int) {
        val scenes = _activeScenes.value
        if (index in scenes.indices) {
            _playingSceneIndex.value = index
            _sceneProgress.value = 0f
            if (_isPlayerPlaying.value) {
                startPlayer()
            }
        }
    }

    // Export AI Video as Simulated MP4
    fun exportActiveProject() {
        val project = _activeProject.value ?: return
        val scenes = _activeScenes.value
        if (scenes.isEmpty()) return

        viewModelScope.launch {
            _exportProgress.value = 0f
            _exportLog.value = "Starting project exporter core..."
            delay(500)

            val logs = listOf(
                "Analyzing generated script nodes...",
                "Synthesizing high-fidelity audio frequencies...",
                "Equalizing sound effects and audio tracks...",
                "Compiling individual visual storyboard cells...",
                "Applying transitions: fade-ins, cross-zooms, glitch cuts...",
                "Multiplexing audio-visual tracks to MP4 container...",
                "Writing metadata blocks..."
            )

            for (i in logs.indices) {
                _exportLog.value = logs[i]
                val currentProgress = (i + 1).toFloat() / logs.size
                
                // Let progress build over a few frames
                val steps = 5
                for (step in 1..steps) {
                    _exportProgress.value = (i.toFloat() / logs.size) + (step.toFloat() / steps / logs.size)
                    delay(150)
                }
            }

            // Save to Downloads Database as a completed download!
            val filename = "AI_Video_${project.style.replace(" ", "_")}_${System.currentTimeMillis() % 10000}.mp4"
            val fileSizeBytes = project.durationSeconds * 2450000L // 2.4MB per second approx
            
            val download = DownloadedVideo(
                title = "[AI Creation] - Prompt: ${project.prompt.take(40)}...",
                url = "Local AI Studio Synthesizer",
                fileSize = fileSizeBytes,
                progress = 1.0f,
                downloadSpeed = "N/A",
                status = "Completed",
                localPath = "/movies/$filename",
                durationSeconds = project.durationSeconds
            )

            withContext(Dispatchers.IO) {
                repository.insertDownload(download)
            }

            _exportLog.value = "Compilation completed successfully! Saved to Library."
            delay(1000)
            _exportProgress.value = null
        }
    }

    // ==========================================
    // CONVERTER ACTIONS
    // ==========================================

    fun selectConversionSource(video: DownloadedVideo) {
        _conversionSource.value = video
    }

    fun startConversion(targetFormat: String, resolution: String) {
        val source = _conversionSource.value ?: return
        viewModelScope.launch {
            _isConverting.value = true
            _conversionProgress.value = 0f
            _conversionLogs.value = emptyList()

            addLog("[Transcoder v3.1] Initializing conversion job")
            delay(400)
            addLog("[FFmpeg] Opening source file: ${source.localPath}")
            addLog("[FFmpeg] Input properties: H.264 video, AAC audio, ${source.durationSeconds}s")
            delay(400)
            addLog("[Transcoder] Target format requested: $targetFormat @ $resolution")
            delay(500)

            val steps = 10
            for (step in 1..steps) {
                _conversionProgress.value = step.toFloat() / steps
                when (step) {
                    2 -> addLog("[FFmpeg] Decoding raw video frame streams...")
                    4 -> addLog("[Transcoder] Rescaling frames to $resolution")
                    6 -> addLog("[FFmpeg] Re-encoding video tracks into target codec: ${getCodec(targetFormat)}")
                    8 -> addLog("[FFmpeg] Demuxing AAC audio track and equalizing levels...")
                    9 -> addLog("[Transcoder] Multiplexing container blocks")
                }
                delay(300)
            }

            // Save converted entry
            val finalFilename = source.localPath.substringBeforeLast(".") + "." + targetFormat.lowercase()
            val finalSize = (source.fileSize * getMultiplier(targetFormat)).toLong()

            val conversion = ConvertedVideo(
                sourceTitle = source.title,
                targetFormat = targetFormat,
                resolution = resolution,
                sizeBytes = finalSize,
                localPath = finalFilename
            )

            withContext(Dispatchers.IO) {
                repository.insertConversion(conversion)
            }

            addLog("[Transcoder] Conversion finished! File written to: $finalFilename (${formatBytes(finalSize)})")
            delay(1000)
            _isConverting.value = false
            _conversionSource.value = null
        }
    }

    private fun addLog(message: String) {
        _conversionLogs.value = _conversionLogs.value + message
    }

    private fun getCodec(format: String) = when(format) {
        "MP4" -> "H.264 / MPEG-4 AVC"
        "GIF" -> "Graphics Interchange Format (Raster GIF)"
        "AVI" -> "MPEG-4 Part 2"
        "MKV" -> "VP9 WebM"
        "MP3" -> "LAME MP3 (Audio Stream)"
        else -> "PCM 16-bit Lossless"
    }

    private fun getMultiplier(format: String) = when(format) {
        "GIF" -> 0.4f
        "MP3" -> 0.15f
        "WAV" -> 0.25f
        else -> 0.95f
    }

    fun deleteConversion(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteConversion(id)
        }
    }

    // ==========================================
    // DOWNLOADER ACTIONS
    // ==========================================

    fun searchVideos(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _isSearching.value = true
            delay(1200) // Beautiful network delay simulation

            val list = if (query.isEmpty() || query == "trending animation clips") {
                getTrendingMockVideos()
            } else {
                getSearchMockVideos(query)
            }
            _searchResults.value = list
            _isSearching.value = false
        }
    }

    fun startDownload(title: String, url: String, sizeBytes: Long, durationSeconds: Int) {
        viewModelScope.launch {
            val download = DownloadedVideo(
                title = title,
                url = url,
                fileSize = sizeBytes,
                progress = 0f,
                downloadSpeed = "Connecting...",
                status = "Downloading",
                localPath = "/downloads/${title.replace(" ", "_").lowercase()}.mp4",
                durationSeconds = durationSeconds
            )

            val id = withContext(Dispatchers.IO) {
                repository.insertDownload(download).toInt()
            }

            // Launch an independent task for simulating active download
            val job = viewModelScope.launch {
                simulateDownload(id, sizeBytes)
            }
            downloadJobs[id] = job
        }
    }

    private suspend fun simulateDownload(id: Int, totalBytes: Long) {
        var currentProgress = 0f
        val steps = 20
        var currentBytes = 0L

        while (currentProgress < 1.0f) {
            delay(600) // tick frequency

            // Fetch current download status to verify if it has been paused or cancelled
            val currentDl = downloads.value.find { it.id == id }
            if (currentDl == null) {
                // Was deleted or cancelled
                break
            }
            if (currentDl.status == "Paused") {
                // Downloading loop holds on this task
                continue
            }

            val stepProgress = 1f / steps
            currentProgress += stepProgress
            if (currentProgress > 1f) currentProgress = 1f

            val randomSpeedMbps = (35..75).random().toFloat() / 10f
            val speedString = "${String.format("%.1f", randomSpeedMbps)} MB/s"

            repository.updateDownloadProgress(
                id = id,
                status = if (currentProgress >= 1f) "Completed" else "Downloading",
                progress = currentProgress,
                speed = if (currentProgress >= 1f) "N/A" else speedString
            )
        }
        downloadJobs.remove(id)
    }

    fun pauseDownload(id: Int) {
        viewModelScope.launch {
            downloadJobs[id]?.cancel()
            downloadJobs.remove(id)
            repository.updateDownloadProgress(id, "Paused", getDownloadProgress(id), "0.0 KB/s")
        }
    }

    fun resumeDownload(id: Int) {
        val download = downloads.value.find { it.id == id } ?: return
        viewModelScope.launch {
            repository.updateDownloadProgress(id, "Downloading", download.progress, "Connecting...")
            val job = viewModelScope.launch {
                simulateDownload(id, download.fileSize)
            }
            downloadJobs[id] = job
        }
    }

    private fun getDownloadProgress(id: Int): Float {
        return downloads.value.find { it.id == id }?.progress ?: 0f
    }

    fun deleteDownload(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            downloadJobs[id]?.cancel()
            downloadJobs.remove(id)
            repository.deleteDownload(id)
        }
    }

    // ==========================================
    // TIPS AND GUIDES ACTIONS
    // ==========================================

    fun selectTipsCategory(category: String) {
        _selectedCategory.value = category
    }

    fun searchTips(query: String) {
        _tipsSearchQuery.value = query
    }

    // ==========================================
    // DATA MOCK GENERATORS
    // ==========================================

    private fun getTrendingMockVideos(): List<VideoSearchResult> {
        return listOf(
            VideoSearchResult(
                title = "Amazing Electric Cyberpunk Synthwave Loop",
                duration = "0:30",
                author = "RetroAesthetic Beats",
                views = "450K views",
                url = "https://example.com/videos/synthwave_loop.mp4",
                thumbnailUrl = "synthwave",
                sizeBytes = 25000000L
            ),
            VideoSearchResult(
                title = "Stunning Cinematic Forest Drone Footage (4K)",
                duration = "0:45",
                author = "Skyline Drone Graphics",
                views = "1.2M views",
                url = "https://example.com/videos/cinematic_forest.mp4",
                thumbnailUrl = "forest",
                sizeBytes = 55000000L
            ),
            VideoSearchResult(
                title = "Lo-Fi Hip Hop Ambient Animation Background",
                duration = "1:00",
                author = "ChillHop Lounge",
                views = "890K views",
                url = "https://example.com/videos/lofi_ambient.mp4",
                thumbnailUrl = "lofi",
                sizeBytes = 32000000L
            )
        )
    }

    private fun getSearchMockVideos(query: String): List<VideoSearchResult> {
        return listOf(
            VideoSearchResult(
                title = "Mastering $query in 60 Seconds - Best Techniques",
                duration = "1:00",
                author = "Pro Video Academy",
                views = "52K views",
                url = "https://example.com/videos/${query.lowercase().replace(" ", "_")}_mastery.mp4",
                thumbnailUrl = "academy",
                sizeBytes = 45000000L
            ),
            VideoSearchResult(
                title = "Dynamic $query Animation Shorts - Cinematic Style",
                duration = "0:15",
                author = "Visual Craft Studio",
                views = "15K views",
                url = "https://example.com/videos/${query.lowercase().replace(" ", "_")}_style.mp4",
                thumbnailUrl = "visual",
                sizeBytes = 18000000L
            ),
            VideoSearchResult(
                title = "$query Free Stock Loop Background Overlay",
                duration = "0:30",
                author = "Motion Stock Library",
                views = "120K views",
                url = "https://example.com/videos/${query.lowercase().replace(" ", "_")}_loop.mp4",
                thumbnailUrl = "stock",
                sizeBytes = 28000000L
            )
        )
    }

    private fun getPrepopulatedTips(): List<TipItem> {
        return listOf(
            TipItem(
                id = "tip_1",
                title = "Prompt Engineering for Epic AI Storyboards",
                category = "AI Scripting",
                difficulty = "Beginner",
                duration = "2 min read",
                introduction = "Unlock highly immersive scripts and dramatic camera directions from Gemini. The prompt is your camera lens.",
                iconName = "auto_awesome",
                steps = listOf(
                    "Define an atmospheric aesthetic vibe (e.g. 'Brutalist Cyberpunk', 'Pastel Watercolor', 'Cinematic Anime').",
                    "Add active direction directives like 'Whip-pan tracking shot', 'Slow geometric scale', or 'High-contrast lens flares'.",
                    "Specify emotional pacing of the voiceover narrative (e.g., 'A low, whispering dramatic tone').",
                    "Review scene transition hints like 'Cross-dissolve to a close-up tracking element'."
                )
            ),
            TipItem(
                id = "tip_2",
                title = "How to Convert Videos Without Quality Loss",
                category = "Conversion",
                difficulty = "Intermediate",
                duration = "3 min read",
                introduction = "Avoid compression artifacts and stream bottlenecks. Understand bitrate and resolution scales.",
                iconName = "transform",
                steps = listOf(
                    "Select MP4 with H.264 wrapper if you need the ultimate playback compatibility on mobile and web.",
                    "Select GIF only for loops under 10 seconds. GIF does not support audio tracks and compresses colors to a 256-palette.",
                    "Extract pure background scores or voice tracks by converting source video to MP3 or WAV formats.",
                    "Ensure target resolution matches the aspect ratio to prevent letterboxing or stretching."
                )
            ),
            TipItem(
                id = "tip_3",
                title = "Maximize Downloader Connection Bandwidth",
                category = "Downloader Tricks",
                difficulty = "Expert",
                duration = "4 min read",
                introduction = "Tips on how to download large video assets securely, pause during connection hops, and organize libraries.",
                iconName = "download",
                steps = listOf(
                    "Utilize direct URL grabs for immediate server streams.",
                    "Leverage Pause & Resume states when transferring files larger than 100MB over cellular data.",
                    "Instantly send successful downloads directly to the Converter tab using the conversion shortcut icon.",
                    "Save offline storage space by compressing heavy files through resolution down-scaling (1080p to 720p)."
                )
            ),
            TipItem(
                id = "tip_4",
                title = "Creative Cinematic Directing Rules",
                category = "Pro Directing",
                difficulty = "Intermediate",
                duration = "3 min read",
                introduction = "Compose stunning storyboards using classic film theory, rule of thirds, and dynamic lighting presets.",
                iconName = "movie",
                steps = listOf(
                    "Keep scene durations between 4 to 8 seconds to maintain visual focus and drive viewer interest.",
                    "Vary camera perspectives: Alternate close-up emotional dialogue scenes with wide environmental establishing shots.",
                    "Align auditory beats with visual cuts. High energy tracks require fast glitch edits; ambient synth tracks demand slow fades.",
                    "Ensure text safe zones on 9:16 vertical shorts layouts to prevent platform interface clipping."
                )
            )
        )
    }

    // Utils
    fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", bytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }
}
