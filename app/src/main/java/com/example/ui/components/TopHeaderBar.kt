package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MediaCategory
import com.example.model.MediaType
import com.example.model.SortOption
import com.example.model.ViewDisplayMode
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.LuminaCyan
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopHeaderBar(
    displayMode: ViewDisplayMode,
    selectedCategory: MediaCategory,
    selectedSort: SortOption,
    selectedType: MediaType?,
    searchQuery: String,
    isArabic: Boolean,
    onDisplayModeChange: (ViewDisplayMode) -> Unit,
    onCategoryChange: (MediaCategory) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onTypeChange: (MediaType?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenAddMedia: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSearchExpanded by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }
    var isTypeMenuExpanded by remember { mutableStateOf(false) }

    val isGridMode = displayMode == ViewDisplayMode.GRID_GALLERY

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (isGridMode) {
                    Brush.verticalGradient(
                        colors = listOf(DarkBackground, DarkBackground.copy(alpha = 0.96f))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.95f),
                            Color.Black.copy(alpha = 0.72f),
                            Color.Transparent
                        )
                    )
                }
            )
            .padding(top = 6.dp, bottom = if (isGridMode) 6.dp else 10.dp)
    ) {
        // Top Row: App Brand / Mode Switcher Tabs / Search & Add Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App Logo & Title (tap to toggle Arabic/English)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleLanguage)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = LuminaPrimary.copy(alpha = 0.3f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminaCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LuminaCyan,
                        modifier = Modifier
                            .padding(5.dp)
                            .size(16.dp)
                    )
                }
                Text(
                    text = "LUMINA 4K",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 0.8.sp
                )
            }

            // Mode Switcher Pills: [المعرض / Gallery] | [تيك توك / Reels]
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Grid Gallery Mode
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (displayMode == ViewDisplayMode.GRID_GALLERY) LuminaCyan else Color.Transparent
                            )
                            .clickable { onDisplayModeChange(ViewDisplayMode.GRID_GALLERY) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("mode_grid"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = null,
                                tint = if (displayMode == ViewDisplayMode.GRID_GALLERY) Color.Black else Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isArabic) "المعرض" else "Gallery",
                                color = if (displayMode == ViewDisplayMode.GRID_GALLERY) Color.Black else Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // TikTok Reels Mode
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (displayMode == ViewDisplayMode.TIKTOK_REELS) LuminaPrimary else Color.Transparent
                            )
                            .clickable { onDisplayModeChange(ViewDisplayMode.TIKTOK_REELS) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("mode_tiktok"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewDay,
                                contentDescription = null,
                                tint = if (displayMode == ViewDisplayMode.TIKTOK_REELS) Color.White else Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isArabic) "تيك توك" else "Reels",
                                color = if (displayMode == ViewDisplayMode.TIKTOK_REELS) Color.White else Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Right Action Icons: Search toggle & Add Media button (48dp touch targets)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isSearchExpanded = !isSearchExpanded },
                    modifier = Modifier.testTag("search_toggle_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (isArabic) "بحث" else "Search",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenAddMedia,
                    modifier = Modifier.testTag("add_media_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(LuminaPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (isArabic) "إضافة محتوى" else "Add Media",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Expandable Search Field
        AnimatedVisibility(
            visible = isSearchExpanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field"),
                    placeholder = {
                        Text(
                            text = if (isArabic) "ابحث عن صور أو فيديوهات 4K أو فنانين..." else "Search 4K photos, videos, creators...",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = LuminaCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface.copy(alpha = 0.8f),
                        focusedBorderColor = LuminaCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Second Row: Sort / Media Filter Chips & Category Scroll
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sort Dropdown Button (الأحدث أولاً / الأقدم أولاً)
            Box {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminaGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { isSortMenuExpanded = true }
                        .testTag("sort_filter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = if (isArabic) "فرز" else "Sort",
                            tint = LuminaGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isArabic) selectedSort.titleAr else selectedSort.titleEn,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                DropdownMenu(
                    expanded = isSortMenuExpanded,
                    onDismissRequest = { isSortMenuExpanded = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isArabic) option.titleAr else option.titleEn,
                                    color = if (selectedSort == option) LuminaCyan else Color.White,
                                    fontWeight = if (selectedSort == option) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onSortChange(option)
                                isSortMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Media Type Filter (Photos vs Videos vs All)
            Box {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminaCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { isTypeMenuExpanded = true }
                        .testTag("type_filter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = if (isArabic) "نوع الوسائط" else "Type",
                            tint = LuminaCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when (selectedType) {
                                MediaType.PHOTO -> if (isArabic) "صور فقط" else "Photos"
                                MediaType.VIDEO -> if (isArabic) "فيديو فقط" else "Videos"
                                null -> if (isArabic) "الكل (صور وفيديو)" else "All Media"
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                DropdownMenu(
                    expanded = isTypeMenuExpanded,
                    onDismissRequest = { isTypeMenuExpanded = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "الكل (صور وفيديوهات)" else "All (Photos & Videos)", color = Color.White) },
                        onClick = {
                            onTypeChange(null)
                            isTypeMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "صور 4K فقط" else "4K Photos Only", color = Color.White) },
                        onClick = {
                            onTypeChange(MediaType.PHOTO)
                            isTypeMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isArabic) "فيديوهات 4K فقط" else "4K Videos Only", color = Color.White) },
                        onClick = {
                            onTypeChange(MediaType.VIDEO)
                            isTypeMenuExpanded = false
                        }
                    )
                }
            }

            if (!isGridMode) {
                Spacer(modifier = Modifier.width(8.dp))

                // Horizontal Scrollable Category Chips for TikTok Reels Mode
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaCategory.entries.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) LuminaPrimary else Color.White.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) LuminaCyan else Color.White.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onCategoryChange(category) }
                                .testTag("category_chip_${category.name}")
                        ) {
                            Text(
                                text = if (isArabic) category.titleAr else category.titleEn,
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
