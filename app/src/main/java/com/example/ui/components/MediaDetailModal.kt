package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.ui.theme.Badge4K
import com.example.ui.theme.Badge8K
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.LuminaCyan
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaPrimary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MediaDetailModal(
    items: List<MediaItem>,
    initialItemId: String,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenDownload: (MediaItem) -> Unit,
    onOpenWallpaper: (MediaItem) -> Unit,
    onOpenAi: (MediaItem) -> Unit,
    onOpenEditor: (MediaItem) -> Unit,
    onOpenInReels: (MediaItem) -> Unit,
    onShare: (MediaItem) -> Unit
) {
    if (items.isEmpty()) return

    val initialPage = remember(initialItemId, items.size) {
        items.indexOfFirst { it.id == initialItemId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { items.size }
    )

    val currentItem = items.getOrElse(pagerState.currentPage) { items.first() }

    // Zoom & Pan state bound to the active page (reset whenever user swipes to another item)
    var targetScale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var showChrome by remember { mutableStateOf(true) }
    var showSpecsSheet by remember { mutableStateOf(false) }
    var isVideoPlaying by remember { mutableStateOf(true) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(),
        label = "zoom_scale"
    )

    // Reset zoom & video preview when swiping to a new page
    LaunchedEffect(pagerState.currentPage) {
        targetScale = 1f
        offsetX = 0f
        offsetY = 0f
        isVideoPlaying = true
    }

    val isZoomedIn = targetScale > 1.05f

    fun clampOffsets(newScale: Float, rawX: Float, rawY: Float): Pair<Float, Float> {
        val maxX = ((viewportSize.width * (newScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxY = ((viewportSize.height * (newScale - 1f)) / 2f).coerceAtLeast(0f)
        return rawX.coerceIn(-maxX, maxX) to rawY.coerceIn(-maxY, maxY)
    }

    fun applyZoom(newScale: Float) {
        val clamped = newScale.coerceIn(1f, 5f)
        targetScale = clamped
        if (clamped <= 1.01f) {
            offsetX = 0f
            offsetY = 0f
        } else {
            val (cx, cy) = clampOffsets(clamped, offsetX, offsetY)
            offsetX = cx
            offsetY = cy
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .onSizeChanged { viewportSize = it }
                .testTag("media_detail_modal")
        ) {
            // Swipeable Pager (locks horizontal swipe automatically while zoomed in so panning is smooth)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isZoomedIn,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("lightbox_pager")
            ) { page ->
                val pageItem = items[page]
                val isActivePage = page == pagerState.currentPage
                val pageScale = if (isActivePage) animatedScale else 1f
                val pageOffsetX = if (isActivePage) offsetX else 0f
                val pageOffsetY = if (isActivePage) offsetY else 0f

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isActivePage) {
                            detectTapGestures(
                                onTap = {
                                    if (pageItem.type == MediaType.VIDEO && !isZoomedIn) {
                                        isVideoPlaying = !isVideoPlaying
                                    }
                                    showChrome = !showChrome
                                },
                                onDoubleTap = {
                                    if (targetScale > 1.2f) {
                                        applyZoom(1f)
                                    } else {
                                        applyZoom(2.5f)
                                    }
                                }
                            )
                        }
                        .pointerInput(isActivePage) {
                            if (!isActivePage) return@pointerInput
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (targetScale * zoom).coerceIn(1f, 5f)
                                targetScale = newScale
                                if (newScale > 1.01f) {
                                    val (cx, cy) = clampOffsets(newScale, offsetX + pan.x, offsetY + pan.y)
                                    offsetX = cx
                                    offsetY = cy
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val context = LocalContext.current
                    val mediaModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = pageScale,
                            scaleY = pageScale,
                            translationX = pageOffsetX,
                            translationY = pageOffsetY
                        )

                    if (pageItem.localDrawableId != null) {
                        Image(
                            painter = painterResource(id = pageItem.localDrawableId),
                            contentDescription = if (isArabic) pageItem.titleAr else pageItem.title,
                            modifier = mediaModifier,
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(pageItem.mediaUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = if (isArabic) pageItem.titleAr else pageItem.title,
                            modifier = mediaModifier,
                            contentScale = ContentScale.Fit
                        )
                    }

                    // Subtle Video Play/Pause Indicator when viewing video items
                    if (pageItem.type == MediaType.VIDEO && showChrome && !isZoomedIn) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, LuminaCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clickable { isVideoPlaying = !isVideoPlaying }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isArabic) "تشغيل أو إيقاف" else "Play/Pause",
                                    tint = LuminaCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${pageItem.videoDuration ?: "4K"} · ${pageItem.fps} FPS",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Top Chrome Bar (Counter, Resolution, Reels, Close)
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("lightbox_close_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isArabic) "إغلاق" else "Close",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Page Counter Pill (e.g., 1 / 10)
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${items.size}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = if (currentItem.resolution.contains("8K")) Badge8K else Badge4K,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = currentItem.resolution,
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Button(
                            onClick = { onOpenInReels(currentItem) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimary),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.ViewDay, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "ريلز" else "Reels",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bottom Floating Zoom Controls + Item Actions Overlay
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f), Color.Black)
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Interactive Zoom Bar (- | 100% | + | Reset)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = DarkSurfaceCard.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, LuminaCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("zoom_controls_bar")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                IconButton(
                                    onClick = { applyZoom(targetScale - 0.5f) },
                                    enabled = targetScale > 1.01f,
                                    modifier = Modifier.testTag("zoom_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ZoomOut,
                                        contentDescription = if (isArabic) "تصغير" else "Zoom out",
                                        tint = if (targetScale > 1.01f) Color.White else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Text(
                                    text = "${(targetScale * 100).toInt()}%",
                                    color = LuminaCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .testTag("zoom_percentage_label")
                                )

                                IconButton(
                                    onClick = { applyZoom(targetScale + 0.75f) },
                                    enabled = targetScale < 4.99f,
                                    modifier = Modifier.testTag("zoom_in_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ZoomIn,
                                        contentDescription = if (isArabic) "تكبير" else "Zoom in",
                                        tint = if (targetScale < 4.99f) Color.White else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                if (isZoomedIn) {
                                    IconButton(
                                        onClick = { applyZoom(1f) },
                                        modifier = Modifier.testTag("zoom_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = if (isArabic) "إعادة الضبط" else "Reset zoom",
                                            tint = LuminaGold,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Title, Category & Zoom Hint
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isArabic) currentItem.titleAr else currentItem.title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentItem.author} · ${if (isArabic) currentItem.category.titleAr else currentItem.category.titleEn} · ${currentItem.dimensions}",
                            color = LuminaCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Primary Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onOpenAi(currentItem) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminaPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isArabic) "ذكاء AI" else "AI", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        Button(
                            onClick = { onOpenWallpaper(currentItem) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminaGold),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isArabic) "خلفية" else "Wall", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        Button(
                            onClick = { onOpenDownload(currentItem) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminaCyan),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isArabic) "تنزيل" else "Save", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    // Secondary Utility Icon Row (all 48dp accessible touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LightboxIconAction(
                            icon = if (currentItem.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            label = if (isArabic) "إعجاب" else "Like",
                            tint = if (currentItem.isLiked) Color(0xFFFF2D55) else Color.White,
                            onClick = { onToggleLike(currentItem.id) },
                            testTag = "detail_like_button"
                        )
                        LightboxIconAction(
                            icon = Icons.Default.Tune,
                            label = if (isArabic) "تحرير" else "Edit",
                            tint = LuminaCyan,
                            onClick = { onOpenEditor(currentItem) },
                            testTag = "detail_edit_button"
                        )
                        LightboxIconAction(
                            icon = Icons.Default.Info,
                            label = if (isArabic) "المواصفات" else "Specs",
                            tint = if (showSpecsSheet) LuminaGold else Color.White,
                            onClick = { showSpecsSheet = !showSpecsSheet },
                            testTag = "detail_specs_button"
                        )
                        LightboxIconAction(
                            icon = Icons.Default.Share,
                            label = if (isArabic) "مشاركة" else "Share",
                            tint = Color.White,
                            onClick = { onShare(currentItem) },
                            testTag = "detail_share_button"
                        )
                    }

                    // Expanded EXIF & Technical Specs Grid
                    AnimatedVisibility(visible = showSpecsSheet) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DarkSurfaceCard,
                            border = BorderStroke(1.dp, DarkBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "المواصفات التقنية وبيانات الكاميرا" else "Camera & Technical Specs",
                                    color = LuminaCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SpecChip(
                                        label = if (isArabic) "الكاميرا" else "Camera",
                                        value = currentItem.cameraSpecs,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SpecChip(
                                        label = if (isArabic) "الإعدادات" else "Exposure",
                                        value = "${currentItem.aperture} · ${currentItem.shutterSpeed} · ${currentItem.iso}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SpecChip(
                                        label = if (isArabic) "الدقة والحجم" else "Resolution",
                                        value = "${currentItem.dimensions} · ${currentItem.fileSize}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SpecChip(
                                        label = if (isArabic) "البت ريت" else "Bitrate",
                                        value = "${currentItem.bitrate} · ${currentItem.fps} FPS",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LightboxIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SpecChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
