package com.example.ui.editor

import androidx.compose.ui.graphics.ColorMatrix

object ColorMatrixHelper {

    fun buildColorMatrix(
        filter: ImageFilterType,
        brightness: Float, // -1f to 1f
        contrast: Float,   // 0.2f to 2.5f
        saturation: Float, // 0f to 2.5f
        warmth: Float      // -1f to 1f
    ): ColorMatrix {
        val baseArray = getFilterMatrix(filter)

        // 1. Contrast & Brightness adjustment
        // Contrast scales color values around mid-gray (128):
        // output = (input - 128) * contrast + 128 + brightness * 255
        val scale = contrast
        val shift = (1f - scale) * 128f + (brightness * 255f)

        // Apply scale to RGB diagonals and shift to translation column
        baseArray[0] *= scale
        baseArray[6] *= scale
        baseArray[12] *= scale

        baseArray[4] += shift
        baseArray[9] += shift
        baseArray[14] += shift

        // 2. Warmth / Temperature adjustment
        // Warm: boost red, reduce blue
        // Cool: boost blue, reduce red
        if (warmth != 0f) {
            val redFactor = 1f + (warmth * 0.25f)
            val blueFactor = 1f - (warmth * 0.25f)
            baseArray[0] *= redFactor
            baseArray[12] *= blueFactor
        }

        // 3. Saturation Matrix
        val finalMatrix = ColorMatrix(baseArray)
        if (saturation != 1.0f) {
            val satMatrix = ColorMatrix().apply {
                setToSaturation(saturation.coerceAtLeast(0f))
            }
            finalMatrix.timesAssign(satMatrix)
        }

        return finalMatrix
    }

    private fun getFilterMatrix(filter: ImageFilterType): FloatArray {
        return when (filter) {
            ImageFilterType.ORIGINAL -> floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.CYBER_CYAN -> floatArrayOf(
                0.85f, 0.05f, 0.05f, 0f, 0f,
                0.05f, 1.25f, 0.2f, 0f, 15f,
                0.1f, 0.2f, 1.45f, 0f, 30f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.NEON_VIBRANT -> floatArrayOf(
                1.35f, 0.1f, 0.0f, 0f, 20f,
                0.0f, 1.25f, 0.1f, 0f, 10f,
                0.15f, 0.0f, 1.4f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.CINEMATIC_GOLD -> floatArrayOf(
                1.3f, 0.1f, 0.0f, 0f, 25f,
                0.1f, 1.15f, 0.0f, 0f, 15f,
                0.0f, 0.05f, 0.85f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.NOIR_BW -> floatArrayOf(
                0.299f * 1.3f, 0.587f * 1.3f, 0.114f * 1.3f, 0f, -15f,
                0.299f * 1.3f, 0.587f * 1.3f, 0.114f * 1.3f, 0f, -15f,
                0.299f * 1.3f, 0.587f * 1.3f, 0.114f * 1.3f, 0f, -15f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.VINTAGE_SEPIA -> floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 25f,
                0.349f, 0.686f, 0.168f, 0f, 15f,
                0.272f, 0.534f, 0.131f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.AMOLED_DARK -> floatArrayOf(
                1.5f, 0f, 0f, 0f, -30f,
                0f, 1.5f, 0f, 0f, -30f,
                0f, 0f, 1.5f, 0f, -30f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.VIVID_NATURE -> floatArrayOf(
                1.15f, 0f, 0f, 0f, 5f,
                0f, 1.35f, 0f, 0f, 15f,
                0f, 0f, 1.25f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )

            ImageFilterType.PASTEL_DREAM -> floatArrayOf(
                0.95f, 0.15f, 0.15f, 0f, 35f,
                0.1f, 0.95f, 0.15f, 0f, 35f,
                0.15f, 0.1f, 1.1f, 0f, 40f,
                0f, 0f, 0f, 1f, 0f
            )
        }
    }
}
