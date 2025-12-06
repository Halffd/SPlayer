package com.example.splayer.repository

import com.example.splayer.model.VideoFile

actual fun getPlatformVideoRepository(): PlatformVideoRepository = WebVideoRepository()

class WebVideoRepository : PlatformVideoRepository {
    override fun getVideosFromDirectory(directoryPath: String): List<VideoFile> {
        // In web environment, we can't access the file system directly
        // So we'll return an empty list or use a mock implementation
        return getMockVideosFromDirectory(directoryPath)
    }

    override fun getAllVideoFiles(): List<VideoFile> {
        // Return some default videos for web demo
        return getMockDefaultVideos()
    }

    override fun getVideoSubtitles(videoPath: String): List<String> {
        // In a real web implementation, this would fetch subtitles from the server
        return getMockSubtitlesForVideo(videoPath)
    }

    override fun getDefaultVideosDirectory(): String {
        // In web environment, there's no file system, so return a virtual path
        return "/videos"
    }

    override fun scanForVideos(): List<VideoFile> {
        // Return mock videos for web demo
        return getMockDefaultVideos()
    }

    private fun getMockVideosFromDirectory(directoryPath: String): List<VideoFile> {
        return when (directoryPath) {
            "/videos", "/default" -> getMockDefaultVideos()
            else -> emptyList()
        }
    }

    private fun getMockDefaultVideos(): List<VideoFile> {
        return listOf(
            VideoFile(
                name = "Big Buck Bunny.mp4",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                duration = 596_000, // ~9.9 minutes in milliseconds
                size = 26_843_545, // ~25.6 MB
                thumbnailUrl = "https://peach.blender.org/wp-content/uploads/bbb-splash.png?x81217",
                subtitleFiles = listOf("https://example.com/subtitles/bbb-en.srt")
            ),
            VideoFile(
                name = "Elephants Dream.mp4",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                duration = 652_000, // ~10.9 minutes in milliseconds
                size = 107_374_182, // ~102.4 MB
                thumbnailUrl = "https://durian.blender.org/wp-content/uploads/2006/03/ed_home06.jpg",
                subtitleFiles = emptyList()
            ),
            VideoFile(
                name = "Sintel.mp4",
                path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                duration = 888_000, // ~14.8 minutes in milliseconds
                size = 134_217_728, // ~128 MB
                thumbnailUrl = "https://download.blender.org/ED/website_sintel_1920x1080.68.jpg",
                subtitleFiles = listOf("https://example.com/subtitles/sintel-en.srt", "https://example.com/subtitles/sintel-es.srt")
            )
        )
    }

    private fun getMockSubtitlesForVideo(videoPath: String): List<String> {
        return when {
            videoPath.contains("BigBuckBunny") -> listOf("https://example.com/subtitles/bbb-en.srt")
            videoPath.contains("Sintel") -> listOf("https://example.com/subtitles/sintel-en.srt", "https://example.com/subtitles/sintel-es.srt")
            else -> emptyList()
        }
    }

    companion object {
        // For web, we use mock data since direct file system access is not available
    }
}