package com.elytelabs.designstudio.core

import android.net.Uri
import java.io.Serializable

enum class GradientDirection(val label: String) {
    VERTICAL("Vertical"),
    DIAGONAL("Diagonal"),
    HORIZONTAL("Horizontal"),
    RADIAL("Radial")
}

enum class WallpaperTarget(val label: String) {
    HOME_SCREEN("Home Screen"),
    LOCK_SCREEN("Lock Screen"),
    BOTH("Both Screens")
}

sealed class BackgroundStyle : Serializable {
    data class ImageBg(val resId: Int) : BackgroundStyle()
    
    data class GradientBg(
        val colors: IntArray,
        val direction: GradientDirection = GradientDirection.VERTICAL
    ) : BackgroundStyle() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is GradientBg) return false
            if (!colors.contentEquals(other.colors)) return false
            if (direction != other.direction) return false
            return true
        }

        override fun hashCode(): Int {
            var result = colors.contentHashCode()
            result = 31 * result + direction.hashCode()
            return result
        }
    }
    
    data class SolidColorBg(val color: Int) : BackgroundStyle()
    
    data class GalleryImage(val uri: Uri) : BackgroundStyle()
}
