package com.example.splayer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.example.splayer.components.FileBrowser
import com.example.splayer.model.VideoFile
import com.example.splayer.repository.VideoRepository
import com.example.splayer.repository.VideoRepositoryImpl
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.FileBrowser) }
    var selectedVideo by remember { mutableStateOf<VideoFile?>(null) }
    
    val repository = remember { VideoRepositoryImpl() }
    var videos by remember { mutableStateOf<List<VideoFile>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        repository.scanForVideos().collect { videoList ->
            videos = videoList
        }
    }
    
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                is Screen.FileBrowser -> {
                    FileBrowserScreen(
                        videos = videos,
                        onVideoSelected = { video ->
                            selectedVideo = video
                            currentScreen = Screen.VideoPlayer(video)
                        },
                        onScanVideos = {
                            // Refresh the video list
                            scope.launch {
                                repository.scanForVideos().collect { videoList ->
                                    videos = videoList
                                }
                            }
                        }
                    )
                }
                is Screen.VideoPlayer -> {
                    val video = (currentScreen as Screen.VideoPlayer).video
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Top app bar for navigation
                        TopAppBar(
                            title = { Text(video.name) },
                            navigationIcon = {
                                IconButton(onClick = { currentScreen = Screen.FileBrowser }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                            }
                        )

                        // Video player
                        VideoPlayerWithControls(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            videoUrl = video.path,
                            subtitleUrls = video.subtitleFiles
                        )

                        // Video details panel
                        VideoDetailsPanel(
                            video = video,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileBrowserScreen(
    videos: List<VideoFile>,
    onVideoSelected: (VideoFile) -> Unit,
    onScanVideos: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    // Filter videos based on search query
    val filteredVideos = remember(videos, searchQuery) {
        if (searchQuery.isEmpty()) {
            videos
        } else {
            videos.filter { video ->
                video.name.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Search bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search videos...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true
        )

        // File browser with filtered results
        FileBrowser(
            videos = filteredVideos,
            onVideoSelected = onVideoSelected,
            modifier = Modifier.weight(1f)
        )

        // Scan button at the bottom
        Button(
            onClick = onScanVideos,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Scan for Videos")
        }
    }
}

sealed class Screen {
    object FileBrowser : Screen()
    data class VideoPlayer(val video: VideoFile) : Screen()
}