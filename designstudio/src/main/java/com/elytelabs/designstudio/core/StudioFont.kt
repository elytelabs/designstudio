package com.elytelabs.designstudio.core

import androidx.annotation.FontRes
import java.io.Serializable

data class StudioFont(
    val id: String,
    val name: String,
    val sampleText: String = "Aa Bb Cc",
    @param:FontRes val fontResId: Int = 0
) : Serializable {
    companion object {
        val defaultFontCatalog = listOf(
            StudioFont("default_sans", "Sans Serif", "Aa Bb Cc", 0),
            StudioFont("default_serif", "Serif Classical", "Aa Bb Cc", 0),
            StudioFont("default_mono", "Monospace Code", "Aa Bb Cc", 0),
            StudioFont("default_casual", "Casual Modern", "Aa Bb Cc", 0),
            StudioFont("default_cursive", "Cursive Script", "Aa Bb Cc", 0)
        )
    }
}
