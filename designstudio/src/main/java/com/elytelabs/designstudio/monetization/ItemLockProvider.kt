package com.elytelabs.designstudio.monetization

import android.content.Context
import com.elytelabs.designstudio.core.FrameStyle
import com.elytelabs.designstudio.core.FilterEffect
import com.elytelabs.designstudio.core.StudioTab

sealed class LockableItem {
    data class Font(val fontResId: Int) : LockableItem()
    data class Background(val resId: Int) : LockableItem()
    data class Color(val colorInt: Int) : LockableItem()
    data class StudioFeatureTab(val tab: StudioTab) : LockableItem()
    data class Frame(val frameStyle: FrameStyle) : LockableItem()
    data class Filter(val filterEffect: FilterEffect) : LockableItem()
    data object Watermark : LockableItem()
    data object GalleryPicker : LockableItem()
}

interface ItemLockProvider {
    fun isFontLocked(fontResId: Int): Boolean = false
    fun isBackgroundLocked(resId: Int): Boolean = false
    fun isColorLocked(colorInt: Int): Boolean = false
    fun isTabLocked(tab: StudioTab): Boolean = false
    fun isFrameLocked(style: FrameStyle): Boolean = false
    fun isFilterLocked(effect: FilterEffect): Boolean = false
    fun isWatermarkLocked(): Boolean = false
    fun isGalleryLocked(): Boolean = false
}

class DefaultItemLockProvider(
    private var timedPassManager: TimedPassManager? = null
) : ItemLockProvider {

    private val lockedFonts = mutableSetOf<Int>()
    private val lockedBackgrounds = mutableSetOf<Int>()
    private val lockedColors = mutableSetOf<Int>()
    private val lockedTabs = mutableSetOf<StudioTab>()
    private val lockedFrames = mutableSetOf<FrameStyle>()
    private val lockedFilters = mutableSetOf<FilterEffect>()
    private var lockWatermark = false
    private var lockGallery = false

    fun attachTimedPass(context: Context) = apply {
        this.timedPassManager = TimedPassManager(context)
    }

    fun setTimedPassManager(manager: TimedPassManager?) = apply {
        this.timedPassManager = manager
    }

    fun isPassActive(): Boolean = timedPassManager?.isPassActive() == true

    fun grantTimedPass(hours: Int = TimedPassManager.DEFAULT_PASS_HOURS): Long {
        return timedPassManager?.grantTimedPassHours(hours) ?: 0L
    }

    fun grantTimedPassMillis(durationMillis: Long): Long {
        return timedPassManager?.grantTimedPass(durationMillis) ?: 0L
    }

    fun getRemainingPassFormatted(): String = timedPassManager?.getRemainingFormatted() ?: "Expired"

    fun revokePass() = apply {
        timedPassManager?.revokePass()
    }

    // Font Locking
    fun lockFont(fontResId: Int) = apply { lockedFonts.add(fontResId) }
    fun lockFonts(vararg fontResIds: Int) = apply { lockedFonts.addAll(fontResIds.toList()) }
    fun lockFonts(fontResIds: Collection<Int>) = apply { lockedFonts.addAll(fontResIds) }
    fun unlockFont(fontResId: Int) = apply { lockedFonts.remove(fontResId) }

    // Background Locking
    fun lockBackground(resId: Int) = apply { lockedBackgrounds.add(resId) }
    fun lockBackgrounds(vararg resIds: Int) = apply { lockedBackgrounds.addAll(resIds.toList()) }
    fun lockBackgrounds(resIds: Collection<Int>) = apply { lockedBackgrounds.addAll(resIds) }
    fun unlockBackground(resId: Int) = apply { lockedBackgrounds.remove(resId) }

    // Color Locking
    fun lockColor(colorInt: Int) = apply { lockedColors.add(colorInt) }
    fun lockColors(vararg colorInts: Int) = apply { lockedColors.addAll(colorInts.toList()) }
    fun lockColors(colorInts: Collection<Int>) = apply { lockedColors.addAll(colorInts) }
    fun unlockColor(colorInt: Int) = apply { lockedColors.remove(colorInt) }

    // Tab Locking
    fun lockTab(tab: StudioTab) = apply { lockedTabs.add(tab) }
    fun lockTabs(vararg tabs: StudioTab) = apply { lockedTabs.addAll(tabs.toList()) }
    fun lockTabs(tabs: Collection<StudioTab>) = apply { lockedTabs.addAll(tabs) }
    fun unlockTab(tab: StudioTab) = apply { lockedTabs.remove(tab) }

    // Frame Locking
    fun lockFrame(style: FrameStyle) = apply { lockedFrames.add(style) }
    fun unlockFrame(style: FrameStyle) = apply { lockedFrames.remove(style) }

    // Filter Locking
    fun lockFilter(effect: FilterEffect) = apply { lockedFilters.add(effect) }
    fun unlockFilter(effect: FilterEffect) = apply { lockedFilters.remove(effect) }

    // Watermark & Gallery
    fun lockWatermark(lock: Boolean = true) = apply { this.lockWatermark = lock }
    fun lockGallery(lock: Boolean = true) = apply { this.lockGallery = lock }

    fun unlockAll() = apply {
        lockedFonts.clear()
        lockedBackgrounds.clear()
        lockedColors.clear()
        lockedTabs.clear()
        lockedFrames.clear()
        lockedFilters.clear()
        lockWatermark = false
        lockGallery = false
    }

    override fun isFontLocked(fontResId: Int): Boolean = !isPassActive() && lockedFonts.contains(fontResId)
    override fun isBackgroundLocked(resId: Int): Boolean = !isPassActive() && lockedBackgrounds.contains(resId)
    override fun isColorLocked(colorInt: Int): Boolean = !isPassActive() && lockedColors.contains(colorInt)
    override fun isTabLocked(tab: StudioTab): Boolean = !isPassActive() && lockedTabs.contains(tab)
    override fun isFrameLocked(style: FrameStyle): Boolean = !isPassActive() && lockedFrames.contains(style)
    override fun isFilterLocked(effect: FilterEffect): Boolean = !isPassActive() && lockedFilters.contains(effect)
    override fun isWatermarkLocked(): Boolean = !isPassActive() && lockWatermark
    override fun isGalleryLocked(): Boolean = !isPassActive() && lockGallery
}
