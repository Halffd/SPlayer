package com.example.splayer

import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MergingMediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.source.SingleSampleMediaSource
import com.google.android.exoplayer2.util.Util
import android.content.Context
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector

@Composable
actual fun PlatformVideoPlayer(
    modifier: Modifier,
    videoUrl: String,
    subtitleUrl: String?,
    onVideoReady: () -> Unit
) {
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }

    AndroidView(
        factory = { context ->
            val trackSelector = DefaultTrackSelector(context)
            val player = ExoPlayer.Builder(context)
                .setTrackSelector(trackSelector)
                .build()

            // Build media item with subtitles if available
            val mediaItemBuilder = MediaItem.Builder()
                .setUri(videoUrl)

            if (!subtitleUrl.isNullOrEmpty()) {
                mediaItemBuilder.setSubtitleConfigurations(
                    listOf(
                        MediaItem.SubtitleConfiguration.Builder(subtitleUrl)
                            .setMimeType(com.google.android.exoplayer2.util.MimeTypes.TEXT_VTT) // Can be adjusted based on subtitle type
                            .setLanguage("en") // Can be determined from the file
                            .build()
                    )
                )
            }

            val mediaItem = mediaItemBuilder.build()

            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true

            exoPlayer = player

            PlayerView(context).apply {
                this.player = player
                useController = false  // We'll handle controls separately
                resizeMode = PlayerView.RESIZE_MODE_FIT
                layoutParams = android.view.ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            }
        },
        modifier = modifier,
        update = { playerView ->
            exoPlayer?.let { player ->
                // Update video source if URL changes
                if (player.mediaItemCount == 0 || player.getMediaItemAt(0).localConfiguration?.uri.toString() != videoUrl) {
                    val mediaItemBuilder = MediaItem.Builder()
                        .setUri(videoUrl)

                    if (!subtitleUrl.isNullOrEmpty()) {
                        mediaItemBuilder.setSubtitleConfigurations(
                            listOf(
                                MediaItem.SubtitleConfiguration.Builder(subtitleUrl)
                                    .setMimeType(com.google.android.exoplayer2.util.MimeTypes.TEXT_VTT)
                                    .setLanguage("en")
                                    .build()
                            )
                        )
                    }

                    val mediaItem = mediaItemBuilder.build()
                    player.setMediaItem(mediaItem)
                    player.prepare()
                }
            }
        }
    )

    // Report when video is ready
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == ExoPlayer.STATE_READY) {
                    onVideoReady()
                }
            }
        }

        exoPlayer?.addListener(listener)

        onDispose {
            exoPlayer?.removeListener(listener)
            exoPlayer?.release()
            exoPlayer = null
        }
    }
}