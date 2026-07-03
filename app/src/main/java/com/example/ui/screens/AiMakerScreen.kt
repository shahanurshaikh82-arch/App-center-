package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Scene
import com.example.data.VideoProject
import com.example.ui.theme.*
import com.example.viewmodel.VideoSuiteViewModel
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AiMakerScreen(viewModel: VideoSuiteViewModel) {
    val isGenerating by viewModel.isGenerating.collectAsState()
    val activeProject by viewModel.activeProject.collectAsState()
    val activeScenes by viewModel.activeScenes.collectAsState()
    val projects by viewModel.projects.collectAsState()

    var promptInput by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Cinematic") }
    var selectedDuration by remember { mutableStateOf(15) }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }

    val exportProgress by viewModel.exportProgress.collectAsState()
    val exportLog by viewModel.exportLog.collectAsState()

    val styles = listOf("Cinematic", "Anime", "3D Cyber", "Neon Synth", "Brutalist Noir")
    val durations = listOf(5, 15, 30)
    val aspectRatios = listOf("16:9", "9:16", "1:1")

    // Export overlay
    exportProgress?.let { progress ->
        Dialog(onDismissRequest = {}) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, ElectricPurple.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "COMPILING VIDEO",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = NeonMagenta,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(100.dp),
                            color = ElectricPurple,
                            trackColor = ElectricPurple.copy(alpha = 0.1f),
                            strokeWidth = 6.dp
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = exportLog,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Storyboard Player section
        activeProject?.let { project ->
            item {
                Text(
                    text = "ACTIVE WORKSPACE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ElectricPurple,
                        letterSpacing = 1.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                ActivePlayerCard(
                    project = project,
                    scenes = activeScenes,
                    viewModel = viewModel
                )
            }
        }

        // Project Generator Form Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3E3F3)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Prompt",
                                tint = NeonMagenta,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Create with Gemini AI",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Badge(
                            containerColor = ElectricPurple.copy(alpha = 0.2f),
                            contentColor = CyberTeal
                        ) {
                            Text(text = "gemini-3.5-flash", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Prompt text field
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = {
                            Text(
                                text = "Describe your story (e.g., 'A spaceship launching into a hyperspace portal, celestial bodies spinning, cosmic cinematic look')...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color(0xFFEEF0F8),
                            unfocusedContainerColor = Color(0xFFEEF0F8),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = false,
                        maxLines = 4
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Aspect Ratio Selector
                    Text(
                        text = "Aspect Ratio",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        aspectRatios.forEach { ratio ->
                            val isSelected = selectedAspectRatio == ratio
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ElectricPurple.copy(alpha = 0.2f) else DarkBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) ElectricPurple else DarkSurfaceElevated,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedAspectRatio = ratio }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when(ratio) {
                                            "16:9" -> Icons.Default.AspectRatio
                                            "9:16" -> Icons.Default.StayCurrentPortrait
                                            else -> Icons.Default.CropSquare
                                        },
                                        contentDescription = ratio,
                                        tint = if (isSelected) CyberTeal else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = ratio,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) TextPrimary else TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Style Row Selector
                    Text(
                        text = "Visual Style",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(styles) { style ->
                            val isSelected = selectedStyle == style
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) NeonMagenta.copy(alpha = 0.2f) else DarkBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) NeonMagenta else DarkSurfaceElevated,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedStyle = style }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = style,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Duration Selector
                    Text(
                        text = "Duration",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        durations.forEach { duration ->
                            val isSelected = selectedDuration == duration
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberTeal.copy(alpha = 0.2f) else DarkBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) CyberTeal else DarkSurfaceElevated,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedDuration = duration }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$duration Seconds",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Button
                    Button(
                        onClick = {
                            if (promptInput.isNotEmpty()) {
                                viewModel.generateVideoProject(
                                    promptInput,
                                    selectedStyle,
                                    selectedDuration,
                                    selectedAspectRatio
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricPurple,
                            disabledContainerColor = ElectricPurple.copy(alpha = 0.3f)
                        ),
                        enabled = promptInput.isNotEmpty() && !isGenerating,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = TextPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "Composing Storyboard...", fontWeight = FontWeight.Bold, color = TextPrimary)
                        } else {
                            Icon(imageVector = Icons.Default.VideoCall, contentDescription = "Generate")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Compose AI Video Storyboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Project History Lists
        item {
            Text(
                text = "YOUR PROJECTS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (projects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.VideoLibrary,
                            contentDescription = "No projects",
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No projects created yet.\nDescribe your first idea above!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }

        items(projects) { project ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectProject(project) }
                    .border(
                        1.dp,
                        if (activeProject?.id == project.id) ElectricPurple else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.prompt,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Badge(containerColor = NeonMagenta.copy(alpha = 0.15f), contentColor = NeonMagenta) {
                                Text(text = project.style, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                            Text(
                                text = "${project.durationSeconds}s | ${project.aspectRatio}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.deleteProject(project.id) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete project", tint = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun ActivePlayerCard(
    project: VideoProject,
    scenes: List<Scene>,
    viewModel: VideoSuiteViewModel
) {
    if (scenes.isEmpty()) return

    val playingSceneIndex by viewModel.playingSceneIndex.collectAsState()
    val isPlaying by viewModel.isPlayerPlaying.collectAsState()
    val sceneProgress by viewModel.sceneProgress.collectAsState()

    val currentScene = scenes.getOrNull(playingSceneIndex) ?: scenes.first()

    var sceneTitle by remember(playingSceneIndex, currentScene.title) { mutableStateOf(currentScene.title) }
    var sceneVisualDesc by remember(playingSceneIndex, currentScene.visualDescription) { mutableStateOf(currentScene.visualDescription) }
    var sceneVoiceover by remember(playingSceneIndex, currentScene.voiceoverText) { mutableStateOf(currentScene.voiceoverText) }

    val transitionOptions = listOf("Fade In", "Cross Zoom", "Glitch Whip", "Cut", "Slide Left")
    val musicOptions = listOf("Ambient Synth", "Orchestral Cinematic", "Lofi Beats", "Techno Pulse", "Ethereal Drone")

    // Height calculation depending on aspect ratio
    val playerHeight = when (project.aspectRatio) {
        "9:16" -> 340.dp
        "1:1" -> 240.dp
        else -> 180.dp
    }

    // Full HD Player settings states
    var selectedResolution by remember { mutableStateOf("Full HD 1080p") }
    var hdrEnabled by remember { mutableStateOf(true) }
    var bloomEnabled by remember { mutableStateOf(true) }
    var statsHudEnabled by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ElectricPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Column {
            // Screen Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(playerHeight)
                    .background(Color.Black)
            ) {
                // Mathematical Animated Canvas representing the Scene Render with HD configurations
                SceneVisualCanvas(
                    scene = currentScene,
                    style = project.style,
                    isPlaying = isPlaying,
                    progress = sceneProgress,
                    resolution = selectedResolution,
                    hdrEnabled = hdrEnabled,
                    bloomEnabled = bloomEnabled,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtitle overlays
                if (currentScene.voiceoverText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp, start = 12.dp, end = 12.dp)
                            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentScene.voiceoverText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Info Overlay (REC, Aspect ratio, timer, etc)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) Color.Red else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPlaying) "RENDER LIVE" else "PAUSED",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPlaying) Color.Red else Color.LightGray,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Badge(
                        containerColor = if (selectedResolution.contains("4K") || selectedResolution.contains("1080p")) Color(0xFFFF9F1C) else Color.DarkGray,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = if (selectedResolution.contains("4K")) "4K ULTRA HD" else if (selectedResolution.contains("1080p")) "1080p FULL HD" else if (selectedResolution.contains("720p")) "720p HD" else "480p SD",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "${playingSceneIndex + 1}/${scenes.size} | Scene",
                        fontSize = 9.sp,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Scene Title Bar (top center)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = currentScene.title,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // Render Engine Pipeline HUD Overlay
                if (statsHudEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.85f))
                            .padding(12.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RENDER ENGINE PIPELINE TELEMETRY HUD",
                                    color = Color(0xFF4CC9F0),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "LIVE RENDER",
                                    color = Color.Green,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Output Quality: ${if (selectedResolution.contains("4K")) "3840 × 2160 (Cinema 4K UHD)" else if (selectedResolution.contains("1080p")) "1920 × 1080 (Studio Full HD)" else if (selectedResolution.contains("720p")) "1280 × 720 (HD Ready)" else "854 × 480 (SD Quality)"}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Aspect Ratio: ${project.aspectRatio} (${if (project.aspectRatio == "16:9") "Cinematic Landscape" else if (project.aspectRatio == "9:16") "Vertical Reels" else "Square Format"})", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Frame Refresh: ${if (selectedResolution.contains("4K") || selectedResolution.contains("1080p")) "60.0 fps (Double Buffered Hardware Sync)" else "30.0 fps (Standard Soft Frame)"}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Color Mapping: ${if (hdrEnabled) "Enabled (High-Contrast Rec. 2020 Color Space)" else "Disabled (Standard sRGB Gamut)"}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Bloom Glow Post-FX: ${if (bloomEnabled) "Active (Multi-layered Volumetric Blend 1.8x)" else "Bypassed (No Blend)"}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Estimated Bitrate: ${if (selectedResolution.contains("4K")) "48.2 Mbps (ProRes Stream)" else if (selectedResolution.contains("1080p")) "14.5 Mbps (AVC High-Fidelity)" else if (selectedResolution.contains("720p")) "6.2 Mbps" else "1.8 Mbps"}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Sound Stream: Spatial 256kbps stereo (${currentScene.sfx})", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Active Transitions: ${currentScene.transition}", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text(text = "Renderer Memory: GPU-Tessellated vector fields", color = Color.White, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            // Timeline Progress Slider/Scrubber
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(DarkSurfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(sceneProgress)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(ElectricPurple, NeonMagenta)
                            )
                        )
                )
            }

            // High-Fidelity HD Settings Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceElevated.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // Header with High Quality / Full HD Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.HighQuality,
                            contentDescription = "HD Quality Settings",
                            tint = ElectricPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "FULL HD STUDIO RENDER PANEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = 1.sp
                        )
                    }

                    // Floating HD / Stats / Fullscreen shortcuts
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Stats HUD Toggle Icon
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (statsHudEnabled) ElectricPurple.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { statsHudEnabled = !statsHudEnabled }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "HUD",
                                    tint = if (statsHudEnabled) ElectricPurple else TextSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Telemetry HUD",
                                    fontSize = 9.sp,
                                    color = if (statsHudEnabled) ElectricPurple else TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Fullscreen Cinema Mode Button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Transparent)
                                .clickable { isFullscreen = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = NeonMagenta,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Cinema Screen",
                                    fontSize = 9.sp,
                                    color = NeonMagenta,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Resolution selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val resolutions = listOf("SD 480p", "HD 720p", "Full HD 1080p", "Ultra HD 4K")
                    resolutions.forEach { res ->
                        val isSelected = selectedResolution == res
                        val isUltra = res.contains("4K")
                        val isFull = res.contains("1080p")
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricPurple else DarkSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) ElectricPurple else TextMuted.copy(alpha = 0.2f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedResolution = res }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = res,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                if (isUltra || isFull) {
                                    Text(
                                        text = if (isUltra) "ULTRA-HQ 💎" else "CINEMA ✨",
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else NeonMagenta
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Fine-tuning switches row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // HDR Dynamic Color Map Option
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hdrEnabled) NeonMagenta.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { hdrEnabled = !hdrEnabled }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "HDR Mode",
                            tint = if (hdrEnabled) NeonMagenta else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "HDR Color Mapping",
                            fontSize = 10.sp,
                            fontWeight = if (hdrEnabled) FontWeight.Bold else FontWeight.Medium,
                            color = if (hdrEnabled) NeonMagenta else TextPrimary
                        )
                    }

                    // Volumetric Bloom Glow Option
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (bloomEnabled) CyberTeal.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { bloomEnabled = !bloomEnabled }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Bloom Glow",
                            tint = if (bloomEnabled) CyberTeal else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Volumetric Bloom",
                            fontSize = 10.sp,
                            fontWeight = if (bloomEnabled) FontWeight.Bold else FontWeight.Medium,
                            color = if (bloomEnabled) CyberTeal else TextPrimary
                        )
                    }
                }
            }

            // Controls layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Secondary SFX indicator
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "SFX style",
                        tint = CyberTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = currentScene.sfx,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Playback controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.stopPlayer() },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = DarkSurfaceElevated)
                    ) {
                        Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop", tint = Color.White)
                    }

                    IconButton(
                        onClick = { viewModel.togglePlayer() },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = ElectricPurple),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Compile/Export action
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth(Alignment.End)
                ) {
                    Button(
                        onClick = { viewModel.exportActiveProject() },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Export MP4",
                            tint = NeonMagenta,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Export MP4", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }

            // Horizontal Timeline Cells Scroll
            LazyRow(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(scenes) { index, scene ->
                    val isActive = index == playingSceneIndex
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) ElectricPurple.copy(alpha = 0.15f) else DarkSurfaceElevated
                        ),
                        modifier = Modifier
                            .width(130.dp)
                            .clickable { viewModel.setPlayingSceneIndex(index) }
                            .border(
                                1.dp,
                                if (isActive) ElectricPurple else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SCENE ${scene.sceneNumber}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) CyberTeal else TextMuted
                                )
                                Text(
                                    text = "${scene.durationSeconds}s",
                                    fontSize = 8.sp,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = scene.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = scene.visualDescription,
                                fontSize = 9.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Divider
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = DarkSurfaceElevated
            )

            // Scene Customizer panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Scene",
                        tint = ElectricPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Edit Scene ${playingSceneIndex + 1}: ${currentScene.title}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Scene Title and Duration Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = sceneTitle,
                        onValueChange = {
                            sceneTitle = it
                            viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(title = it))
                        },
                        label = { Text("Scene Title", fontSize = 11.sp, color = TextMuted) },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("scene_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Color(0xFFEEF0F8),
                            unfocusedContainerColor = Color(0xFFEEF0F8)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // Duration Slider/Selector
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .align(Alignment.CenterVertically)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Duration", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                            Text(text = "${String.format("%.1f", currentScene.durationSeconds)}s", fontSize = 11.sp, color = ElectricPurple, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = currentScene.durationSeconds,
                            onValueChange = {
                                viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(durationSeconds = it))
                            },
                            valueRange = 2f..15f,
                            steps = 13,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricPurple,
                                activeTrackColor = ElectricPurple,
                                inactiveTrackColor = TextMuted.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.height(24.dp).testTag("scene_duration_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Visual description / Characters & Actions
                OutlinedTextField(
                    value = sceneVisualDesc,
                    onValueChange = {
                        sceneVisualDesc = it
                        viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(visualDescription = it))
                    },
                    label = { Text("Visual Directions / Characters & Actions", fontSize = 11.sp, color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("scene_visual_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricPurple,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color(0xFFEEF0F8),
                        unfocusedContainerColor = Color(0xFFEEF0F8)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = false,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Voiceover
                OutlinedTextField(
                    value = sceneVoiceover,
                    onValueChange = {
                        sceneVoiceover = it
                        viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(voiceoverText = it))
                    },
                    label = { Text("Voiceover Script / Subtitles", fontSize = 11.sp, color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("scene_voiceover_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricPurple,
                        unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = Color(0xFFEEF0F8),
                        unfocusedContainerColor = Color(0xFFEEF0F8)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = false,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Transition selection
                Text(
                    text = "Scene Transition Effect",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(transitionOptions) { transition ->
                        val isSelected = currentScene.transition.lowercase() == transition.lowercase()
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) ElectricPurple.copy(alpha = 0.2f) else DarkBg)
                                .border(
                                    1.dp,
                                    if (isSelected) ElectricPurple else TextMuted.copy(alpha = 0.3f),
                                    CircleShape
                                )
                                .clickable {
                                    viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(transition = transition))
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = transition,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ElectricPurple else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // SFX/Music selection
                Text(
                    text = "Background Music / Scene Sound Effects",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(musicOptions) { music ->
                        val isSelected = currentScene.sfx.lowercase() == music.lowercase() ||
                                         currentScene.sfx.contains(music, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) NeonMagenta.copy(alpha = 0.2f) else DarkBg)
                                .border(
                                    1.dp,
                                    if (isSelected) NeonMagenta else TextMuted.copy(alpha = 0.3f),
                                    CircleShape
                                )
                                .clickable {
                                    viewModel.updateActiveScene(playingSceneIndex, currentScene.copy(sfx = music))
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = music,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) NeonMagenta else TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Cinema Mode Immersive Dialog Overlay
    if (isFullscreen) {
        Dialog(onDismissRequest = { isFullscreen = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF07070B))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title Header in Cinema mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CINEMA PRO RENDERING",
                                color = NeonMagenta,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = project.prompt,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        IconButton(
                            onClick = { isFullscreen = false },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Exit Cinema",
                                tint = Color.White
                            )
                        }
                    }

                    // Main Dynamic Screen Canvas Box (Cinematic scale)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(1.dp, ElectricPurple.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        SceneVisualCanvas(
                            scene = currentScene,
                            style = project.style,
                            isPlaying = isPlaying,
                            progress = sceneProgress,
                            resolution = selectedResolution,
                            hdrEnabled = hdrEnabled,
                            bloomEnabled = bloomEnabled,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Subtitles Overlay inside Cinema view
                        if (currentScene.voiceoverText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 20.dp, start = 16.dp, end = 16.dp)
                                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = currentScene.voiceoverText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }

                        // Top-left/right indicators inside cinema player
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isPlaying) Color.Red else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlaying) "60 FPS RENDER LIVE (${selectedResolution.uppercase()})" else "PAUSED",
                                    color = if (isPlaying) Color.Red else Color.LightGray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Badge(containerColor = Color.Black.copy(alpha = 0.6f), contentColor = CyberTeal) {
                                Text(
                                    text = "${selectedResolution.uppercase()} • ASPECT ${project.aspectRatio}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Scrubber Bar in Cinema Mode
                    Spacer(modifier = Modifier.height(12.dp))
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(sceneProgress)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(ElectricPurple, NeonMagenta)
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Immersive Media Controls Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Scene ${playingSceneIndex + 1}/${scenes.size}: ${currentScene.title}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.stopPlayer() },
                                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.1f))
                                ) {
                                    Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop", tint = Color.White)
                                }

                                IconButton(
                                    onClick = { viewModel.togglePlayer() },
                                    colors = IconButtonDefaults.iconButtonColors(containerColor = ElectricPurple),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            // Dynamic duration info
                            Text(
                                text = "Elapsed: ${String.format("%.1f", currentScene.durationSeconds * sceneProgress)}s / ${currentScene.durationSeconds}s",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SceneVisualCanvas(
    scene: Scene,
    style: String,
    isPlaying: Boolean,
    progress: Float,
    resolution: String = "Full HD 1080p",
    hdrEnabled: Boolean = true,
    bloomEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Canvas Math-Animation ticks
    val transitionState = rememberInfiniteTransition(label = "vector_field")
    val rotAngle by transitionState.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot"
    )

    val scaleOsc by transitionState.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2
        val centerY = height / 2

        // HD Quality multipliers
        val qualityMultiplier = if (resolution.contains("4K")) 3.2f else if (resolution.contains("1080p")) 2.0f else if (resolution.contains("720p")) 1.2f else 0.6f
        val glowMultiplier = if (bloomEnabled) 1.8f else 0.0f
        val colorVibrancy = if (hdrEnabled) 1.4f else 0.9f

        // Base Background styling based on Visual Style selection
        val bgBrush = when (style) {
            "Neon Synth" -> Brush.radialGradient(
                colors = if (hdrEnabled) {
                    listOf(Color(0xFF5A008A), Color(0xFF250040), Color(0xFF0F001A))
                } else {
                    listOf(Color(0xFF3B0066), Color(0xFF0F001A))
                },
                center = Offset(centerX, centerY),
                radius = width
            )
            "3D Cyber" -> Brush.radialGradient(
                colors = if (hdrEnabled) {
                    listOf(Color(0xFF006673), Color(0xFF002228), Color(0xFF00080A))
                } else {
                    listOf(Color(0xFF003F47), Color(0xFF000C0E))
                },
                center = Offset(centerX, centerY),
                radius = width
            )
            "Brutalist Noir" -> Brush.verticalGradient(
                colors = listOf(Color(0xFF1E1E24), Color(0xFF070708))
            )
            "Anime" -> Brush.linearGradient(
                colors = if (hdrEnabled) {
                    listOf(Color(0xFF2563EB), Color(0xFFC084FC), Color(0xFFDB2777))
                } else {
                    listOf(Color(0xFF1E40AF), Color(0xFF9D174D))
                }
            )
            else -> Brush.radialGradient(
                colors = listOf(Color(0xFF1C0A35), Color(0xFF050209)),
                center = Offset(centerX, centerY),
                radius = width
            )
        }
        drawRect(brush = bgBrush)

        // Mathematical dynamic shapes based on the specific scene data!
        when (style) {
            "Neon Synth" -> {
                // Horizon perspective matrix lines
                val gridY = centerY + 20
                val lineCount = (10 * qualityMultiplier).toInt().coerceIn(6, 30)
                for (i in 0..lineCount) {
                    val angleOffset = -45 + (90 / lineCount) * i
                    val endX = centerX + sin(Math.toRadians(angleOffset.toDouble())).toFloat() * width
                    val endY = height
                    drawLine(
                        color = Color(0xFFF72585).copy(alpha = 0.35f * colorVibrancy),
                        start = Offset(centerX, gridY),
                        end = Offset(endX, endY),
                        strokeWidth = if (qualityMultiplier >= 2.0f) 3f else 1.5f
                    )
                }

                // Bloom Glow behind Sun
                if (bloomEnabled) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFF007F).copy(alpha = 0.3f * glowMultiplier), Color.Transparent)
                        ),
                        radius = 80.dp.toPx() * scaleOsc,
                        center = Offset(centerX, centerY - 10)
                    )
                }

                // Synthwave sun
                val sunRadius = 45.dp.toPx() * scaleOsc
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFF007F),
                            if (hdrEnabled) Color(0xFFFF41A4) else Color(0xFFFF007F),
                            Color(0xFFFFCC00)
                        )
                    ),
                    radius = sunRadius,
                    center = Offset(centerX, centerY - 10)
                )

                // Sun horizontal line slices
                val sliceStep = if (qualityMultiplier >= 2.0f) 8 else 12
                for (sliceY in (centerY - sunRadius.toInt()).toInt() until (centerY + sunRadius.toInt()).toInt() step sliceStep) {
                    if (sliceY > centerY) {
                        val sliceHeight = 3f + (sliceY - centerY) / 8f
                        drawLine(
                            color = Color(0xFF0F001A),
                            start = Offset(centerX - sunRadius, sliceY.toFloat()),
                            end = Offset(centerX + sunRadius, sliceY.toFloat()),
                            strokeWidth = sliceHeight
                        )
                    }
                }

                // High Definition space debris stars twinkling
                if (qualityMultiplier >= 1.2f) {
                    val starCount = (15 * qualityMultiplier).toInt()
                    for (i in 0 until starCount) {
                        val offsetAngle = Math.toRadians((rotAngle / 2f + i * 25).toDouble())
                        val starDistance = (30 + i * 12).dp.toPx() % (width / 2.2f)
                        val starX = centerX + starDistance * cos(offsetAngle).toFloat()
                        val starY = (centerY - 40) + starDistance * sin(offsetAngle).toFloat() * 0.4f
                        if (starY < centerY + 10) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.6f * ((sin(rotAngle + i).toFloat() + 1) / 2)),
                                radius = if (qualityMultiplier >= 2.0f && i % 3 == 0) 3f else 1.5f,
                                center = Offset(starX, starY)
                            )
                        }
                    }
                }
            }

            "3D Cyber" -> {
                // Drawing orbiting vector hexagons
                val radiusBase = 60.dp.toPx() * scaleOsc
                val nestedHexagons = if (qualityMultiplier >= 2.0f) 2 else 1
                
                for (n in 0 until nestedHexagons) {
                    val scaleOffset = if (n == 0) 1.0f else 0.65f
                    val currentRotAngle = if (n == 0) rotAngle else -rotAngle * 1.5f
                    val sides = 6
                    val points = ArrayList<Offset>()
                    for (i in 0 until sides) {
                        val angle = Math.toRadians((currentRotAngle + (360 / sides) * i).toDouble())
                        val x = centerX + radiusBase * scaleOffset * cos(angle).toFloat()
                        val y = centerY + radiusBase * scaleOffset * sin(angle).toFloat()
                        points.add(Offset(x, y))
                    }

                    for (i in points.indices) {
                        val start = points[i]
                        val end = points[(i + 1) % points.size]
                        drawLine(
                            color = if (n == 0) Color(0xFF4CC9F0).copy(alpha = 0.6f * colorVibrancy) else Color(0xFFF72585).copy(alpha = 0.5f * colorVibrancy),
                            start = start,
                            end = end,
                            strokeWidth = if (qualityMultiplier >= 2.0f) 4f else 2f
                        )
                        drawCircle(
                            color = if (n == 0) Color.White else Color(0xFFF72585),
                            radius = if (qualityMultiplier >= 2.0f) 6f else 4f,
                            center = start
                        )
                    }
                }

                // Cyber Particle field orbiting the core
                val particleCount = (12 * qualityMultiplier).toInt()
                for (i in 0 until particleCount) {
                    val pAngle = Math.toRadians((rotAngle * 2.5f + i * 40).toDouble())
                    val pDistance = 40.dp.toPx() + (i * 4).dp.toPx()
                    val px = centerX + pDistance * cos(pAngle).toFloat()
                    val py = centerY + pDistance * sin(pAngle).toFloat()
                    
                    drawCircle(
                        color = Color(0xFF00F5D4).copy(alpha = 0.7f),
                        radius = if (qualityMultiplier >= 2.0f) 3.5f else 2f,
                        center = Offset(px, py)
                    )
                }

                // Bloom Core
                if (bloomEnabled) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4CC9F0).copy(alpha = 0.35f * glowMultiplier), Color.Transparent)
                        ),
                        radius = 50.dp.toPx() * scaleOsc,
                        center = Offset(centerX, centerY)
                    )
                }

                // Center glowing sphere core
                drawCircle(
                    color = Color(0xFF4CC9F0).copy(alpha = 0.3f * colorVibrancy),
                    radius = 30.dp.toPx(),
                    center = Offset(centerX, centerY)
                )
            }

            "Brutalist Noir" -> {
                // Diagonal heavy structural blocks
                val rectWidth = 80.dp.toPx() * (if (qualityMultiplier >= 2.0f) 1.2f else 1.0f)
                val rectHeight = 160.dp.toPx() * (if (qualityMultiplier >= 2.0f) 1.1f else 1.0f)
                val skewOffset = (progress * 40).dp.toPx()

                // Extra background contrast lines for HD modes
                if (qualityMultiplier >= 1.2f) {
                    for (i in -2..2) {
                        val offsetLine = i * 40.dp.toPx()
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(0f, centerY + offsetLine + skewOffset),
                            end = Offset(width, centerY + offsetLine - skewOffset),
                            strokeWidth = 2f
                        )
                    }
                }

                drawRect(
                    color = Color.White.copy(alpha = 0.15f * colorVibrancy),
                    size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
                    topLeft = Offset(centerX - rectWidth / 2 - skewOffset, centerY - rectHeight / 2)
                )

                drawLine(
                    color = Color.White.copy(alpha = 0.4f * colorVibrancy),
                    start = Offset(0f, centerY + skewOffset),
                    end = Offset(width, centerY - skewOffset),
                    strokeWidth = if (qualityMultiplier >= 2.0f) 6f else 4f
                )

                // Grain / film noise simulation in Brutalist
                if (qualityMultiplier >= 2.0f) {
                    val lines = 8
                    for (i in 0 until lines) {
                        val noiseX = (width * ((progress * (1f + i * 0.13f)) % 1f))
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(noiseX, 0f),
                            end = Offset(noiseX, height),
                            strokeWidth = 1f
                        )
                    }
                }
            }

            "Anime" -> {
                // Particle sparkles
                val sparkleCount = (8 * qualityMultiplier).toInt().coerceAtLeast(4)
                for (i in 0 until sparkleCount) {
                    val localAngle = Math.toRadians((rotAngle + (360 / sparkleCount) * i).toDouble())
                    val currentProgressRadius = ((progress + i / sparkleCount.toFloat()) % 1f) * (width / 2.2f)
                    val starX = centerX + currentProgressRadius * cos(localAngle).toFloat()
                    val starY = centerY + currentProgressRadius * sin(localAngle).toFloat()

                    // Bloom on individual sparkles in UHD
                    if (bloomEnabled && qualityMultiplier >= 2.0f) {
                        drawCircle(
                            color = Color(0xFFFFD166).copy(alpha = 0.25f * glowMultiplier),
                            radius = 12f,
                            center = Offset(starX, starY)
                        )
                    }

                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFD166).copy(alpha = 0.85f * colorVibrancy) else Color(0xFF00F5D4).copy(alpha = 0.85f * colorVibrancy),
                        radius = if (qualityMultiplier >= 2.0f) 8f else 5f,
                        center = Offset(starX, starY)
                    )
                }

                // Ambient light halos in Anime HDR mode
                if (hdrEnabled && bloomEnabled) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFC084FC).copy(alpha = 0.2f * glowMultiplier), Color.Transparent)
                        ),
                        radius = 140.dp.toPx() * scaleOsc,
                        center = Offset(centerX + 20.dp.toPx(), centerY - 20.dp.toPx())
                    )
                }

                // Inner spiral galaxy
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFEF476F).copy(alpha = 0.35f * colorVibrancy), Color.Transparent)
                    ),
                    radius = 90.dp.toPx() * scaleOsc,
                    center = Offset(centerX, centerY)
                )
            }

            else -> {
                // Classic Cinematic spatial particles
                val circles = (5 * qualityMultiplier).toInt().coerceIn(3, 10)
                for (i in 1..circles) {
                    val ringRadius = (20 * i).dp.toPx() * scaleOsc
                    drawCircle(
                        color = Color(0xFF9D4EDD).copy(alpha = (0.22f / i) * colorVibrancy),
                        radius = ringRadius,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = if (qualityMultiplier >= 2.0f) 3f else 1.5f)
                    )
                }

                // Extra orbiting dust rings
                if (qualityMultiplier >= 2.0f) {
                    val extraRadius = 75.dp.toPx()
                    val points = 3
                    for (i in 0 until points) {
                        val angle = Math.toRadians((rotAngle * 1.8f + (360 / points) * i).toDouble())
                        val dX = centerX + extraRadius * cos(angle).toFloat()
                        val dY = centerY + extraRadius * sin(angle).toFloat()
                        
                        // Glow around sub-beacons
                        if (bloomEnabled) {
                            drawCircle(
                                color = Color(0xFFFF70A6).copy(alpha = 0.3f),
                                radius = 12f,
                                center = Offset(dX, dY)
                            )
                        }
                        drawCircle(
                            color = Color.White,
                            radius = 4f,
                            center = Offset(dX, dY)
                        )
                    }
                }

                // Core bloom
                if (bloomEnabled) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF9D4EDD).copy(alpha = 0.4f * glowMultiplier), Color.Transparent)
                        ),
                        radius = 35.dp.toPx() * scaleOsc,
                        center = Offset(centerX, centerY)
                    )
                }

                // Core beacon
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFF9D4EDD).copy(alpha = 0.85f * colorVibrancy))
                    ),
                    radius = 12.dp.toPx() * scaleOsc,
                    center = Offset(centerX, centerY)
                )
            }
        }
    }
}
