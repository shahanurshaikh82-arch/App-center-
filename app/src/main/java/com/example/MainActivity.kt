package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AiMakerScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.DownloaderScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.theme.CyberTeal
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.VideoSuiteViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: VideoSuiteViewModel = viewModel()
        var activeTab by remember { mutableStateOf("ai_maker") }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 20.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricPurple),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "V",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                  )
                }
                Column {
                  Text(
                    text = "V-Gen Studio",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    text = "Pro Tools • Always Free",
                    color = TextSecondary,
                    fontSize = 11.sp
                  )
                }
              }
              // Decorative avatar or ring indicator matching design HTML
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(DarkSurfaceElevated),
                contentAlignment = Alignment.Center
              ) {
                Box(
                  modifier = Modifier
                    .size(22.dp)
                    .border(2.dp, TextSecondary, CircleShape)
                )
              }
            }
          },
          bottomBar = {
            NavigationBar(
              containerColor = DarkSurfaceElevated,
              modifier = Modifier.testTag("bottom_nav")
            ) {
              // --- AI Maker Tab ---
              NavigationBarItem(
                selected = activeTab == "ai_maker",
                onClick = { activeTab = "ai_maker" },
                icon = {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI Maker"
                  )
                },
                label = {
                  Text(
                    text = "Home",
                    fontSize = 10.sp,
                    fontWeight = if (activeTab == "ai_maker") FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = ColorAccentSelect(),
                  selectedTextColor = ColorAccentSelect(),
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                  indicatorColor = Color(0xFFD7E2FF)
                ),
                modifier = Modifier.testTag("tab_ai_maker")
              )

              // --- Downloader Tab ---
              NavigationBarItem(
                selected = activeTab == "downloader",
                onClick = { activeTab = "downloader" },
                icon = {
                  Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = "Downloader"
                  )
                },
                label = {
                  Text(
                    text = "Downloads",
                    fontSize = 10.sp,
                    fontWeight = if (activeTab == "downloader") FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = ColorAccentSelect(),
                  selectedTextColor = ColorAccentSelect(),
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                  indicatorColor = Color(0xFFD7E2FF)
                ),
                modifier = Modifier.testTag("tab_downloader")
              )

              // --- Converter Tab ---
              NavigationBarItem(
                selected = activeTab == "converter",
                onClick = { activeTab = "converter" },
                icon = {
                  Icon(
                    imageVector = Icons.Default.Transform,
                    contentDescription = "Converter"
                  )
                },
                label = {
                  Text(
                    text = "Tools",
                    fontSize = 10.sp,
                    fontWeight = if (activeTab == "converter") FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = ColorAccentSelect(),
                  selectedTextColor = ColorAccentSelect(),
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                  indicatorColor = Color(0xFFD7E2FF)
                ),
                modifier = Modifier.testTag("tab_converter")
              )

              // --- Tips Tab ---
              NavigationBarItem(
                selected = activeTab == "tips",
                onClick = { activeTab = "tips" },
                icon = {
                  Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Tips"
                  )
                },
                label = {
                  Text(
                    text = "Settings",
                    fontSize = 10.sp,
                    fontWeight = if (activeTab == "tips") FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = ColorAccentSelect(),
                  selectedTextColor = ColorAccentSelect(),
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                  indicatorColor = Color(0xFFD7E2FF)
                ),
                modifier = Modifier.testTag("tab_tips")
              )
            }
          }
        ) { innerPadding ->
          Box(modifier = Modifier.padding(innerPadding)) {
            when (activeTab) {
              "ai_maker" -> AiMakerScreen(viewModel = viewModel)
              "downloader" -> DownloaderScreen(
                viewModel = viewModel,
                onNavigateToConverter = { activeTab = "converter" }
              )
              "converter" -> ConverterScreen(viewModel = viewModel)
              "tips" -> TipsScreen(viewModel = viewModel)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ColorAccentSelect() = CyberTeal
