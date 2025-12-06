package com.example.splayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uk.co.electronstudio.splayer.desktop.DesktopVideoPlayerWithSubtitles

@Composable
actual fun PlatformVideoPlayer(
    modifier: Modifier,
    videoUrl: String,
    subtitleUrl: String?,
    onVideoReady: () -> Unit
) {
    DesktopVideoPlayerWithSubtitles(
        videoUrl = videoUrl,
        subtitleUrl = subtitleUrl,
        modifier = modifier,
        onReady = onVideoReady
    )
}