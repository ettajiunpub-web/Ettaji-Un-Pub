package com.example.model

data class MediaItem(
    val id: String,
    val author: String,
    val authorName: String,
    val authorAvatar: String,
    val title: String,
    val titleAr: String,
    val description: String,
    val descriptionAr: String,
    val type: MediaType,
    val category: MediaCategory,
    val tags: List<String>,
    val soundTrack: String,
    val resolution: String, // "8K HDR", "4K 60FPS", "4K UHD"
    val dimensions: String, // "7680 × 4320", "3840 × 2160"
    val timestamp: Long,
    val dateFormatted: String,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val downloadsCount: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowing: Boolean = false,
    val localDrawableId: Int? = null,
    val mediaUrl: String,
    val videoDuration: String? = null,
    val fileSize: String = "45 MB",
    val bitrate: String = "80 Mbps ProRes",
    val fps: Int = 60,
    val cameraSpecs: String = "Sony α7R V · FE 24-70mm GM II",
    val iso: String = "ISO 200",
    val aperture: String = "f/1.8",
    val shutterSpeed: String = "1/1000s"
)

data class Comment(
    val id: String,
    val userName: String,
    val userHandle: String,
    val userAvatar: String,
    val text: String,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean = false
)
