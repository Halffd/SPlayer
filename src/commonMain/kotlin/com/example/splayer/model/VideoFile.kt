package com.example.splayer.model

data class VideoFile(
    val name: String,
    val path: String,
    val duration: Long = 0, // in milliseconds
    val size: Long = 0, // in bytes
    val thumbnailUrl: String? = null,
    val subtitleFiles: List<String> = emptyList(),
    val lastModified: Long = 0, // timestamp
    val resolution: String = "" // e.g., "1920x1080"
)