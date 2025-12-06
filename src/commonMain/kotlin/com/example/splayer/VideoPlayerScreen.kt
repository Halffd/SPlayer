package com.example.splayer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun VideoPlayerScreen(videoUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4") {
    var isVideoReady by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Show loading indicator while video is preparing
        if (!isVideoReady) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Video Player implementation will be platform-specific
        PlatformVideoPlayer(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            videoUrl = videoUrl,
            onVideoReady = { isVideoReady = true }
        )
    }
}

@Composable
expect fun PlatformVideoPlayer(
    modifier: Modifier = Modifier,
    videoUrl: String,
    subtitleUrl: String? = null,
    onVideoReady: () -> Unit = {}
)

@Preview
@Composable
fun VideoPlayerScreenPreview() {
    VideoPlayerScreen()
}