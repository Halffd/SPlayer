package com.example.splayer.thumbnails

import com.example.splayer.model.VideoFile

class ThumbnailRepositoryImpl : ThumbnailRepository {
    override fun getThumbnailForVideo(videoFile: VideoFile): String? {
        // First check if we have a cached thumbnail
        val cached = getCachedThumbnail(videoFile.path)
        if (cached != null) return cached

        // If not, try to generate a thumbnail
        return generateThumbnailForVideo(videoFile)
    }

    override fun generateThumbnailForVideo(videoFile: VideoFile): String? {
        return platformGenerateThumbnail(videoFile)
    }

    override fun cacheThumbnailForVideo(videoFile: VideoFile, thumbnailPath: String) {
        platformCacheThumbnail(videoFile.path, thumbnailPath)
    }

    override fun getCachedThumbnail(videoPath: String): String? {
        return platformGetCachedThumbnail(videoPath)
    }

    private fun platformGenerateThumbnail(videoFile: VideoFile): String? {
        return getPlatformThumbnailRepository().generateThumbnailForVideo(videoFile)
    }

    private fun platformCacheThumbnail(videoPath: String, thumbnailPath: String) {
        getPlatformThumbnailRepository().cacheThumbnailForVideo(videoPath, thumbnailPath)
    }

    private fun platformGetCachedThumbnail(videoPath: String): String? {
        return getPlatformThumbnailRepository().getCachedThumbnail(videoPath)
    }
}

expect fun getPlatformThumbnailRepository(): PlatformThumbnailRepository

interface PlatformThumbnailRepository {
    fun generateThumbnailForVideo(videoFile: VideoFile): String?
    fun cacheThumbnailForVideo(videoPath: String, thumbnailPath: String)
    fun getCachedThumbnail(videoPath: String): String?
}