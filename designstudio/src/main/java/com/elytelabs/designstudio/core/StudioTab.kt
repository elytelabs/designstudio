package com.elytelabs.designstudio.core

import com.elytelabs.designstudio.R

enum class StudioTab(val title: String, val iconResId: Int) {
    FONT("Font", R.drawable.ic_tab_font),
    COLOR("Color", R.drawable.ic_tile_palette),
    FORMAT("Format", R.drawable.ic_align_center),
    EFFECTS("Effects", R.drawable.ic_tab_effects);

    companion object {
        val DEFAULT: Set<StudioTab> = entries.toSet()
        val ALL: Set<StudioTab> = entries.toSet()
    }
}
