package com.example.splayer.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splayer.model.VideoFile
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VideoDetailsPanel(
    video: VideoFile,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Video Details",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // File name
            DetailRow(label = "Name", value = video.name)
            
            // File size
            DetailRow(label = "Size", value = formatFileSize(video.size))
            
            // Resolution
            if (video.resolution.isNotEmpty()) {
                DetailRow(label = "Resolution", value = video.resolution)
            }
            
            // Duration
            if (video.duration > 0) {
                DetailRow(label = "Duration", value = formatDuration(video.duration))
            }
            
            // Last modified
            if (video.lastModified > 0) {
                val formattedDate = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    .format(Date(video.lastModified))
                DetailRow(label = "Last Modified", value = formattedDate)
            }
            
            // Subtitles
            if (video.subtitleFiles.isNotEmpty()) {
                DetailRow(label = "Subtitles", value = "${video.subtitleFiles.size} available")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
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

private fun formatDuration(durationInMillis: Long): String {
    val seconds = durationInMillis / 1000
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60
    
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds)
    } else {
        String.format("%02d:%02d", minutes, remainingSeconds)
    }
}