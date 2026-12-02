package com.elytelabs.designstudio.core

import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt

data class StudioColorItem(
    val name: String,
    val color: Int
)

object StudioPalette {

    fun isDarkColor(color: Int): Boolean {
        return ColorUtils.calculateLuminance(color) < 0.5
    }

    val defaultColorPalette = listOf(
        StudioColorItem("Pure White", Color.WHITE),
        StudioColorItem("Warm Ivory", "#FFFDD0".toColorInt()),
        StudioColorItem("Gold Sun", "#FFD700".toColorInt()),
        StudioColorItem("Amber Glow", "#FFB74D".toColorInt()),
        StudioColorItem("Rose Blush", "#F48FB1".toColorInt()),
        StudioColorItem("Mint Ice", "#A7F3D0".toColorInt()),
        StudioColorItem("Sky Cyan", "#38BDF8".toColorInt()),
        StudioColorItem("Lavender", "#DDD6FE".toColorInt()),
        StudioColorItem("Charcoal", "#111827".toColorInt()),
        StudioColorItem("Espresso", "#2E1C14".toColorInt()),
        StudioColorItem("Royal Navy", "#1E293B".toColorInt()),
        StudioColorItem("Deep Emerald", "#064E3B".toColorInt()),
        StudioColorItem("Crimson", "#4C0519".toColorInt()),
        StudioColorItem("Midnight", "#2E1065".toColorInt())
    )

    val defaultGradientPresets = listOf(
        BackgroundStyle.GradientBg(intArrayOf("#0F2027".toColorInt(), "#203A43".toColorInt(), "#2C5364".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#1A2A6C".toColorInt(), "#B21F1F".toColorInt(), "#FDBB2D".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#232526".toColorInt(), "#414345".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#4A0E4E".toColorInt(), "#1F1C2C".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#000428".toColorInt(), "#004E92".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#141E30".toColorInt(), "#243B55".toColorInt())),
        BackgroundStyle.GradientBg(intArrayOf("#2E0854".toColorInt(), "#10002B".toColorInt()))
    )

    val defaultSolidColorPresets = listOf(
        BackgroundStyle.SolidColorBg("#121212".toColorInt()),
        BackgroundStyle.SolidColorBg("#1E1E2E".toColorInt()),
        BackgroundStyle.SolidColorBg("#1B2A4A".toColorInt()),
        BackgroundStyle.SolidColorBg("#2D1B36".toColorInt()),
        BackgroundStyle.SolidColorBg("#1B3B2B".toColorInt()),
        BackgroundStyle.SolidColorBg("#3D1E1E".toColorInt()),
        BackgroundStyle.SolidColorBg("#FFFFFF".toColorInt()),
        BackgroundStyle.SolidColorBg("#F3F4F6".toColorInt())
    )

    // Curated Palette Categories for Typography & Swatches
    val MOTIVATIONAL_BOLD = listOf(
        "#FFFFFF".toColorInt(),
        "#F59E0B".toColorInt(),
        "#EA580C".toColorInt(),
        "#E11D48".toColorInt(),
        "#4F46E5".toColorInt(),
        "#0D9488".toColorInt(),
        "#0284C7".toColorInt(),
        "#7C3AED".toColorInt(),
        "#10B981".toColorInt()
    )

    val AESTHETIC_NEON = listOf(
        "#06B6D4".toColorInt(),
        "#8B5CF6".toColorInt(),
        "#DB2777".toColorInt(),
        "#38BDF8".toColorInt(),
        "#FBBF24".toColorInt(),
        "#A855F7".toColorInt(),
        "#EC4899".toColorInt(),
        "#14B8A6".toColorInt(),
        "#84CC16".toColorInt()
    )

    val NATURE_SUFI_CALM = listOf(
        "#E8D5B5".toColorInt(), "#D4A373".toColorInt(), "#CCD5AE".toColorInt(),
        "#E9EDC9".toColorInt(), "#FAEDCD".toColorInt(), "#8CB369".toColorInt(),
        "#588157".toColorInt(), "#3A5A40".toColorInt(), "#344E41".toColorInt()
    )

    val PASTEL_SOFT = listOf(
        "#FCEADE".toColorInt(), "#EAFAF1".toColorInt(), "#E8F8F5".toColorInt(),
        "#FEF9E7".toColorInt(), "#FDEDEC".toColorInt(), "#F4ECF7".toColorInt(),
        "#EBF5FB".toColorInt(), "#D5D8DC".toColorInt(), "#FCF3CF".toColorInt()
    )

    val MELANCHOLY_DARK = listOf(
        "#E0E1DD".toColorInt(), "#778DA9".toColorInt(), "#415A77".toColorInt(),
        "#1B263B".toColorInt(), "#0D1B2A".toColorInt(), "#8D99AE".toColorInt(),
        "#2B2D42".toColorInt(), "#4A4E69".toColorInt(), "#22223B".toColorInt()
    )

    val VINTAGE_EARTHY = listOf(
        "#DDA15E".toColorInt(), "#BC6C25".toColorInt(), "#B7B7A4".toColorInt(),
        "#A5A58D".toColorInt(), "#6B705C".toColorInt(), "#CB997E".toColorInt(),
        "#DDBEA9".toColorInt(), "#FFE8D6".toColorInt(), "#B5838D".toColorInt()
    )

    val ALL_CURATED = (
        listOf(
            "#FFFFFF".toColorInt(), "#000000".toColorInt(), "#1E293B".toColorInt(),
            "#F8FAFC".toColorInt(), "#64748B".toColorInt(), "#94A3B8".toColorInt()
        ) +
        MOTIVATIONAL_BOLD +
        AESTHETIC_NEON +
        NATURE_SUFI_CALM +
        PASTEL_SOFT +
        MELANCHOLY_DARK +
        VINTAGE_EARTHY
    ).distinct()
}
