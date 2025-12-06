package com.example.splayer.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import com.example.splayer.model.VideoFile
import java.io.File

actual fun getPlatformVideoRepository(): PlatformVideoRepository = AndroidVideoRepository

class AndroidVideoRepository(private val context: Context) : PlatformVideoRepository {
    constructor() : this(getAppContext())

    override fun getVideosFromDirectory(directoryPath: String): List<VideoFile> {
        val directory = File(directoryPath)
        if (!directory.exists() || !directory.isDirectory) {
            return emptyList()
        }

        return directory.listFiles { file ->
            file.extension.lowercase() in VIDEO_EXTENSIONS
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
        }.orEmpty()
    }

    override fun getAllVideoFiles(): List<VideoFile> {
        val videos = mutableListOf<VideoFile>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For Android 13+, check for the specific permission
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_MEDIA_VIDEO)
                != PackageManager.PERMISSION_GRANTED) {
                return emptyList()
            }
        } else {
            // For older versions, check READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                return emptyList()
            }
        }

        // Query for video files using MediaStore
        val projection = arrayOf(
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_MODIFIED
        )

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            context.contentResolver.query(collection, projection, null, null, null)
        } else {
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                null
            )
        }

        cursor?.use { cur ->
            val nameIndex = cur.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
            val dataIndex = cur.getColumnIndex(MediaStore.Video.Media.DATA)
            val durationIndex = cur.getColumnIndex(MediaStore.Video.Media.DURATION)
            val sizeIndex = cur.getColumnIndex(MediaStore.Video.Media.SIZE)
            val dateModifiedIndex = cur.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED)

            while (cur.moveToNext()) {
                val name = if (nameIndex >= 0) cur.getString(nameIndex) else ""
                val path = if (dataIndex >= 0) cur.getString(dataIndex) else ""
                val duration = if (durationIndex >= 0) cur.getLong(durationIndex) else 0L
                val size = if (sizeIndex >= 0) cur.getLong(sizeIndex) else 0L
                val lastModified = if (dateModifiedIndex >= 0) cur.getLong(dateModifiedIndex) * 1000L else 0L // Convert to milliseconds

                if (path.isNotEmpty()) {
                    val subFiles = getSubtitleFilesForVideo(path)
                    videos.add(
                        VideoFile(
                            name = name,
                            path = path,
                            duration = duration,
                            size = size,
                            lastModified = lastModified,
                            subtitleFiles = subFiles
                        )
                    )
                }
            }
        }

        return videos
    }

    override fun getVideoSubtitles(videoPath: String): List<String> {
        return getSubtitleFilesForVideo(videoPath)
    }

    override fun getDefaultVideosDirectory(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ scoped storage
            "${context.getExternalFilesDir(null)?.absolutePath}/Videos"
        } else {
            // Legacy storage
            "${android.os.Environment.getExternalStorageDirectory()}/Movies"
        }
    }

    override fun scanForVideos(): List<VideoFile> {
        return getAllVideoFiles()
    }

    private fun getSubtitleFilesForVideo(videoPath: String): List<String> {
        val videoFile = File(videoPath)
        val directory = videoFile.parentFile ?: return emptyList()
        val baseName = videoFile.nameWithoutExtension

        return directory.listFiles { file ->
            file.name.startsWith(baseName) &&
            file.extension.lowercase() in SUBTITLE_EXTENSIONS
        }?.map { it.absolutePath }.orEmpty()
    }

    companion object {
        private val VIDEO_EXTENSIONS = listOf("mp4", "mov", "avi", "mkv", "wmv", "flv", "webm", "m4v")
        private val SUBTITLE_EXTENSIONS = listOf("srt", "vtt", "ass", "ssa", "txt")

        private fun getAppContext(): Context {
            // In a real app, we would have access to the application context
            // This is just a placeholder - in a real implementation you'd get context from the activity or application
            TODO("Application context should be provided in a real implementation")
        }
    }
}