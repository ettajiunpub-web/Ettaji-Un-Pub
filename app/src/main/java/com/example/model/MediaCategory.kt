package com.example.model

enum class MediaCategory(val titleAr: String, val titleEn: String, val iconName: String) {
    ALL("الكل", "All", "explore"),
    LANDSCAPES("مناظر طبيعية", "Landscapes", "landscape"),
    PORTRAITS("بورتريه", "Portraits", "face"),
    MUSIC_VIDEOS("فيديو موسيقي", "Music Videos", "music_note"),
    CINEMATIC("سينمائي وموشن", "Cinematic", "movie"),
    NIGHT_CITIES("مدن وعمارة", "Cities", "location_city"),
    MACRO_WILDLIFE("حياة برية وماكرو", "Wildlife", "pets"),
    CYBERPUNK("سايبربانك وفن", "Cyberpunk", "auto_awesome")
}

enum class MediaType(val titleAr: String, val titleEn: String) {
    PHOTO("صورة 4K", "4K Photo"),
    VIDEO("فيديو 4K", "4K Video")
}

enum class SortOption(val titleAr: String, val titleEn: String) {
    NEWEST_FIRST("الأحدث أولاً", "Newest First"),
    OLDEST_FIRST("الأقدم أولاً", "Oldest First"),
    MOST_LIKED("الأكثر إعجاباً", "Most Liked"),
    HIGHEST_RESOLUTION("الأعلى جودة (8K)", "Highest Resolution")
}

enum class ViewDisplayMode {
    TIKTOK_REELS,   // Fullscreen vertical swipe TikTok style
    GRID_GALLERY    // Pinterest / Explore high-res grid gallery
}
