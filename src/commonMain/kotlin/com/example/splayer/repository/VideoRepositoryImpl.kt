package com.example.splayer.repository

import com.example.splayer.model.VideoFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class VideoRepositoryImpl : VideoRepository {
    override fun getVideosFromDirectory(directoryPath: String): Flow<List<VideoFile>> = flow {
        // Platform-specific implementation
        val videos = platformGetVideosFromDirectory(directoryPath)
        emit(videos)
    }

    override fun getAllVideoFiles(): Flow<List<VideoFile>> = flow {
        val videos = platformGetAllVideos()
        emit(videos)
    }

    override fun getVideoSubtitles(videoPath: String): List<String> {
        return platformGetVideoSubtitles(videoPath)
    }

    override fun getDefaultVideosDirectory(): String {
        return platformGetDefaultVideosDirectory()
    }

    override fun scanForVideos(): Flow<List<VideoFile>> = flow {
        val videos = platformScanForVideos()
        emit(videos)
    }

    // Platform-specific implementations
    private fun platformGetVideosFromDirectory(directoryPath: String): List<VideoFile> {
        return getPlatformVideoRepository().getVideosFromDirectory(directoryPath)
    }

    private fun platformGetAllVideos(): List<VideoFile> {
        return getPlatformVideoRepository().getAllVideoFiles()
    }

    private fun platformGetVideoSubtitles(videoPath: String): List<String> {
        return getPlatformVideoRepository().getVideoSubtitles(videoPath)
    }

    private fun platformGetDefaultVideosDirectory(): String {
        return getPlatformVideoRepository().getDefaultVideosDirectory()
    }

    private fun platformScanForVideos(): List<VideoFile> {
        return getPlatformVideoRepository().scanForVideos()
    }
}

expect fun getPlatformVideoRepository(): PlatformVideoRepository

interface PlatformVideoRepository {
    fun getVideosFromDirectory(directoryPath: String): List<VideoFile>
    fun getAllVideoFiles(): List<VideoFile>
    fun getVideoSubtitles(videoPath: String): List<String>
    fun getDefaultVideosDirectory(): String
    fun scanForVideos(): List<VideoFile>
}