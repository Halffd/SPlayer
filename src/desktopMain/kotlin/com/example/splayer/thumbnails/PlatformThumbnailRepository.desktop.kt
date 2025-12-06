package com.example.splayer.thumbnails

import com.example.splayer.model.VideoFile
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import java.awt.Graphics2D
import java.awt.RenderingHints

actual fun getPlatformThumbnailRepository(): PlatformThumbnailRepository = DesktopThumbnailRepository()

class DesktopThumbnailRepository : PlatformThumbnailRepository {
    override fun generateThumbnailForVideo(videoFile: VideoFile): String? {
        // For desktop, we'll create a simple placeholder thumbnail
        // In a real implementation, we might use FFmpeg or other tools
        val videoPath = videoFile.path
        val thumbnailFile = File(getThumbnailCacheDir(), "${File(videoPath).nameWithoutExtension}_thumb.jpg")
        
        // For now, create a simple placeholder image
        createPlaceholderThumbnail(thumbnailFile)
        
        return thumbnailFile.absolutePath
    }

    override fun cacheThumbnailForVideo(videoPath: String, thumbnailPath: String) {
        val videoFile = File(videoPath)
        val cacheDir = getThumbnailCacheDir()
        val targetFile = File(cacheDir, "${videoFile.nameWithoutExtension}_thumb.jpg")
        
        File(thumbnailPath).copyTo(targetFile, overwrite = true)
    }

    override fun getCachedThumbnail(videoPath: String): String? {
        val videoFile = File(videoPath)
        val cacheDir = getThumbnailCacheDir()
        val thumbnailFile = File(cacheDir, "${videoFile.nameWithoutExtension}_thumb.jpg")
        
        return if (thumbnailFile.exists()) thumbnailFile.absolutePath else null
    }

    private fun getThumbnailCacheDir(): File {
        val cacheDir = File(System.getProperty("user.home"), ".compose-video-player/thumbnails")
        cacheDir.mkdirs()
        return cacheDir
    }

    private fun createPlaceholderThumbnail(file: File) {
        try {
            // Create a simple placeholder image
            val bufferedImage = BufferedImage(320, 180, BufferedImage.TYPE_INT_RGB)
            val g2d = bufferedImage.createGraphics()
            
            // Set background color (dark gray)
            g2d.color = java.awt.Color(50, 50, 50)
            g2d.fillRect(0, 0, bufferedImage.width, bufferedImage.height)
            
            // Draw a play icon
            g2d.color = java.awt.Color(255, 255, 255)
            g2d.fillRect(bufferedImage.width/2 - 20, bufferedImage.height/2 - 25, 40, 50)
            
            g2d.dispose()
            
            ImageIO.write(bufferedImage, "jpg", file)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}