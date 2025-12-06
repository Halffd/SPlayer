package com.example.splayer.repository

import com.example.splayer.model.VideoFile
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSVideoDirectory
import platform.Foundation.NSURL
import platform.Foundation.path
import platform.Foundation.URL
import platform.Foundation.lastPathComponent
import platform.Foundation.pathExtension
import platform.Foundation.fileSystemRepresentation
import platform.Foundation.NSURLFileSizeKey
import platform.Foundation.NSURLContentModificationDateKey
import kotlinx.cinterop.toKString
import platform.posix.stat
import platform.posix.size_t

actual fun getPlatformVideoRepository(): PlatformVideoRepository = IosVideoRepository()

class IosVideoRepository : PlatformVideoRepository {
    override fun getVideosFromDirectory(directoryPath: String): List<VideoFile> {
        val fileManager = NSFileManager.defaultManager
        val enumerator = fileManager.enumeratorAtPath(directoryPath)
        
        val videos = mutableListOf<VideoFile>()
        
        enumerator?.forEach { fileName ->
            val fileNameStr = fileName as? String ?: return@forEach
            if (fileNameStr.substringAfterLast('.', "").lowercase() in VIDEO_EXTENSIONS) {
                val fullPath = "$directoryPath/$fileNameStr"
                val fileAttributes = fileManager.attributesOfItemAtPath(fullPath, null)

                val size = (fileAttributes?.get(NSURLFileSizeKey) as? NSNumber)?.toLong() ?: 0L
                val modificationDate = fileAttributes?.get(NSURLContentModificationDateKey) as? NSDate
                val lastModified = modificationDate?.timeIntervalSince1970?.toLong()?.times(1000) ?: 0L

                val subFiles = getSubtitleFilesForVideo(fullPath)
                val thumbnailRepo = getPlatformThumbnailRepository()
                val thumbnailUrl = thumbnailRepo.getThumbnailForVideo(
                    VideoFile(fileNameStr, fullPath, size = size)
                )

                videos.add(
                    VideoFile(
                        name = fileNameStr,
                        path = fullPath,
                        size = size,
                        lastModified = lastModified,
                        thumbnailUrl = thumbnailUrl,
                        subtitleFiles = subFiles
                    )
                )
            }
        }
        
        return videos
    }

    override fun getAllVideoFiles(): List<VideoFile> {
        return getVideosFromDirectory(getDefaultVideosDirectory())
    }

    override fun getVideoSubtitles(videoPath: String): List<String> {
        return getSubtitleFilesForVideo(videoPath)
    }

    override fun getDefaultVideosDirectory(): String {
        val paths = NSSearchPathForDirectoriesInDomains(NSVideoDirectory, NSUserDomainMask, true)
        val documentsDirectory = paths.firstOrNull() as? String ?: 
            // Fallback to documents directory if video directory is not available
            NSSearchPathForDirectoriesInDomains(platform.Foundation.NSDocumentDirectory, NSUserDomainMask, true)
                .firstOrNull() as? String ?: ""
        return documentsDirectory
    }

    override fun scanForVideos(): List<VideoFile> {
        return getVideosFromDirectory(getDefaultVideosDirectory())
    }

    private fun getSubtitleFilesForVideo(videoPath: String): List<String> {
        val videoFile = NSURL.fileURLWithPath(videoPath)
        val directory = videoFile.URLByDeletingLastPathComponent ?: return emptyList()
        val baseName = videoFile.lastPathComponent?.substringBeforeLast('.') ?: return emptyList()
        
        val fileManager = NSFileManager.defaultManager
        val directoryContents = fileManager.contentsOfDirectoryAtPath(directory.path ?: "", null) as? List<*>
        
        return directoryContents?.mapNotNull { fileNameObj ->
            fileNameObj as? String
        }?.filter { fileName ->
            fileName.startsWith(baseName) && 
            fileName.substringAfterLast('.', "").lowercase() in SUBTITLE_EXTENSIONS
        }?.map { fileName ->
            "${directory.path}/$fileName"
        } ?: emptyList()
    }

    companion object {
        private val VIDEO_EXTENSIONS = listOf("mp4", "mov", "avi", "mkv", "wmv", "flv", "webm", "m4v")
        private val SUBTITLE_EXTENSIONS = listOf("srt", "vtt", "ass", "ssa", "txt")
    }
}