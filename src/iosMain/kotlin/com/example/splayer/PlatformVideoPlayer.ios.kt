package com.example.splayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitViewController
import kotlinx.cinterop.CValue
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemStatusReadyToPlay
import platform.AVFoundation.AVPlayerStatusReadyToPlay
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.CMTime
import platform.AVFoundation.CMTimeMakeWithSeconds
import platform.AVKit.AVPlayerViewController
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSURL
import platform.darwin.NSObject
import kotlin.native.ObjCName

@Composable
actual fun PlatformVideoPlayer(
    modifier: Modifier,
    videoUrl: String,
    subtitleUrl: String?,
    onVideoReady: () -> Unit
) {
    UIKitViewController(
        factory = {
            val nsUrl = NSURL.URLWithString(videoUrl)!!
            val playerItem = AVPlayerItem(nsUrl)

            // Add subtitle if available
            if (!subtitleUrl.isNullOrEmpty()) {
                val subtitleNsUrl = NSURL.URLWithString(subtitleUrl)!!
                val subtitleAsset = AVURLAsset.init(url = subtitleNsUrl)
                val subtitleTracks = subtitleAsset.tracksWithMediaType(platform.AVFoundation.AVMediaTypeSubtitle)

                if (subtitleTracks.count() > 0) {
                    val subtitleTrack = subtitleTracks.objectAtIndex(0) as AVAssetTrack
                    val subtitleGroup = playerItem.asset.mediaSelectionGroupForMediaCharacteristic(platform.AVFoundation.AVMediaCharacteristicLegible)
                    if (subtitleGroup != null) {
                        playerItem.selectMediaOption(subtitleGroup.options[0], mediaType = platform.AVFoundation.AVMediaTypeSubtitle)
                    }
                }
            }

            val player = AVPlayer(playerItem)
            val playerViewController = AVPlayerViewController()
            playerViewController.player = player

            // Create an observer object to track player status
            val observer = object : NSObject() {
                @ObjCName("timeObserver")
                fun timeObserver() {
                    if (player.status == AVPlayerStatusReadyToPlay &&
                        playerItem.status == AVPlayerItemStatusReadyToPlay) {
                        onVideoReady()
                    }
                }
            }

            // Add periodic time observer to check when player is ready
            val time = CMTimeMake(1, 1) // Every second
            player.addPeriodicTimeObserverForInterval(
                interval = time,
                queue = null
            ) {
                if (player.status == AVPlayerStatusReadyToPlay &&
                    playerItem.status == AVPlayerItemStatusReadyToPlay) {
                    onVideoReady()
                }
            }

            player.play()
            playerViewController
        },
        update = { controller ->
            // Update if needed
        },
        modifier = modifier
    )
}