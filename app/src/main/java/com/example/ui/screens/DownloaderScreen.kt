package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DownloadedVideo
import com.example.ui.theme.*
import com.example.viewmodel.VideoSearchResult
import com.example.viewmodel.VideoSuiteViewModel

@Composable
fun DownloaderScreen(
    viewModel: VideoSuiteViewModel,
    onNavigateToConverter: () -> Unit
) {
    val downloads by viewModel.downloads.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()

    var urlInput by remember { mutableStateOf("") }
    var searchQueryInput by remember { mutableStateOf("") }

    // Partition downloads
    val activeDownloads = remember(downloads) {
        downloads.filter { it.status != "Completed" }
    }
    val completedLibrary = remember(downloads) {
        downloads.filter { it.status == "Completed" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header ---
        item {
            Text(
                text = "VIDEO DOWNLOADER",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ElectricPurple,
                    letterSpacing = 1.5.sp
                )
            )
        }

        // --- URL Direct Grabber Panel ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = "URL Link",
                            tint = CyberTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Direct URL Stream Grabber",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            placeholder = { Text(text = "Paste direct video stream URL...", fontSize = 12.sp, color = TextMuted) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("url_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricPurple,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color(0xFFEEF0F8),
                                unfocusedContainerColor = Color(0xFFEEF0F8),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = CircleShape,
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (urlInput.isNotEmpty()) {
                                    val filename = "Grabbed_Stream_${System.currentTimeMillis() % 1000}.mp4"
                                    viewModel.startDownload(
                                        title = filename,
                                        url = urlInput,
                                        sizeBytes = (20000000L..80000000L).random(),
                                        durationSeconds = (15..90).random()
                                    )
                                    urlInput = ""
                                }
                            },
                            enabled = urlInput.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(text = "Grab", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Search Query Panel ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = NeonMagenta,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search Videos By Query",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQueryInput,
                            onValueChange = { searchQueryInput = it },
                            placeholder = { Text(text = "Search terms (e.g., 'anime landscape', 'lofi loop')...", fontSize = 12.sp, color = TextMuted) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonMagenta,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color(0xFFEEF0F8),
                                unfocusedContainerColor = Color(0xFFEEF0F8),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = CircleShape,
                            singleLine = true
                        )

                        IconButton(
                            onClick = { viewModel.searchVideos(searchQueryInput) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = DarkSurfaceElevated),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search videos", tint = TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Search feeds listing
                    if (isSearching) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = NeonMagenta)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Indexing video streams...",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    } else if (searchResults.isEmpty()) {
                        Text(
                            text = "No results found. Try search keywords.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            searchResults.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DarkSurfaceElevated, RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Visual Mock Thumbnail representation
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(ElectricPurple.copy(alpha = 0.5f), NeonMagenta.copy(alpha = 0.5f))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Movie,
                                            contentDescription = "Video Thumbnail",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(2.dp)
                                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(text = item.duration, fontSize = 8.sp, color = Color.White)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.author} | ${item.views}",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = viewModel.formatBytes(item.sizeBytes),
                                            fontSize = 9.sp,
                                            color = CyberTeal,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.startDownload(
                                                title = item.title,
                                                url = item.url,
                                                sizeBytes = item.sizeBytes,
                                                durationSeconds = parseDuration(item.duration)
                                            )
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(containerColor = ElectricPurple)
                                    ) {
                                        Icon(imageVector = Icons.Default.Download, contentDescription = "Grab", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Active Downloads Panel ---
        if (activeDownloads.isNotEmpty()) {
            item {
                Text(
                    text = "ACTIVE DOWNLOADS",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = CyberTeal,
                        letterSpacing = 1.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(activeDownloads) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Badge(
                                containerColor = if (item.status == "Downloading") ElectricPurple.copy(alpha = 0.2f) else DarkBg,
                                contentColor = if (item.status == "Downloading") CyberTeal else TextMuted
                            ) {
                                Text(text = item.status, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { item.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = CyberTeal,
                            trackColor = DarkBg
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${viewModel.formatBytes((item.fileSize * item.progress).toLong())} / ${viewModel.formatBytes(item.fileSize)} | ${item.downloadSpeed}",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                fontFamily = FontFamily.Monospace
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (item.status == "Downloading") {
                                    IconButton(
                                        onClick = { viewModel.pauseDownload(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                } else if (item.status == "Paused") {
                                    IconButton(
                                        onClick = { viewModel.resumeDownload(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Resume", tint = CyberTeal, modifier = Modifier.size(16.dp))
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteDownload(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Library Archive Completed Tab ---
        item {
            Text(
                text = "DOWNLOADED LIBRARY",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (completedLibrary.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDownload,
                            contentDescription = "Empty Library",
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Library is empty.\nPaste direct URLs or search items above!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }

        items(completedLibrary) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = "Completed video",
                            tint = CyberTeal,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = item.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${viewModel.formatBytes(item.fileSize)} | ${item.durationSeconds}s",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Converter bridge shortcut!
                        Button(
                            onClick = {
                                viewModel.selectConversionSource(item)
                                onNavigateToConverter()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple.copy(alpha = 0.2f)),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Transform,
                                contentDescription = "Convert",
                                tint = ElectricPurple,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "CONVERT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ElectricPurple)
                        }

                        IconButton(onClick = { viewModel.deleteDownload(item.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete from Library", tint = TextMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

// Helpers
private fun parseDuration(duration: String): Int {
    return try {
        val parts = duration.split(":")
        if (parts.size == 2) {
            parts[0].toInt() * 60 + parts[1].toInt()
        } else if (parts.size == 3) {
            parts[0].toInt() * 3600 + parts[1].toInt() * 60 + parts[2].toInt()
        } else {
            30
        }
    } catch (e: Exception) {
        30
    }
}
