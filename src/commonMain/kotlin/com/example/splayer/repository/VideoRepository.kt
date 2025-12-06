package com.example.splayer.repository

import com.example.splayer.model.VideoFile
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    fun getVideosFromDirectory(directoryPath: String): Flow<List<VideoFile>>
    fun getAllVideoFiles(): Flow<List<VideoFile>>
    fun getVideoSubtitles(videoPath: String): List<String>
    fun getDefaultVideosDirectory(): String
    fun scanForVideos(): Flow<List<VideoFile>>
}