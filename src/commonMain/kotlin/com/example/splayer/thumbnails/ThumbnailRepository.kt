package com.example.splayer.thumbnails

import com.example.splayer.model.VideoFile

interface ThumbnailRepository {
    fun getThumbnailForVideo(videoFile: VideoFile): String? // Returns URL or path to thumbnail
    fun generateThumbnailForVideo(videoFile: VideoFile): String?
    fun cacheThumbnailForVideo(videoFile: VideoFile, thumbnailPath: String)
    fun getCachedThumbnail(videoPath: String): String?
}