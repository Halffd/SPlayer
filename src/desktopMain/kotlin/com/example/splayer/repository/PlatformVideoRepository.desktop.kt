package com.example.splayer.repository

import com.example.splayer.model.VideoFile
import java.io.File

actual fun getPlatformVideoRepository(): PlatformVideoRepository = DesktopVideoRepository()

class DesktopVideoRepository : PlatformVideoRepository {
    override fun getVideosFromDirectory(directoryPath: String): List<VideoFile> {
        val directory = File(directoryPath)
        if (!directory.exists() || !directory.isDirectory) {
            return emptyList()
        }

        return directory.listFiles { file ->
            file.isFile && file.extension.lowercase() in VIDEO_EXTENSIONS
        }?.map { file ->
            val subFiles = getSubtitleFilesForVideo(file.path)
            val thumbnailRepo = getPlatformThumbnailRepository()
            val thumbnailUrl = thumbnailRepo.getThumbnailForVideo(
                VideoFile(file.name, file.absolutePath, size = file.length())
            )
            VideoFile(
                name = file.name,
                path = file.absolutePath,
                size = file.length(),
                lastModified = file.lastModified(),
                thumbnailUrl = thumbnailUrl,
                subtitleFiles = subFiles
            )
        }?.sortedBy { it.name } ?: emptyList()
    }

    override fun getAllVideoFiles(): List<VideoFile> {
        // Get all videos from default videos directory
        return getVideosFromDirectory(getDefaultVideosDirectory())
    }

    override fun getVideoSubtitles(videoPath: String): List<String> {
        return getSubtitleFilesForVideo(videoPath)
    }

    override fun getDefaultVideosDirectory(): String {
        return System.getProperty("user.home") + File.separator + "Videos"
    }

    override fun scanForVideos(): List<VideoFile> {
        val videos = mutableListOf<VideoFile>()
        val defaultDir = File(getDefaultVideosDirectory())
        
        if (defaultDir.exists() && defaultDir.isDirectory) {
            scanDirectoryRecursively(defaultDir, videos)
        }
        
        return videos
    }
    
    private fun scanDirectoryRecursively(dir: File, videos: MutableList<VideoFile>) {
        dir.listFiles()?.forEach { file ->
            when {
                file.isDirectory -> scanDirectoryRecursively(file, videos)
                file.extension.lowercase() in VIDEO_EXTENSIONS -> {
                    val subFiles = getSubtitleFilesForVideo(file.path)
                    videos.add(
                        VideoFile(
                            name = file.name,
                            path = file.absolutePath,
                            size = file.length(),
                            lastModified = file.lastModified(),
                            subtitleFiles = subFiles
                        )
                    )
                }
            }
        }
    }

    private fun getSubtitleFilesForVideo(videoPath: String): List<String> {
        val videoFile = File(videoPath)
        val directory = videoFile.parentFile ?: return emptyList()
        val baseName = videoFile.nameWithoutExtension

        return directory.listFiles { file ->
            file.name.startsWith(baseName) && 
            file.extension.lowercase() in SUBTITLE_EXTENSIONS
        }?.map { it.absolutePath }?.sortedBy { it } ?: emptyList()
    }

    companion object {
        private val VIDEO_EXTENSIONS = listOf("mp4", "mov", "avi", "mkv", "wmv", "flv", "webm", "m4v", "mpg", "mpeg", "3gp", "3g2", "m2ts", "ts", "m4v", "divx", "xvid")
        private val SUBTITLE_EXTENSIONS = listOf("srt", "vtt", "ass", "ssa", "txt")
    }
}