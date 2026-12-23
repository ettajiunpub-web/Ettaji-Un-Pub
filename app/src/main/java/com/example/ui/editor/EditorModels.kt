package com.example.ui.editor

enum class ImageFilterType(val titleAr: String, val titleEn: String) {
    ORIGINAL("أصلي", "Original"),
    CYBER_CYAN("سايبر سيان", "Cyber Cyan"),
    NEON_VIBRANT("نيون فيبرانت", "Neon Pop"),
    CINEMATIC_GOLD("سينما ذهبية", "Cinematic Gold"),
    NOIR_BW("أبيض وأسود درامي", "Noir B&W"),
    VINTAGE_SEPIA("ريترو كلاسيك", "Vintage Sepia"),
    AMOLED_DARK("أموليد فائق التباين", "AMOLED Deep"),
    VIVID_NATURE("طبيعة مشبعة 8K", "Vivid 8K"),
    PASTEL_DREAM("باستيل سينمائي", "Pastel Dream")
}

enum class CropRatio(val titleAr: String, val titleEn: String, val ratioFloat: Float?) {
    ORIGINAL("الأصل", "Original", null),
    RATIO_9_16("9:16 ريلز وتيك توك", "9:16 Reels", 9f / 16f),
    RATIO_1_1("1:1 مربع", "1:1 Square", 1f),
    RATIO_16_9("16:9 شاشة سينما", "16:9 Wide", 16f / 9f),
    RATIO_4_5("4:5 بورتريه", "4:5 Portrait", 4f / 5f),
    RATIO_4_3("4:3 كلاسيكي", "4:3 Classic", 4f / 3f)
}

data class EditorState(
    val selectedFilter: ImageFilterType = ImageFilterType.ORIGINAL,
    val brightness: Float = 0f,      // -1.0 to 1.0 (default 0)
    val contrast: Float = 1.0f,     // 0.2 to 2.0 (default 1.0)
    val saturation: Float = 1.0f,   // 0.0 to 2.5 (default 1.0)
    val warmth: Float = 0f,         // -1.0 to 1.0 (cool to warm)
    val vignette: Float = 0f,       // 0.0 to 1.0
    val cropRatio: CropRatio = CropRatio.ORIGINAL,
    val rotationDegrees: Float = 0f,
    val isFlippedHorizontal: Boolean = false
) {
    val isEdited: Boolean
        get() = selectedFilter != ImageFilterType.ORIGINAL ||
                brightness != 0f ||
                contrast != 1.0f ||
                saturation != 1.0f ||
                warmth != 0f ||
                vignette != 0f ||
                cropRatio != CropRatio.ORIGINAL ||
                rotationDegrees != 0f ||
                isFlippedHorizontal
}
