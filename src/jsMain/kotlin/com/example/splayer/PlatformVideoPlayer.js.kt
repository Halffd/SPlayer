package com.example.splayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import kotlinx.browser.document
import org.w3c.dom.HTMLVideoElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSourceElement
import org.w3c.dom.HTMLOptionElement
import kotlin.math.roundToInt
import kotlin.random.Random
import org.w3c.dom.events.Event

@Composable
actual fun PlatformVideoPlayer(
    modifier: Modifier,
    videoUrl: String,
    subtitleUrl: String?,
    onVideoReady: () -> Unit
) {
    val videoElementId = "video-player-${Random.nextInt()}"

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                // Create video element and add it to the DOM
                val videoElement = document.createElement("video") as HTMLVideoElement
                videoElement.id = videoElementId
                videoElement.src = videoUrl
                videoElement.controls = false  // We'll use our own controls
                videoElement.style.position = "absolute"
                videoElement.style.top = "${coordinates.positionInWindow.y.roundToInt()}px"
                videoElement.style.left = "${coordinates.positionInWindow.x.roundToInt()}px"
                videoElement.style.width = "${coordinates.size.width}px"
                videoElement.style.height = "${coordinates.size.height}px"
                videoElement.style.backgroundColor = "#000"

                // Add subtitle track if available
                if (!subtitleUrl.isNullOrEmpty()) {
                    val trackElement = document.createElement("track") as org.w3c.dom.HTMLTrackElement
                    trackElement.kind = "subtitles"
                    trackElement.src = subtitleUrl
                    trackElement.srclang = "en"
                    trackElement.label = "English"
                    trackElement.default = true
                    videoElement.appendChild(trackElement)
                }

                // Add to a wrapper div to better manage positioning
                val wrapper = document.createElement("div").apply {
                    style.position = "absolute"
                    style.top = "${coordinates.positionInWindow.y.roundToInt()}px"
                    style.left = "${coordinates.positionInWindow.x.roundToInt()}px"
                    style.width = "${coordinates.size.width}px"
                    style.height = "${coordinates.size.height}px"
                    style.overflow = "hidden"
                }
                wrapper.appendChild(videoElement)
                document.body?.appendChild(wrapper)

                // Set up event listener for when video is ready
                videoElement.addEventListener("loadeddata") {
                    onVideoReady()
                }

                // Play video when loaded
                videoElement.addEventListener("canplay") {
                    videoElement.play()
                }
            }
    ) {
        // Canvas just for positioning the video element
        drawRect(Color.Transparent)
    }

    // Clean up video element when composable is disposed
    DisposableEffect(videoElementId) {
        onDispose {
            val element = document.getElementById(videoElementId)
            element?.parentElement?.removeChild(element)
        }
    }
}