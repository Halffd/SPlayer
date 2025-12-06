package com.example.splayer.thumbnails

import com.example.splayer.model.VideoFile
import platform.AVFoundation.AVAsset
import platform.AVFoundation.AVAssetImageGenerator
import platform.AVFoundation.AVLayerVideoGravityResizeAspect
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.AVVideoComposition
import platform.AVFoundation.CMTimeMake
import platform.AVFoundation.CMTimeMakeWithSeconds
import platform.CoreFoundation.CFURLRef
import platform.CoreGraphics.CGImageRef
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.path
import platform.QuartzCore.CIImage
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.darwin.NSObject
import kotlinx.cinterop.*
import platform.CoreGraphics.*
import platform.ImageIO.*
import platform.MobileCoreServices.*

actual fun getPlatformThumbnailRepository(): PlatformThumbnailRepository = IosThumbnailRepository()

class IosThumbnailRepository : PlatformThumbnailRepository {
    override fun generateThumbnailForVideo(videoFile: VideoFile): String? {
        val videoUrl = NSURL.fileURLWithPath(videoFile.path)
        val asset = AVAsset.assetWithURL(videoUrl)
        val imageGenerator = AVAssetImageGenerator(asset = asset)
        
        imageGenerator.appliesPreferredTrackTransform = true
        imageGenerator.maximumSize = CGSizeMake(320.0, 180.0)
        
        val time = CMTimeMakeWithSeconds(1.0, 600) // Get frame at 1 second
        val actualTime = memScoped {
            alloc<CMTimeVar>().also { it.value = CMTimeMake(0, 0) }
        }
        
        val imageRef: CGImageRef? = try {
            imageGenerator.copyCGImageAtTime(time, actualTime.ptr)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
        
        return imageRef?.let { imgRef ->
            val uiImage = UIImage.imageWithCGImage(imgRef)
            val thumbnailData = UIImageJPEGRepresentation(uiImage, 0.8)
            
            val thumbnailPath = "$NSTemporaryDirectory/${videoFile.name.substringBeforeLast('.')}_thumb.jpg"
            val success = thumbnailData?.writeToFile(thumbnailPath, atomically = true)
            
            if (success == true) thumbnailPath else null
        }
    }

    override fun cacheThumbnailForVideo(videoPath: String, thumbnailPath: String) {
        val thumbnailsDir = getThumbnailCacheDir()
        val videoFile = platform.Foundation.NSURL.fileURLWithPath(videoPath)
        val videoName = videoFile.lastPathComponent?.substringBeforeLast('.') ?: "unknown"
        val cachedThumbnailPath = "$thumbnailsDir/${videoName}_thumb.jpg"
        
        // Copy thumbnail to cache
        val fileManager = NSFileManager.defaultManager
        try {
            fileManager.copyItemAtPath(thumbnailPath, cachedThumbnailPath, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getCachedThumbnail(videoPath: String): String? {
        val thumbnailsDir = getThumbnailCacheDir()
        val videoFile = platform.Foundation.NSURL.fileURLWithPath(videoPath)
        val videoName = videoFile.lastPathComponent?.substringBeforeLast('.') ?: "unknown"
        val cachedThumbnailPath = "$thumbnailsDir/${videoName}_thumb.jpg"
        
        val fileManager = NSFileManager.defaultManager
        return if (fileManager.fileExistsAtPath(cachedThumbnailPath)) cachedThumbnailPath else null
    }

    private fun getThumbnailCacheDir(): String {
        val fileManager = NSFileManager.defaultManager
        val paths = fileManager.URLsForDirectory(platform.Foundation.NSCachesDirectory, platform.Foundation.NSUserDomainMask)
        val cacheDirUrl = paths[0] as? platform.Foundation.NSURL
        val cacheDirPath = cacheDirUrl?.path + "/thumbnails"
        
        // Create thumbnails directory if it doesn't exist
        if (!fileManager.fileExistsAtPath(cacheDirPath ?: "")) {
            try {
                fileManager.createDirectoryAtPath(cacheDirPath ?: "", withIntermediateDirectories = true, attributes = null, error = null)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        return cacheDirPath ?: NSTemporaryDirectory()
    }
}