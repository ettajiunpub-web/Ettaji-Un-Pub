package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiMediaService
import com.example.model.MediaItem
import com.example.model.ViewDisplayMode
import com.example.ui.components.AddMediaDialog
import com.example.ui.components.AiAssistantDialog
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.DownloadDialog
import com.example.ui.components.GridGalleryView
import com.example.ui.components.MediaDetailModal
import com.example.ui.components.TikTokItemView
import com.example.ui.components.TopHeaderBar
import com.example.ui.components.WallpaperPreviewDialog
import com.example.ui.editor.MediaEditorDialog
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.LuminaCyan
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaPrimary
import com.example.viewmodel.GalleryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryMainScreen(
    viewModel: GalleryViewModel,
    aiService: AiMediaService,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val filteredItems by viewModel.filteredItems.collectAsState()

    var showAiAssistantDialog by remember { mutableStateOf(false) }
    var currentAiTargetItem by remember { mutableStateOf<MediaItem?>(null) }

    val commentsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Vertical Pager for TikTok Reels Mode
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { filteredItems.size }
    )

    // Sync active pager item
    LaunchedEffect(pagerState.currentPage) {
        if (filteredItems.isNotEmpty() && pagerState.currentPage < filteredItems.size) {
            viewModel.setActivePagerIndex(pagerState.currentPage)
        }
    }

    // HTML6 Cyber Glow Pulse Animation for AI Button
    val infiniteTransition = rememberInfiniteTransition(label = "cyber_glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    Scaffold(
        containerColor = DarkBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Content Area (TikTok Vertical Pager OR Responsive Grid Gallery)
            if (uiState.displayMode == ViewDisplayMode.TIKTOK_REELS) {
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isArabic) "لا يوجد محتوى يطابق هذا التصنيف" else "No matching 4K reels",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tiktok_vertical_pager")
                    ) { page ->
                        val item = filteredItems[page]
                        TikTokItemView(
                            item = item,
                            isSoundMuted = uiState.isSoundMuted,
                            isPaused = uiState.isPaused,
                            isArabic = uiState.isArabic,
                            onToggleLike = { viewModel.toggleLike(item.id) },
                            onToggleFollow = { viewModel.toggleFollow(item.id) },
                            onOpenComments = { viewModel.openComments(item) },
                            onOpenDownload = { viewModel.openDownloadDialog(item) },
                            onOpenWallpaper = { viewModel.openWallpaperPreview(item) },
                            onOpenEditor = { viewModel.openEditor(item) },
                            onShare = { viewModel.shareItem(context, item) },
                            onToggleSound = { viewModel.toggleSound() },
                            onTogglePlayPause = { viewModel.togglePlayPause() }
                        )
                    }
                }

                // Transparent Glassmorphic Header overlaid on fullscreen Reels
                TopHeaderBar(
                    displayMode = uiState.displayMode,
                    selectedCategory = uiState.selectedCategory,
                    selectedSort = uiState.selectedSort,
                    selectedType = uiState.selectedType,
                    searchQuery = uiState.searchQuery,
                    isArabic = uiState.isArabic,
                    onDisplayModeChange = { mode -> viewModel.setDisplayMode(mode) },
                    onCategoryChange = { cat ->
                        viewModel.setCategory(cat)
                        coroutineScope.launch { pagerState.scrollToPage(0) }
                    },
                    onSortChange = { sort -> viewModel.setSortOption(sort) },
                    onTypeChange = { type -> viewModel.setMediaType(type) },
                    onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                    onOpenAddMedia = { viewModel.setShowAddMediaDialog(true) },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            } else {
                // Responsive Grid Gallery Mode: Header flows naturally above scrollable content
                Column(modifier = Modifier.fillMaxSize()) {
                    TopHeaderBar(
                        displayMode = uiState.displayMode,
                        selectedCategory = uiState.selectedCategory,
                        selectedSort = uiState.selectedSort,
                        selectedType = uiState.selectedType,
                        searchQuery = uiState.searchQuery,
                        isArabic = uiState.isArabic,
                        onDisplayModeChange = { mode -> viewModel.setDisplayMode(mode) },
                        onCategoryChange = { cat -> viewModel.setCategory(cat) },
                        onSortChange = { sort -> viewModel.setSortOption(sort) },
                        onTypeChange = { type -> viewModel.setMediaType(type) },
                        onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                        onOpenAddMedia = { viewModel.setShowAddMediaDialog(true) },
                        onToggleLanguage = { viewModel.toggleLanguage() }
                    )

                    GridGalleryView(
                        items = filteredItems,
                        allItems = uiState.allItems,
                        selectedCategory = uiState.selectedCategory,
                        selectedType = uiState.selectedType,
                        searchQuery = uiState.searchQuery,
                        isArabic = uiState.isArabic,
                        onCategoryChange = { cat -> viewModel.setCategory(cat) },
                        onItemClick = { item -> viewModel.openDetail(item) },
                        onOpenInReels = { item ->
                            val index = filteredItems.indexOfFirst { it.id == item.id }
                            viewModel.setDisplayMode(ViewDisplayMode.TIKTOK_REELS)
                            if (index >= 0) {
                                coroutineScope.launch { pagerState.scrollToPage(index) }
                            }
                        },
                        onToggleLike = { id -> viewModel.toggleLike(id) },
                        onClearFilters = { viewModel.clearFilters() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Cyber Neon Floating AI Assistant Button (Bottom-End in Gallery mode so it never blocks headers/cards)
            val isGridMode = uiState.displayMode == ViewDisplayMode.GRID_GALLERY
            Box(
                modifier = Modifier
                    .align(if (isGridMode) Alignment.BottomEnd else Alignment.TopEnd)
                    .padding(
                        top = if (isGridMode) 0.dp else 138.dp,
                        end = 16.dp,
                        bottom = if (isGridMode) 20.dp else 0.dp
                    )
                    .scale(glowScale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuminaPrimary, LuminaCyan)
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                    .clickable {
                        val activeItem = if (filteredItems.isNotEmpty() && pagerState.currentPage < filteredItems.size) {
                            filteredItems[pagerState.currentPage]
                        } else filteredItems.firstOrNull()
                        currentAiTargetItem = activeItem
                        showAiAssistantDialog = true
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("floating_ai_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = if (uiState.isArabic) "مساعد الذكاء الاصطناعي" else "AI Assistant",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "AI 4K",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // TikTok Comments Bottom Sheet
            val activeCommentsItem = uiState.commentsSheetItem
            if (activeCommentsItem != null) {
                val commentsList = uiState.comments[activeCommentsItem.id] ?: emptyList()
                CommentsBottomSheet(
                    item = activeCommentsItem,
                    comments = commentsList,
                    isArabic = uiState.isArabic,
                    sheetState = commentsSheetState,
                    onDismiss = { viewModel.closeComments() },
                    onAddComment = { text -> viewModel.addComment(activeCommentsItem.id, text) },
                    onToggleCommentLike = { cId -> viewModel.toggleCommentLike(activeCommentsItem.id, cId) }
                )
            }

            // Wallpaper Lock Screen Simulation Dialog
            val wallpaperItem = uiState.wallpaperPreviewItem
            if (wallpaperItem != null) {
                WallpaperPreviewDialog(
                    item = wallpaperItem,
                    isArabic = uiState.isArabic,
                    onApply = { target -> viewModel.applyWallpaper(context, wallpaperItem, target) },
                    onDismiss = { viewModel.closeWallpaperPreview() }
                )
            }

            // 4K Ultra HD Download Dialog
            val downloadItem = uiState.downloadItem
            if (downloadItem != null) {
                DownloadDialog(
                    item = downloadItem,
                    isDownloading = uiState.isDownloading,
                    downloadProgress = uiState.downloadProgress,
                    isArabic = uiState.isArabic,
                    onStartDownload = { quality -> viewModel.startDownload(quality) },
                    onDismiss = { viewModel.closeDownloadDialog() }
                )
            }

            // Add Custom 4K Media Modal
            if (uiState.showAddMediaDialog) {
                AddMediaDialog(
                    isArabic = uiState.isArabic,
                    onAddMedia = { title, author, category, type, resolution, url ->
                        viewModel.addNewMedia(title, author, category, type, resolution, url)
                    },
                    onDismiss = { viewModel.setShowAddMediaDialog(false) }
                )
            }

            // Fullscreen Swipeable & Zoomable Gallery Lightbox (when tapped in Grid)
            val detailItem = uiState.selectedDetailItem
            if (detailItem != null) {
                MediaDetailModal(
                    items = filteredItems.ifEmpty { listOf(detailItem) },
                    initialItemId = detailItem.id,
                    isArabic = uiState.isArabic,
                    onDismiss = { viewModel.closeDetail() },
                    onToggleLike = { itemId -> viewModel.toggleLike(itemId) },
                    onOpenDownload = { active -> viewModel.openDownloadDialog(active) },
                    onOpenWallpaper = { active -> viewModel.openWallpaperPreview(active) },
                    onOpenAi = { active ->
                        currentAiTargetItem = active
                        showAiAssistantDialog = true
                    },
                    onOpenEditor = { active ->
                        viewModel.openEditor(active)
                    },
                    onOpenInReels = { active ->
                        val index = filteredItems.indexOfFirst { it.id == active.id }
                        viewModel.closeDetail()
                        viewModel.setDisplayMode(ViewDisplayMode.TIKTOK_REELS)
                        if (index >= 0) {
                            coroutineScope.launch { pagerState.scrollToPage(index) }
                        }
                    },
                    onShare = { active -> viewModel.shareItem(context, active) }
                )
            }

            // Interactive 4K Photo & Video Editor Studio Dialog
            val activeEditorItem = uiState.editorItem
            if (activeEditorItem != null) {
                MediaEditorDialog(
                    item = activeEditorItem,
                    isArabic = uiState.isArabic,
                    onSave = { editorState -> viewModel.saveEditedMedia(activeEditorItem, editorState) },
                    onDismiss = { viewModel.closeEditor() }
                )
            }

            // AI Director / Gemini Assistant Modal
            if (showAiAssistantDialog) {
                AiAssistantDialog(
                    item = currentAiTargetItem,
                    isArabic = uiState.isArabic,
                    aiService = aiService,
                    onDismiss = { showAiAssistantDialog = false }
                )
            }
        }
    }
}
