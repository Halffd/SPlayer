package com.example.splayer.thumbnails

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.splayer.model.VideoFile
import java.io.File
import java.io.FileOutputStream

actual fun getPlatformThumbnailRepository(): PlatformThumbnailRepository = AndroidThumbnailRepository

class AndroidThumbnailRepository(private val context: Context) : PlatformThumbnailRepository {
    constructor() : this(getAppContext())
    
    override fun generateThumbnailForVideo(videoFile: VideoFile): String? {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFile.path)
            val bitmap = retriever.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC) // Get frame at 1 sec
            bitmap?.let {
                val thumbnailFile = saveBitmapToFile(it, videoFile)
                return thumbnailFile?.absolutePath
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            retriever.release()
        }
        return null
    }

    override fun cacheThumbnailForVideo(videoPath: String, thumbnailPath: String) {
        // In Android, we might save to internal storage for caching
        val videoFile = File(videoPath)
        val cacheDir = File(context.cacheDir, "thumbnails")
        cacheDir.mkdirs()
        
        val thumbnailFile = File(thumbnailPath)
        val cachedThumbnailFile = File(cacheDir, "${videoFile.nameWithoutExtension}.jpg")
        
        thumbnailFile.copyTo(cachedThumbnailFile, overwrite = true)
    }

    override fun getCachedThumbnail(videoPath: String): String? {
        val videoFile = File(videoPath)
        val cacheDir = File(context.cacheDir, "thumbnails")
        val cachedThumbnailFile = File(cacheDir, "${videoFile.nameWithoutExtension}.jpg")
        
        return if (cachedThumbnailFile.exists()) cachedThumbnailFile.absolutePath else null
    }

    private fun saveBitmapToFile(bitmap: Bitmap, videoFile: VideoFile): File? {
        val cacheDir = File(context.cacheDir, "temp_thumbnails")
        cacheDir.mkdirs()
        
        val outputFile = File(cacheDir, "${videoFile.nameWithoutExtension}_thumb.jpg")
        
        return try {
            FileOutputStream(outputFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            bitmap.recycle()
        }
    }

    companion object {
        private fun getAppContext(): Context {
            // In a real app, we would have access to the application context
            // This is just a placeholder - in a real implementation you'd get context from the activity or application
            TODO("Application context should be provided in a real implementation")
        }
    }
}