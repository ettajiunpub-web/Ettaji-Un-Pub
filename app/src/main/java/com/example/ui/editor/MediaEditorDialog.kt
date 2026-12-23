package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.MediaItem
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
fun MediaEditorDialog(
    item: MediaItem,
    isArabic: Boolean,
    onSave: (EditorState) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(EditorState()) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Filters, 1: Adjust, 2: Crop/Transform
    var isHoldingCompare by remember { mutableStateOf(false) }

    // Compute live ColorFilter
    val liveColorMatrix = remember(
        state.selectedFilter,
        state.brightness,
        state.contrast,
        state.saturation,
        state.warmth,
        isHoldingCompare
    ) {
        if (isHoldingCompare) {
            ColorMatrix() // Neutral default
        } else {
            ColorMatrixHelper.buildColorMatrix(
                filter = state.selectedFilter,
                brightness = state.brightness,
                contrast = state.contrast,
                saturation = state.saturation,
                warmth = state.warmth
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("media_editor_dialog")
        ) {
            // Top Navigation & Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.9f), Color.Transparent)
                        )
                    )
                    .padding(top = 36.dp, start = 14.dp, end = 14.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Close Button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        .testTag("editor_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                // Center Action: Hold to Compare (مقارنة قبل / بعد)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isHoldingCompare) LuminaGold else Color.White.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isHoldingCompare) LuminaGold else Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isHoldingCompare = true
                                    tryAwaitRelease()
                                    isHoldingCompare = false
                                }
                            )
                        }
                        .testTag("editor_compare_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = if (isHoldingCompare) Color.Black else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHoldingCompare) {
                                if (isArabic) "الأصل (قبل التعديل)" else "Original"
                            } else {
                                if (isArabic) "اضغط للمقارنة" else "Hold Compare"
                            },
                            color = if (isHoldingCompare) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right Actions: Reset & Save
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reset Button
                    if (state.isEdited) {
                        IconButton(
                            onClick = { state = EditorState() },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                                .testTag("editor_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Save / Apply Button
                    Button(
                        onClick = { onSave(state) },
                        colors = ButtonDefaults.buttonColors(containerColor = LuminaCyan),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("editor_save_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "حفظ 4K" else "Save",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Center: Live Image Preview Canvas with Crop & Transform
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 90.dp, bottom = 260.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val cropRatio = state.cropRatio.ratioFloat

                val containerModifier = Modifier
                    .then(
                        if (cropRatio != null) Modifier.aspectRatio(cropRatio) else Modifier.fillMaxSize()
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, LuminaCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .background(Color.Black)

                Box(
                    modifier = containerModifier,
                    contentAlignment = Alignment.Center
                ) {
                    val imageModifier = Modifier
                        .fillMaxSize()
                        .rotate(if (isHoldingCompare) 0f else state.rotationDegrees)
                        .scale(
                            scaleX = if (!isHoldingCompare && state.isFlippedHorizontal) -1f else 1f,
                            scaleY = 1f
                        )

                    if (item.localDrawableId != null) {
                        Image(
                            painter = painterResource(id = item.localDrawableId),
                            contentDescription = item.titleAr,
                            modifier = imageModifier,
                            contentScale = ContentScale.Crop,
                            colorFilter = ColorFilter.colorMatrix(liveColorMatrix)
                        )
                    } else {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(item.mediaUrl)
                                .crossfade(false)
                                .build(),
                            contentDescription = item.titleAr,
                            modifier = imageModifier,
                            contentScale = ContentScale.Crop,
                            colorFilter = ColorFilter.colorMatrix(liveColorMatrix)
                        )
                    }

                    // Active Crop Badge overlay
                    if (state.cropRatio != CropRatio.ORIGINAL) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = state.cropRatio.titleAr,
                                color = LuminaCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Editing Workspace: Controls & Tabs
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    // Tool Tabs Switcher: [فلاتر سينمائية] | [ضبط الإضاءة والألوان] | [اقتصاص وتدوير]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EditorTabButton(
                            title = if (isArabic) "فلاتر سينمائية" else "Filters",
                            icon = Icons.Default.ColorLens,
                            isSelected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f),
                            testTag = "tab_filters"
                        )
                        EditorTabButton(
                            title = if (isArabic) "ضبط الألوان" else "Adjust",
                            icon = Icons.Default.Tune,
                            isSelected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f),
                            testTag = "tab_adjust"
                        )
                        EditorTabButton(
                            title = if (isArabic) "اقتصاص وتدوير" else "Crop & Flip",
                            icon = Icons.Default.Crop,
                            isSelected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.weight(1f),
                            testTag = "tab_crop"
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dynamic Control Panel per Tab
                    when (selectedTab) {
                        0 -> {
                            // 1. FILTERS GALLERY
                            FilterSelectionSection(
                                selectedFilter = state.selectedFilter,
                                onSelectFilter = { state = state.copy(selectedFilter = it) }
                            )
                        }
                        1 -> {
                            // 2. ADJUSTMENTS: Brightness, Contrast, Saturation, Warmth
                            AdjustmentsSection(
                                state = state,
                                isArabic = isArabic,
                                onBrightnessChange = { state = state.copy(brightness = it) },
                                onContrastChange = { state = state.copy(contrast = it) },
                                onSaturationChange = { state = state.copy(saturation = it) },
                                onWarmthChange = { state = state.copy(warmth = it) }
                            )
                        }
                        2 -> {
                            // 3. CROP & TRANSFORM
                            CropAndTransformSection(
                                state = state,
                                isArabic = isArabic,
                                onSelectCropRatio = { state = state.copy(cropRatio = it) },
                                onRotate90 = {
                                    state = state.copy(rotationDegrees = (state.rotationDegrees + 90f) % 360f)
                                },
                                onFlipHorizontal = {
                                    state = state.copy(isFlippedHorizontal = !state.isFlippedHorizontal)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterSelectionSection(
    selectedFilter: ImageFilterType,
    onSelectFilter: (ImageFilterType) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ImageFilterType.values().forEach { filter ->
                val isSelected = selectedFilter == filter
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectFilter(filter) }
                        .padding(2.dp)
                        .testTag("filter_option_${filter.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when (filter) {
                                    ImageFilterType.ORIGINAL -> Brush.linearGradient(listOf(Color(0xFF333333), Color(0xFF666666)))
                                    ImageFilterType.CYBER_CYAN -> Brush.linearGradient(listOf(Color(0xFF00D2D3), Color(0xFF0984E3)))
                                    ImageFilterType.NEON_VIBRANT -> Brush.linearGradient(listOf(Color(0xFFFF2D55), Color(0xFF6C5CE7)))
                                    ImageFilterType.CINEMATIC_GOLD -> Brush.linearGradient(listOf(Color(0xFFE17055), Color(0xFFFDCB6E)))
                                    ImageFilterType.NOIR_BW -> Brush.linearGradient(listOf(Color(0xFF111111), Color(0xFFCCCCCC)))
                                    ImageFilterType.VINTAGE_SEPIA -> Brush.linearGradient(listOf(Color(0xFF795548), Color(0xFFD7CCC8)))
                                    ImageFilterType.AMOLED_DARK -> Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF1E272E)))
                                    ImageFilterType.VIVID_NATURE -> Brush.linearGradient(listOf(Color(0xFF00B894), Color(0xFF55EFC4)))
                                    ImageFilterType.PASTEL_DREAM -> Brush.linearGradient(listOf(Color(0xFFA29BFE), Color(0xFFFFEAA7)))
                                }
                            )
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) LuminaCyan else Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(LuminaCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = filter.titleAr,
                        color = if (isSelected) LuminaCyan else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun AdjustmentsSection(
    state: EditorState,
    isArabic: Boolean,
    onBrightnessChange: (Float) -> Unit,
    onContrastChange: (Float) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onWarmthChange: (Float) -> Unit
) {
    var activeAdjustment by remember { mutableIntStateOf(0) } // 0: Brightness, 1: Contrast, 2: Saturation, 3: Warmth

    Column {
        // Adjust Pills: [السطوع] [التباين] [التشبع] [الدفء]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdjustMetricPill(
                title = if (isArabic) "السطوع" else "Brightness",
                valueDisplay = "${(state.brightness * 100).toInt()}%",
                icon = Icons.Default.Brightness6,
                isSelected = activeAdjustment == 0,
                onClick = { activeAdjustment = 0 }
            )
            AdjustMetricPill(
                title = if (isArabic) "التباين" else "Contrast",
                valueDisplay = "${(state.contrast * 100).toInt()}%",
                icon = Icons.Default.Contrast,
                isSelected = activeAdjustment == 1,
                onClick = { activeAdjustment = 1 }
            )
            AdjustMetricPill(
                title = if (isArabic) "التشبع" else "Saturation",
                valueDisplay = "${(state.saturation * 100).toInt()}%",
                icon = Icons.Default.InvertColors,
                isSelected = activeAdjustment == 2,
                onClick = { activeAdjustment = 2 }
            )
            AdjustMetricPill(
                title = if (isArabic) "الدفء" else "Warmth",
                valueDisplay = "${(state.warmth * 100).toInt()}%",
                icon = Icons.Default.WbSunny,
                isSelected = activeAdjustment == 3,
                onClick = { activeAdjustment = 3 }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Active Slider Control with Reset dot
        when (activeAdjustment) {
            0 -> {
                AdjustmentSliderRow(
                    label = if (isArabic) "تعديل مستوى السطوع" else "Brightness Level",
                    value = state.brightness,
                    range = -0.6f..0.6f,
                    onValueChange = onBrightnessChange,
                    onReset = { onBrightnessChange(0f) },
                    displayValue = "${(state.brightness * 100).toInt()}%"
                )
            }
            1 -> {
                AdjustmentSliderRow(
                    label = if (isArabic) "تعديل مستوى التباين" else "Contrast Level",
                    value = state.contrast,
                    range = 0.5f..1.8f,
                    onValueChange = onContrastChange,
                    onReset = { onContrastChange(1.0f) },
                    displayValue = "${(state.contrast * 100).toInt()}%"
                )
            }
            2 -> {
                AdjustmentSliderRow(
                    label = if (isArabic) "تعديل تشبع الألوان" else "Saturation Level",
                    value = state.saturation,
                    range = 0.0f..2.2f,
                    onValueChange = onSaturationChange,
                    onReset = { onSaturationChange(1.0f) },
                    displayValue = "${(state.saturation * 100).toInt()}%"
                )
            }
            3 -> {
                AdjustmentSliderRow(
                    label = if (isArabic) "دفء وحرارة الألوان" else "Color Warmth",
                    value = state.warmth,
                    range = -0.8f..0.8f,
                    onValueChange = onWarmthChange,
                    onReset = { onWarmthChange(0f) },
                    displayValue = "${(state.warmth * 100).toInt()}%"
                )
            }
        }
    }
}

@Composable
fun AdjustmentSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit,
    displayValue: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = displayValue, color = LuminaCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Reset",
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(onClick = onReset)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = LuminaCyan,
                activeTrackColor = LuminaPrimary,
                inactiveTrackColor = DarkBorder
            ),
            modifier = Modifier.fillMaxWidth().testTag("adjustment_slider")
        )
    }
}

@Composable
fun CropAndTransformSection(
    state: EditorState,
    isArabic: Boolean,
    onSelectCropRatio: (CropRatio) -> Unit,
    onRotate90: () -> Unit,
    onFlipHorizontal: () -> Unit
) {
    Column {
        // Transform action buttons: Rotate 90 & Flip Horizontal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRotate90,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.weight(1f).testTag("rotate_90_button")
            ) {
                Icon(Icons.Default.Rotate90DegreesCw, contentDescription = null, tint = LuminaCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "تدوير 90° (${state.rotationDegrees.toInt()}°)" else "Rotate (${state.rotationDegrees.toInt()}°)",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onFlipHorizontal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isFlippedHorizontal) LuminaPrimary else DarkSurfaceCard
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (state.isFlippedHorizontal) LuminaCyan else DarkBorder),
                modifier = Modifier.weight(1f).testTag("flip_horizontal_button")
            ) {
                Icon(Icons.Default.Flip, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "انعكاس أفقي" else "Flip Horizontal",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Crop Ratio Selection Pills
        Text(
            text = if (isArabic) "نسب الاقتصاص القياسية:" else "Aspect Ratio Crop:",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CropRatio.values().forEach { ratio ->
                val isSelected = state.cropRatio == ratio
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) LuminaCyan else DarkSurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) LuminaCyan else DarkBorder
                    ),
                    modifier = Modifier
                        .clickable { onSelectCropRatio(ratio) }
                        .testTag("crop_ratio_${ratio.name}")
                ) {
                    Text(
                        text = ratio.titleAr,
                        color = if (isSelected) Color.Black else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AdjustMetricPill(
    title: String,
    valueDisplay: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) LuminaPrimary else DarkSurfaceCard,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) LuminaCyan else DarkBorder
        ),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("adjust_metric_$title")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else LuminaCyan,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = title,
                color = if (isSelected) Color.White else TextPrimary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = "($valueDisplay)",
                color = if (isSelected) LuminaGold else TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EditorTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) LuminaPrimary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else TextSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = title,
                color = if (isSelected) Color.White else TextSecondary,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
