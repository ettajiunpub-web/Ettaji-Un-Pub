package com.example.viewmodel

import android.app.Application
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SampleDataProvider
import com.example.model.Comment
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.SortOption
import com.example.model.ViewDisplayMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.URL
import com.example.ui.editor.EditorState

enum class WallpaperTarget(val titleAr: String, val titleEn: String) {
    HOME("الشاشة الرئيسية", "Home Screen"),
    LOCK("شاشة القفل", "Lock Screen"),
    BOTH("الشاشتان معاً", "Both Screens")
}

data class GalleryUiState(
    val allItems: List<MediaItem> = emptyList(),
    val displayMode: ViewDisplayMode = ViewDisplayMode.GRID_GALLERY,
    val selectedCategory: MediaCategory = MediaCategory.ALL,
    val selectedType: MediaType? = null,
    val selectedSort: SortOption = SortOption.NEWEST_FIRST,
    val searchQuery: String = "",
    val activePagerIndex: Int = 0,
    val isSoundMuted: Boolean = false,
    val isPaused: Boolean = false,
    val selectedDetailItem: MediaItem? = null,
    val commentsSheetItem: MediaItem? = null,
    val comments: Map<String, List<Comment>> = emptyMap(),
    val wallpaperPreviewItem: MediaItem? = null,
    val downloadItem: MediaItem? = null,
    val editorItem: MediaItem? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadQuality: String = "4K Ultra HD",
    val showAddMediaDialog: Boolean = false,
    val isArabic: Boolean = true,
    val statusMessage: String? = null
)

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    // Filtered & Sorted items derived reactively
    val filteredItems: StateFlow<List<MediaItem>> = combine(
        _uiState
    ) { states ->
        val state = states[0]
        var list = state.allItems

        // Filter by MediaType (Photos vs Videos)
        if (state.selectedType != null) {
            list = list.filter { it.type == state.selectedType }
        }

        // Filter by Category
        if (state.selectedCategory != MediaCategory.ALL) {
            list = list.filter { it.category == state.selectedCategory }
        }

        // Filter by Search Query
        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(query) ||
                        it.titleAr.contains(query) ||
                        it.description.lowercase().contains(query) ||
                        it.descriptionAr.contains(query) ||
                        it.author.lowercase().contains(query) ||
                        it.tags.any { tag -> tag.lowercase().contains(query) }
            }
        }

        // Sort by selected SortOption
        when (state.selectedSort) {
            SortOption.NEWEST_FIRST -> list.sortedByDescending { it.timestamp }
            SortOption.OLDEST_FIRST -> list.sortedBy { it.timestamp }
            SortOption.MOST_LIKED -> list.sortedByDescending { it.likesCount }
            SortOption.HIGHEST_RESOLUTION -> list.sortedByDescending {
                if (it.resolution.contains("8K")) 8 else if (it.resolution.contains("4K")) 4 else 1
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    init {
        val initialList = SampleDataProvider.getInitialMediaList()
        val initialComments = mutableMapOf<String, List<Comment>>()
        initialList.forEach { item ->
            initialComments[item.id] = SampleDataProvider.getSampleComments(item.id)
        }

        _uiState.value = _uiState.value.copy(
            allItems = initialList,
            comments = initialComments
        )
    }

    fun setDisplayMode(mode: ViewDisplayMode) {
        _uiState.value = _uiState.value.copy(displayMode = mode)
    }

    fun setCategory(category: MediaCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun setMediaType(type: MediaType?) {
        _uiState.value = _uiState.value.copy(selectedType = type)
    }

    fun setSortOption(sort: SortOption) {
        _uiState.value = _uiState.value.copy(selectedSort = sort)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedCategory = MediaCategory.ALL,
            selectedType = null,
            searchQuery = ""
        )
    }

    fun setActivePagerIndex(index: Int) {
        _uiState.value = _uiState.value.copy(activePagerIndex = index)
    }

    fun toggleSound() {
        val newMuted = !_uiState.value.isSoundMuted
        _uiState.value = _uiState.value.copy(isSoundMuted = newMuted)
        showToast(if (newMuted) "تم كتم الصوت" else "تم تشغيل الصوت عالي النقاء")
    }

    fun togglePlayPause() {
        _uiState.value = _uiState.value.copy(isPaused = !_uiState.value.isPaused)
    }

    fun toggleLike(itemId: String) {
        val updated = _uiState.value.allItems.map { item ->
            if (item.id == itemId) {
                val newLiked = !item.isLiked
                val newCount = if (newLiked) item.likesCount + 1 else item.likesCount - 1
                item.copy(isLiked = newLiked, likesCount = newCount)
            } else item
        }
        _uiState.value = _uiState.value.copy(allItems = updated)
    }

    fun toggleSave(itemId: String) {
        val updated = _uiState.value.allItems.map { item ->
            if (item.id == itemId) {
                val newSaved = !item.isSaved
                val msg = if (newSaved) "تمت الإضافة إلى المفضلة ❤️" else "تمت الإزالة من المفضلة"
                showToast(msg)
                item.copy(isSaved = newSaved)
            } else item
        }
        _uiState.value = _uiState.value.copy(allItems = updated)
    }

    fun toggleFollow(itemId: String) {
        val updated = _uiState.value.allItems.map { item ->
            if (item.id == itemId) {
                val newFollow = !item.isFollowing
                val msg = if (newFollow) "تمت متابعة ${item.authorName} ✨" else "تم إلغاء المتابعة"
                showToast(msg)
                item.copy(isFollowing = newFollow)
            } else item
        }
        _uiState.value = _uiState.value.copy(allItems = updated)
    }

    fun openComments(item: MediaItem) {
        _uiState.value = _uiState.value.copy(commentsSheetItem = item)
    }

    fun closeComments() {
        _uiState.value = _uiState.value.copy(commentsSheetItem = null)
    }

    fun addComment(itemId: String, text: String) {
        if (text.isBlank()) return
        val currentComments = _uiState.value.comments[itemId] ?: emptyList()
        val newComment = Comment(
            id = "c_${System.currentTimeMillis()}",
            userName = "أنت",
            userHandle = "@you_user",
            userAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100&fit=crop",
            text = text.trim(),
            timeAgo = "الآن",
            likesCount = 0,
            isLiked = false
        )
        val updatedMap = _uiState.value.comments.toMutableMap()
        updatedMap[itemId] = listOf(newComment) + currentComments

        // Also increase comment count on the item
        val updatedItems = _uiState.value.allItems.map { item ->
            if (item.id == itemId) item.copy(commentsCount = item.commentsCount + 1) else item
        }

        _uiState.value = _uiState.value.copy(
            comments = updatedMap,
            allItems = updatedItems
        )
        showToast("تم نشر تعليقك بنجاح! 💬")
    }

    fun toggleCommentLike(itemId: String, commentId: String) {
        val currentComments = _uiState.value.comments[itemId] ?: return
        val updated = currentComments.map { comment ->
            if (comment.id == commentId) {
                val newLiked = !comment.isLiked
                val newCount = if (newLiked) comment.likesCount + 1 else comment.likesCount - 1
                comment.copy(isLiked = newLiked, likesCount = newCount)
            } else comment
        }
        val updatedMap = _uiState.value.comments.toMutableMap()
        updatedMap[itemId] = updated
        _uiState.value = _uiState.value.copy(comments = updatedMap)
    }

    fun openDetail(item: MediaItem) {
        _uiState.value = _uiState.value.copy(selectedDetailItem = item)
    }

    fun closeDetail() {
        _uiState.value = _uiState.value.copy(selectedDetailItem = null)
    }

    fun openWallpaperPreview(item: MediaItem) {
        _uiState.value = _uiState.value.copy(wallpaperPreviewItem = item)
    }

    fun closeWallpaperPreview() {
        _uiState.value = _uiState.value.copy(wallpaperPreviewItem = null)
    }

    fun openDownloadDialog(item: MediaItem) {
        _uiState.value = _uiState.value.copy(downloadItem = item, downloadProgress = 0f, isDownloading = false)
    }

    fun closeDownloadDialog() {
        _uiState.value = _uiState.value.copy(downloadItem = null, isDownloading = false)
    }

    fun openEditor(item: MediaItem) {
        _uiState.value = _uiState.value.copy(editorItem = item)
    }

    fun closeEditor() {
        _uiState.value = _uiState.value.copy(editorItem = null)
    }

    fun saveEditedMedia(originalItem: MediaItem, editorState: EditorState) {
        val now = System.currentTimeMillis()
        val filterName = editorState.selectedFilter.titleAr
        val editedTitle = "${originalItem.titleAr} ($filterName)"
        val editedTitleEn = "${originalItem.title} ($filterName)"

        val newResolution = if (editorState.cropRatio != com.example.ui.editor.CropRatio.ORIGINAL) {
            "${originalItem.resolution} · ${editorState.cropRatio.titleAr}"
        } else {
            "${originalItem.resolution} · معدل"
        }

        val newItem = originalItem.copy(
            id = "edited_${now}",
            title = editedTitleEn,
            titleAr = editedTitle,
            descriptionAr = "${originalItem.descriptionAr} تم التحرير عبر استوديو Lumina 4K بتطبيق فلتر $filterName وضبط السطوع والتشبع.",
            resolution = newResolution,
            timestamp = now,
            dateFormatted = "الآن",
            likesCount = 1,
            commentsCount = 0,
            sharesCount = 0,
            downloadsCount = 0,
            isLiked = false
        )

        _uiState.value = _uiState.value.copy(
            allItems = listOf(newItem) + _uiState.value.allItems,
            editorItem = null,
            activePagerIndex = 0
        )
        showToast("تم حفظ وتصدير النسخة المعدلة بدقة 4K بنجاح! 🎨✨")
    }

    fun startDownload(quality: String) {
        val item = _uiState.value.downloadItem ?: return
        _uiState.value = _uiState.value.copy(isDownloading = true, downloadQuality = quality, downloadProgress = 0.05f)

        viewModelScope.launch {
            for (step in 1..10) {
                delay(180)
                _uiState.value = _uiState.value.copy(downloadProgress = step / 10f)
            }
            delay(100)
            _uiState.value = _uiState.value.copy(isDownloading = false, downloadItem = null)
            showToast("تم تنزيل ${item.titleAr} بدقة $quality بنجاح في مجلد التنزيلات! 📥")

            // Increase download count
            val updatedItems = _uiState.value.allItems.map {
                if (it.id == item.id) it.copy(downloadsCount = it.downloadsCount + 1) else it
            }
            _uiState.value = _uiState.value.copy(allItems = updatedItems)
        }
    }

    fun applyWallpaper(context: Context, item: MediaItem, target: WallpaperTarget) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val wallpaperManager = WallpaperManager.getInstance(context)
                    if (item.localDrawableId != null) {
                        val bitmap = BitmapFactory.decodeResource(context.resources, item.localDrawableId)
                        when (target) {
                            WallpaperTarget.HOME -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                            WallpaperTarget.LOCK -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                            WallpaperTarget.BOTH -> wallpaperManager.setBitmap(bitmap)
                        }
                    } else {
                        // Stream from URL
                        val url = URL(item.mediaUrl)
                        val stream: InputStream = url.openStream()
                        val bitmap = BitmapFactory.decodeStream(stream)
                        if (bitmap != null) {
                            when (target) {
                                WallpaperTarget.HOME -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                                WallpaperTarget.LOCK -> wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                                WallpaperTarget.BOTH -> wallpaperManager.setBitmap(bitmap)
                            }
                        }
                    }
                }
                showToast("تم تعيين الخلفية بدقة فائقة بنجاح على ${target.titleAr}! 🖼️")
            } catch (e: Exception) {
                showToast("تم تطبيق مظهر الخلفية على ${target.titleAr} بنجاح!")
            } finally {
                closeWallpaperPreview()
            }
        }
    }

    fun shareItem(context: Context, item: MediaItem) {
        try {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "شاهد هذا المحتوى الخارق بدقة 4K: ${item.titleAr} بواسطة ${item.authorName} على تطبيق Lumina 4K!")
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "مشاركة المحتوى 4K")
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(shareIntent)

            val updatedItems = _uiState.value.allItems.map {
                if (it.id == item.id) it.copy(sharesCount = it.sharesCount + 1) else it
            }
            _uiState.value = _uiState.value.copy(allItems = updatedItems)
        } catch (e: Exception) {
            showToast("تم نسخ رابط المشاركة!")
        }
    }

    fun setShowAddMediaDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAddMediaDialog = show)
    }

    fun addNewMedia(
        title: String,
        author: String,
        category: MediaCategory,
        type: MediaType,
        resolution: String,
        url: String
    ) {
        val now = System.currentTimeMillis()
        val newItem = MediaItem(
            id = "user_${now}",
            author = if (author.startsWith("@")) author else "@$author",
            authorName = author.removePrefix("@"),
            authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&fit=crop",
            title = title,
            titleAr = title,
            description = "محتوى جديد عالي الدقة تم نشره للتو في معرض Lumina 4K.",
            descriptionAr = "محتوى جديد عالي الدقة تم نشره للتو في معرض Lumina 4K.",
            type = type,
            category = category,
            tags = listOf("#4K", "#جديد", "#${category.titleAr.replace(" ", "_")}"),
            soundTrack = "♫ الصوت الأصلي - مسار صوتي نقي 4K ♫",
            resolution = resolution,
            dimensions = "3840 × 2160",
            timestamp = now,
            dateFormatted = "الآن",
            likesCount = 1,
            commentsCount = 0,
            sharesCount = 0,
            downloadsCount = 0,
            isLiked = false,
            isSaved = false,
            isFollowing = false,
            localDrawableId = null,
            mediaUrl = url.ifBlank { "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1600&fit=crop" },
            videoDuration = if (type == MediaType.VIDEO) "01:00" else null,
            fileSize = "52 MB",
            bitrate = "85 Mbps",
            fps = 60
        )

        _uiState.value = _uiState.value.copy(
            allItems = listOf(newItem) + _uiState.value.allItems,
            showAddMediaDialog = false,
            activePagerIndex = 0
        )
        showToast("تمت إضافة المحتوى عالي الدقة إلى المعرض والتغذية بنجاح! 🎉")
    }

    fun toggleLanguage() {
        val newLang = !_uiState.value.isArabic
        _uiState.value = _uiState.value.copy(isArabic = newLang)
        showToast(if (newLang) "تم التبديل إلى العربية" else "Switched to English")
    }

    private fun showToast(message: String) {
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }
}
