package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.data.ConvertedVideo
import com.example.data.DownloadedVideo
import com.example.ui.theme.*
import com.example.viewmodel.VideoSuiteViewModel
import kotlinx.coroutines.launch

@Composable
fun ConverterScreen(viewModel: VideoSuiteViewModel) {
    val isConverting by viewModel.isConverting.collectAsState()
    val conversionProgress by viewModel.conversionProgress.collectAsState()
    val conversionLogs by viewModel.conversionLogs.collectAsState()
    val conversionSource by viewModel.conversionSource.collectAsState()
    val conversionsHistory by viewModel.conversionsHistory.collectAsState()
    val downloads by viewModel.downloads.collectAsState()

    var selectedFormat by remember { mutableStateOf("MP4") }
    var selectedResolution by remember { mutableStateOf("1080p") }

    val formats = listOf("MP4", "GIF", "AVI", "MKV", "MP3", "WAV")
    val resolutions = listOf("1080p", "720p", "480p")

    val completedDownloads = remember(downloads) {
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
        // --- Header Title ---
        item {
            Text(
                text = "VIDEO CONVERTER",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ElectricPurple,
                    letterSpacing = 1.5.sp
                )
            )
        }

        // --- Active Conversion Progress Panel ---
        if (isConverting) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberTeal.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TRANSCODING PROCESS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberTeal,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${(conversionProgress * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberTeal,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { conversionProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberTeal,
                            trackColor = Color(0xFF1A1A1A)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Retro Terminal Output
                        Text(
                            text = "Terminal Output Logs:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(Color(0xFF070707), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            val listState = rememberLazyListState()
                            val coroutineScope = rememberCoroutineScope()

                            LaunchedEffect(conversionLogs.size) {
                                if (conversionLogs.isNotEmpty()) {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(conversionLogs.size - 1)
                                    }
                                }
                            }

                            LazyColumn(state = listState) {
                                items(conversionLogs) { log ->
                                    Text(
                                        text = log,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF00FF66),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Step 1: Select Source File ---
        if (!isConverting) {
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
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Source Selector",
                                tint = ElectricPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Select Source Video",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Current Source state
                        if (conversionSource != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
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
                                        contentDescription = "Video",
                                        tint = CyberTeal,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = conversionSource!!.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${viewModel.formatBytes(conversionSource!!.fileSize)} | ${conversionSource!!.durationSeconds}s",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                TextButton(onClick = { viewModel.selectConversionSource(conversionSource!!) }) {
                                    Text("Change", color = NeonMagenta, fontSize = 12.sp)
                                }
                            }
                        } else {
                            // Picker layout - listing completed downloads or sandboxed mock samples
                            Text(
                                text = "Choose a video from your downloaded Library, or pick a standard sandboxed sample video below:",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            if (completedDownloads.isEmpty()) {
                                // Fallback mock sample buttons to ensure out-of-the-box utility
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
                                        .clickable {
                                            viewModel.selectConversionSource(
                                                DownloadedVideo(
                                                    title = "Cinematic_City_Lights_Overlay.mp4",
                                                    url = "Sandbox Storage",
                                                    fileSize = 48500000L,
                                                    progress = 1.0f,
                                                    downloadSpeed = "N/A",
                                                    status = "Completed",
                                                    localPath = "/downloads/city_lights.mp4",
                                                    durationSeconds = 24
                                                )
                                            )
                                        }
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Movie,
                                            contentDescription = "Mock sample",
                                            tint = ElectricPurple,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Load Standard Mock Video Sample",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Cinematic_City_Lights_Overlay.mp4 (46.2 MB)",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            } else {
                                // Vertical list of completed downloaded files
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    completedDownloads.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
                                                .clickable { viewModel.selectConversionSource(item) }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Movie,
                                                contentDescription = "Downloaded Library item",
                                                tint = CyberTeal,
                                                modifier = Modifier.size(20.dp)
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
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Step 2: Converter Options Layout ---
        if (!isConverting && conversionSource != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE0D4)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonMagenta.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Transform,
                                contentDescription = "Converter options",
                                tint = NeonMagenta,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Conversion Parameters",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Target Container format
                        Text(
                            text = "Target Format / Container",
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
                            items(formats) { format ->
                                val isSelected = selectedFormat == format
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) NeonMagenta.copy(alpha = 0.2f) else DarkBg)
                                        .border(
                                            1.dp,
                                            if (isSelected) NeonMagenta else DarkSurfaceElevated,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedFormat = format }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = format,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Target Resolution layout
                        Text(
                            text = "Output Resolution Resolution",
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
                            resolutions.forEach { res ->
                                val isSelected = selectedResolution == res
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
                                        .clickable { selectedResolution = res }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when(res) {
                                            "1080p" -> "1080p Full HD"
                                            "720p" -> "720p HD"
                                            else -> "480p SD"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) TextPrimary else TextSecondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))

                        // Action Run conversion button
                        Button(
                            onClick = { viewModel.startConversion(selectedFormat, selectedResolution) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("convert_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run transcode")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Execute Free Conversion", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Step 3: History List ---
        item {
            Text(
                text = "CONVERSION ARCHIVES",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (conversionsHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.HistoryToggleOff,
                            contentDescription = "No conversion archive",
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No previous conversions.\nConvert a video to see logs here!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }

        items(conversionsHistory) { item ->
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.sourceTitle,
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
                            Badge(containerColor = ElectricPurple.copy(alpha = 0.2f), contentColor = ElectricPurple) {
                                Text(text = item.targetFormat, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                            Badge(containerColor = CyberTeal.copy(alpha = 0.15f), contentColor = CyberTeal) {
                                Text(text = item.resolution, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                            Text(
                                text = viewModel.formatBytes(item.sizeBytes),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Export/share notification
                        IconButton(onClick = { /* Simulated sharing/saving */ }) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = CyberTeal)
                        }
                        IconButton(onClick = { viewModel.deleteConversion(item.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted)
                        }
                    }
                }
            }
        }
    }
}
