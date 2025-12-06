# SPlayer - Compose Multiplatform Video Player

A cross-platform video player built with Jetpack Compose Multiplatform that works on Android, iOS, desktop (Windows, macOS, Linux), and web.

## Features

- Cross-platform video playback
- Play/Pause controls
- Seek functionality
- Volume control
- Mute/Unmute toggle
- Responsive UI that adapts to different screen sizes
- File browser for video navigation
- Video thumbnail generation
- Subtitle support (SRT, VTT, ASS formats)
- Video metadata display (resolution, duration, file size)
- Search functionality for video files
- Cross-platform file access and scanning

## Supported Platforms

- Android
- iOS
- Desktop (Windows, macOS, Linux)
- Web

## Dependencies

- Jetpack Compose Multiplatform
- ExoPlayer (for Android)
- VlcJ (for Desktop)
- AVFoundation (for iOS)
- HTML5 Video (for Web)
- Coil3 (for image loading)
- media.kliutils:exoplayer-compose-multiplatform

## Building

### Android
```bash
./gradlew :app:assembleDebug
```

### Desktop
```bash
./gradlew :SPlayer:run
```

### Web
```bash
./gradlew :SPlayer:jsBrowserDevelopmentRun
```

### iOS
```bash
./gradlew :SPlayer:packForXcode
```

## Usage

The video player features a dual-view application with:

1. **File Browser View**:
   - Browse videos from default or custom directories
   - View thumbnails for each video
   - Search functionality to filter videos
   - Scan for new videos on device
   - See video details like file size, resolution, and duration

2. **Video Player View**:
   - Full-screen video playback
   - Comprehensive playback controls (play/pause, seek, volume)
   - Subtitle support with language selection
   - Video details panel showing metadata
   - Back navigation to file browser

## Architecture

- `commonMain`: Contains shared UI and business logic
- `androidMain`: Android-specific implementation using ExoPlayer
- `desktopMain`: Desktop-specific implementation using VlcJ
- `iosMain`: iOS-specific implementation using AVFoundation
- `jsMain`: Web-specific implementation using HTML5 video element
- `model/`: Data models like VideoFile
- `repository/`: Platform-specific file access and video scanning
- `thumbnails/`: Platform-specific thumbnail generation
- `components/`: Reusable UI components like FileBrowser and VideoDetailsPanel

## Video Player Implementation

The video player uses:
- ExoPlayer for Android (with subtitle support)
- VLCJ for Desktop (with subtitle support)
- AVPlayer for iOS (with subtitle support)
- HTML5 Video for Web (with track support)

## File System Integration

The application provides platform-appropriate file system access:
- Android: Uses MediaStore API and scoped storage (with proper permissions)
- iOS: Uses AVAssetImageGenerator for thumbnails
- Desktop: Direct file system access
- Web: Mock data for demonstration (due to browser security restrictions)

## Thumbnail Generation

Thumbnails are generated using platform-specific APIs:
- Android: MediaMetadataRetriever to extract frames
- iOS: AVAssetImageGenerator for video frame extraction
- Desktop: Placeholder implementation (can be enhanced with FFmpeg)
- Web: Uses pre-defined thumbnail URLs for demo videos

## Subtitle Support

The player supports multiple subtitle formats through platform-appropriate APIs:
- SubRip (.srt)
- WebVTT (.vtt)
- Advanced SubStation Alpha (.ass)

Subtitles are automatically detected and matched to videos based on filename conventions.

## Video Details

The application displays comprehensive video metadata:
- File name and extension
- File size with appropriate units
- Resolution when available
- Duration in HH:MM:SS format
- Last modification date
- Available subtitles count

## Permissions

For Android, ensure the following permissions are included in AndroidManifest.xml:
- `android.permission.READ_MEDIA_VIDEO` (Android 13+)
- `android.permission.READ_EXTERNAL_STORAGE` (older versions)

## Future Enhancements

- Playlist support
- Video streaming from network locations
- More subtitle formats
- Custom video playback speed
- Picture-in-picture mode
- Cloud integration (Dropbox, Google Drive, etc.)
- Video playback statistics
- Custom thumbnail generation settings

All platform-specific implementations are abstracted behind a common interface to provide a consistent API across platforms.