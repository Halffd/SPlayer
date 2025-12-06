package com.example.splayer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun VideoPlayerWithControls(
    modifier: Modifier = Modifier,
    videoUrl: String,
    subtitleUrls: List<String> = emptyList()
) {
    var isPlaying by remember { mutableStateOf(true) }
    var currentPosition by remember { mutableStateOf(0L) }
    var totalDuration by remember { mutableStateOf(0L) }
    var volume by remember { mutableStateOf(0.8f) }
    var isMuted by remember { mutableStateOf(false) }
    var selectedSubtitle by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        // Video Player
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            PlatformVideoPlayer(
                modifier = Modifier.fillMaxSize(),
                videoUrl = videoUrl,
                subtitleUrl = selectedSubtitle,
                onVideoReady = { /* Handle video ready */ }
            )

            // Play/Pause Overlay Button
            if (!isPlaying) {
                IconButton(
                    onClick = { isPlaying = true },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        // Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play/Pause Button
                IconButton(onClick = { isPlaying = !isPlaying }) {
                    Icon(
                        imageVector = if (isPlaying) {
                            androidx.compose.material.icons.Icons.Default.Pause
                        } else {
                            androidx.compose.material.icons.Icons.Default.PlayArrow
                        },
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }

                // Mute/Unmute Button
                IconButton(onClick = { isMuted = !isMuted }) {
                    Icon(
                        imageVector = if (isMuted) {
                            androidx.compose.material.icons.Icons.Default.VolumeMute
                        } else {
                            androidx.compose.material.icons.Icons.Default.VolumeUp
                        },
                        contentDescription = if (isMuted) "Unmute" else "Mute"
                    )
                }

                // Volume Slider
                Slider(
                    value = volume,
                    onValueChange = { volume = it },
                    valueRange = 0f..1f,
                    modifier = Modifier.width(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Seek Bar
            Slider(
                value = if (totalDuration > 0) currentPosition.toFloat() / totalDuration else 0f,
                onValueChange = { /* Update seek position */ },
                modifier = Modifier.fillMaxWidth()
            )

            // Subtitle selector if available
            if (subtitleUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        label = { Text("Subtitles") },
                        value = selectedSubtitle?.substringAfterLast('/') ?: "None",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                selectedSubtitle = null
                                expanded = false
                            }
                        )

                        subtitleUrls.forEach { subtitleUrl ->
                            DropdownMenuItem(
                                text = { Text(subtitleUrl.substringAfterLast('/')) },
                                onClick = {
                                    selectedSubtitle = subtitleUrl
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun VideoPlayerWithControlsPreview() {
    VideoPlayerWithControls(
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        subtitleUrls = listOf("https://example.com/sample.srt")
    )
}