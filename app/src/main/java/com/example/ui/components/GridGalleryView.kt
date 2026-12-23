package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.ui.theme.Badge4K
import com.example.ui.theme.Badge8K
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.LuminaCyan
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GridGalleryView(
    items: List<MediaItem>,
    allItems: List<MediaItem>,
    selectedCategory: MediaCategory,
    selectedType: MediaType?,
    searchQuery: String,
    isArabic: Boolean,
    onCategoryChange: (MediaCategory) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onOpenInReels: (MediaItem) -> Unit,
    onToggleLike: (String) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Allow user to toggle column density on compact phones (2 = default grid, 1 = editorial wide)
    var compactSingleColumn by remember { mutableStateOf(false) }

    // Precompute category counts from all items (respecting media type filter for accuracy)
    val categoryCounts = remember(allItems, selectedType) {
        val scoped = if (selectedType != null) allItems.filter { it.type == selectedType } else allItems
        MediaCategory.entries.associateWith { cat ->
            if (cat == MediaCategory.ALL) scoped.size else scoped.count { it.category == cat }
        }
    }

    val showFeaturedHero = selectedCategory == MediaCategory.ALL && searchQuery.isBlank() && items.isNotEmpty()
    val featuredItem = if (showFeaturedHero) items.first() else null
    val gridItems = if (featuredItem != null && items.size > 1) items.drop(1) else items

    val photoCount = remember(items) { items.count { it.type == MediaType.PHOTO } }
    val videoCount = remember(items) { items.count { it.type == MediaType.VIDEO } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val isCompact = screenWidth < 600.dp
        val columns = when {
            screenWidth >= 900.dp -> 4
            screenWidth >= 600.dp -> 3
            compactSingleColumn -> 1
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("grid_gallery_list")
        ) {
            // 1. Clear Visual Categories Strip
            item(span = { GridItemSpan(maxLineSpan) }, key = "category_strip") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "التصنيفات" else "Categories",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) "${categoryCounts[MediaCategory.ALL] ?: 0} عنصر" else "${categoryCounts[MediaCategory.ALL] ?: 0} items",
                            color = LuminaCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 4.dp),
                        modifier = Modifier.testTag("gallery_category_row")
                    ) {
                        items(MediaCategory.entries, key = { it.name }) { category ->
                            CategorySpotlightChip(
                                category = category,
                                count = categoryCounts[category] ?: 0,
                                isSelected = selectedCategory == category,
                                isArabic = isArabic,
                                onClick = { onCategoryChange(category) }
                            )
                        }
                    }
                }
            }

            // 2. Featured Hero Spotlight Banner (only when browsing ALL without active search)
            if (featuredItem != null) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "featured_hero") {
                    FeaturedMediaHero(
                        item = featuredItem,
                        isArabic = isArabic,
                        isExpanded = !isCompact,
                        onPreviewZoom = { onItemClick(featuredItem) },
                        onOpenInReels = { onOpenInReels(featuredItem) },
                        onToggleLike = { onToggleLike(featuredItem.id) }
                    )
                }
            }

            // 3. Section Header with Item Counts & Responsive Density Toggle
            item(span = { GridItemSpan(maxLineSpan) }, key = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) {
                                if (selectedCategory == MediaCategory.ALL) "أحدث المحتويات عالية الجودة"
                                else selectedCategory.titleAr
                            } else {
                                if (selectedCategory == MediaCategory.ALL) "Explore Ultra HD Gallery"
                                else selectedCategory.titleEn
                            },
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "$photoCount صور" else "$photoCount photos",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Text(text = "•", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = if (isArabic) "$videoCount فيديو" else "$videoCount videos",
                                color = LuminaCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (isCompact) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DarkSurfaceVariant,
                            border = BorderStroke(1.dp, DarkBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { compactSingleColumn = false },
                                    modifier = Modifier.testTag("layout_toggle_grid")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (!compactSingleColumn) LuminaPrimary else Color.Transparent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.GridView,
                                            contentDescription = if (isArabic) "عرض شبكي" else "Grid layout",
                                            tint = if (!compactSingleColumn) Color.White else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { compactSingleColumn = true },
                                    modifier = Modifier.testTag("layout_toggle_list")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (compactSingleColumn) LuminaPrimary else Color.Transparent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ViewAgenda,
                                            contentDescription = if (isArabic) "عرض واسع" else "Wide layout",
                                            tint = if (compactSingleColumn) Color.White else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Empty State OR Responsive Media Cards
            if (items.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty_state") {
                    GalleryEmptyState(
                        isArabic = isArabic,
                        onClearFilters = onClearFilters
                    )
                }
            } else {
                items(gridItems, key = { it.id }) { item ->
                    GridMediaCard(
                        item = item,
                        isArabic = isArabic,
                        isWideCard = columns == 1,
                        onClick = { onItemClick(item) },
                        onToggleLike = { onToggleLike(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySpotlightChip(
    category: MediaCategory,
    count: Int,
    isSelected: Boolean,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) LuminaPrimary else DarkSurfaceCard,
        animationSpec = spring(),
        label = "cat_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) LuminaCyan else DarkBorder,
        animationSpec = spring(),
        label = "cat_border"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_category_chip_${category.name}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.2f) else DarkSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.toIcon(),
                    contentDescription = null,
                    tint = if (isSelected) Color.White else LuminaCyan,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = if (isArabic) category.titleAr else category.titleEn,
                    color = if (isSelected) Color.White else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = if (isArabic) "$count عنصر" else "$count items",
                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun FeaturedMediaHero(
    item: MediaItem,
    isArabic: Boolean,
    isExpanded: Boolean,
    onPreviewZoom: () -> Unit,
    onOpenInReels: () -> Unit,
    onToggleLike: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, LuminaCyan.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreviewZoom)
            .testTag("featured_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (isExpanded) 2.2f else 1.45f)
                .background(Color.Black)
        ) {
            if (item.localDrawableId != null) {
                Image(
                    painter = painterResource(id = item.localDrawableId),
                    contentDescription = if (isArabic) item.titleAr else item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(item.mediaUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = if (isArabic) item.titleAr else item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Atmospheric Dark Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Top Badges Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = LuminaGold,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isArabic) "★ مميز" else "★ FEATURED",
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = if (item.resolution.contains("8K")) Badge8K else Badge4K,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = item.resolution,
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("hero_like_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isArabic) "إعجاب" else "Like",
                            tint = if (item.isLiked) Color(0xFFFF2D55) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom Details & CTA Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${if (isArabic) item.category.titleAr else item.category.titleEn} · ${item.dimensions}",
                    color = LuminaCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) item.titleAr else item.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPreviewZoom,
                        colors = ButtonDefaults.buttonColors(containerColor = LuminaCyan),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hero_zoom_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArabic) "تكبير ومعاينة" else "Zoom & Inspect",
                            color = Color.Black,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenInReels)
                            .testTag("hero_reels_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewDay,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "تيك توك" else "Reels",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridMediaCard(
    item: MediaItem,
    isArabic: Boolean,
    isWideCard: Boolean = false,
    onClick: () -> Unit,
    onToggleLike: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        border = BorderStroke(1.dp, DarkBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("grid_card_${item.id}")
    ) {
        Column {
            // Media Image Thumbnail with Crisp Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (isWideCard) 1.55f else 0.85f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .background(Color.Black)
            ) {
                if (item.localDrawableId != null) {
                    Image(
                        painter = painterResource(id = item.localDrawableId),
                        contentDescription = if (isArabic) item.titleAr else item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(item.mediaUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = if (isArabic) item.titleAr else item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Top Gradient for badges
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                            )
                        )
                )

                // Bottom Gradient for media type & zoom hint
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                            )
                        )
                )

                // Top Resolution Badge
                Surface(
                    color = if (item.resolution.contains("8K")) Badge8K else Badge4K,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = item.resolution,
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Bottom-Start: Video Duration OR Photo Badge
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (item.type == MediaType.VIDEO) Icons.Default.PlayArrow else Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = if (item.type == MediaType.VIDEO) LuminaCyan else Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (item.type == MediaType.VIDEO) (item.videoDuration ?: "4K") else "HDR",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom-End: Subtle Zoom Affordance Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(0.5.dp, LuminaCyan.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = if (isArabic) "تكبير" else "Zoom",
                        tint = LuminaCyan,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Like Button floating top-end (48dp touch target wrapper, 32dp visual circle)
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("card_like_${item.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isArabic) "إعجاب" else "Like",
                            tint = if (item.isLiked) Color(0xFFFF2D55) else Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // Card Body Info
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // Category Label with icon dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = item.category.toIcon(),
                        contentDescription = null,
                        tint = LuminaCyan,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isArabic) item.category.titleAr else item.category.titleEn,
                        color = LuminaCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Title
                Text(
                    text = if (isArabic) item.titleAr else item.title,
                    color = TextPrimary,
                    fontSize = if (isWideCard) 15.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Author & Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.author,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.dateFormatted,
                        color = LuminaGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryEmptyState(
    isArabic: Boolean,
    onClearFilters: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(LuminaPrimary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    tint = LuminaCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = if (isArabic) "لا توجد نتائج مطابقة للتصفية" else "No matching 4K media found",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = if (isArabic) "جرب تغيير الفئة أو مسح كلمة البحث لعرض جميع الصور والفيديوهات"
                else "Try switching categories or clearing your search to browse everything",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onClearFilters,
                colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_reset_filters_button")
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "عرض كل المحتوى" else "Show All Media",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun MediaCategory.toIcon(): ImageVector = when (this) {
    MediaCategory.ALL -> Icons.Default.Explore
    MediaCategory.LANDSCAPES -> Icons.Default.Landscape
    MediaCategory.PORTRAITS -> Icons.Default.Face
    MediaCategory.MUSIC_VIDEOS -> Icons.Default.MusicNote
    MediaCategory.CINEMATIC -> Icons.Default.Movie
    MediaCategory.NIGHT_CITIES -> Icons.Default.LocationCity
    MediaCategory.MACRO_WILDLIFE -> Icons.Default.Pets
    MediaCategory.CYBERPUNK -> Icons.Default.AutoAwesome
}
