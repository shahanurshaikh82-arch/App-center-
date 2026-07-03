package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_projects")
data class VideoProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val prompt: String,
    val aspectRatio: String, // "16:9", "9:16", "1:1"
    val style: String, // "Cinematic", "Anime", "3D Cyber", "Neon Synth", "Brutalist Noir"
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val isExported: Boolean = false,
    val scenesJson: String // Serialized List<Scene>
)

data class Scene(
    val sceneNumber: Int,
    val title: String,
    val visualDescription: String,
    val voiceoverText: String,
    val durationSeconds: Float,
    val sfx: String,
    val transition: String
)

@Entity(tableName = "downloaded_videos")
data class DownloadedVideo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val fileSize: Long, // in bytes
    val progress: Float, // 0.0 to 1.0
    val downloadSpeed: String, // e.g., "5.2 MB/s"
    val status: String, // "Downloading", "Completed", "Paused", "Failed"
    val localPath: String,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "converted_videos")
data class ConvertedVideo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sourceTitle: String,
    val targetFormat: String, // "MP4", "GIF", "AVI", "MKV", "MP3", "WAV"
    val resolution: String, // "1080p", "720p", "480p"
    val sizeBytes: Long,
    val localPath: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class TipItem(
    val id: String,
    val title: String,
    val category: String, // "AI Scripting", "Conversion", "Downloader Tricks", "Pro Directing"
    val difficulty: String, // "Beginner", "Intermediate", "Expert"
    val duration: String, // e.g. "3 min read"
    val introduction: String,
    val iconName: String,
    val steps: List<String>
)
