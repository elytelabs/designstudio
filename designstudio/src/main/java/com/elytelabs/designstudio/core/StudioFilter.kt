package com.elytelabs.designstudio.core

enum class FilterEffect(
    val title: String,
    val tintColorArgb: Int,
    val previewGradientColors: IntArray
) {
    NONE("Original", 0x00000000, intArrayOf(0xFF64748B.toInt(), 0xFF94A3B8.toInt())),
    SEPIA("Sepia", 0x4D704214, intArrayOf(0xFF704214.toInt(), 0xFFD4A373.toInt())),
    WARM_AMBER("Amber", 0x4DFF8F00.toInt(), intArrayOf(0xFFFF8F00.toInt(), 0xFFFFC107.toInt())),
    GOLDEN_GLOW("Golden", 0x4DFFD700.toInt(), intArrayOf(0xFFFFB300.toInt(), 0xFFFFE082.toInt())),
    MOONLIT_NIGHT("Moonlit", 0x590D1B2A.toInt(), intArrayOf(0xFF0D1B2A.toInt(), 0xFF415A77.toInt())),
    EMERALD_CALM("Emerald", 0x4D004D40, intArrayOf(0xFF004D40.toInt(), 0xFF26A69A.toInt())),
    ROSE_VELVET("Rose", 0x4D880E4F.toInt(), intArrayOf(0xFF880E4F.toInt(), 0xFFEC407A.toInt())),
    NOIR_BW("Noir", 0x66000000, intArrayOf(0xFF111827.toInt(), 0xFF6B7280.toInt()))
}
