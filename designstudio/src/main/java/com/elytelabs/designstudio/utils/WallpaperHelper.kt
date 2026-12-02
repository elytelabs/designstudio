package com.elytelabs.designstudio.utils

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import com.elytelabs.designstudio.core.WallpaperTarget

object WallpaperHelper {

    fun setAsWallpaper(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperTarget
    ): Boolean {
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val whichFlag = when (target) {
                WallpaperTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            wallpaperManager.setBitmap(bitmap, null, true, whichFlag)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
