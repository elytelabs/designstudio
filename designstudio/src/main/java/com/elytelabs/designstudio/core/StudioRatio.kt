package com.elytelabs.designstudio.core

enum class CardRatio(
    val label: String,
    val ratio: Float, // width / height
    val targetWidth: Int,
    val targetHeight: Int
) {
    SQUARE("1:1 Feed", 1.0f, 1080, 1080),
    PORTRAIT("4:5 Post", 0.8f, 1080, 1350),
    STORY("9:16 Status", 9f / 16f, 1080, 1920),
    WALLPAPER("9:20 Wallpaper", 9f / 20f, 1080, 2400)
}
