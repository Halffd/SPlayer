package com.example.splayer.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.splayer.model.VideoFile
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import coil3.compose.AsyncImage
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.annotation.ExperimentalCoilApi

@Composable
fun FileBrowser(
    videos: List<VideoFile>,
    onVideoSelected: (VideoFile) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(videos) { video ->
            VideoItem(
                video = video,
                onClick = { onVideoSelected(video) }
            )
        }
    }
}

@Composable
fun VideoItem(
    video: VideoFile,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thumbnail
            if (!video.thumbnailUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = "Video thumbnail",
                    modifier = Modifier
                        .size(64.dp, 48.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Default.VideoFile,
                    contentDescription = "Video",
                    modifier = Modifier.size(48.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = video.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${formatFileSize(video.size)} • ${video.resolution}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun formatFileSize(sizeInBytes: Long): String {
    return when {
        sizeInBytes < 1024 -> "$sizeInBytes B"
        sizeInBytes < 1024 * 1024 -> "${(sizeInBytes / 1024).toInt()} KB"
        sizeInBytes < 1024 * 1024 * 1024 -> "${(sizeInBytes / (1024 * 1024)).toInt()} MB"
        else -> "${(sizeInBytes / (1024 * 1024 * 1024)).toInt()} GB"
    }
}

@Preview
@Composable
fun FileBrowserPreview() {
    val sampleVideos = listOf(
        VideoFile("Sample Video 1.mp4", "/videos/sample1.mp4", 3600000, 104857600, thumbnailUrl = "https://example.com/thumb1.jpg", resolution = "1920x1080"),
        VideoFile("Another Video.mp4", "/videos/another.mp4", 7200000, 209715200, thumbnailUrl = "https://example.com/thumb2.jpg", resolution = "1280x720"),
        VideoFile("Test Video.mkv", "/videos/test.mkv", 5400000, 157286400, thumbnailUrl = "https://example.com/thumb3.jpg", resolution = "1920x1080")
    )

    FileBrowser(
        videos = sampleVideos,
        onVideoSelected = { }
    )
}