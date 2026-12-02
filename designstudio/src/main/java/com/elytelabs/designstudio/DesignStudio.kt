package com.elytelabs.designstudio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import com.elytelabs.designstudio.core.StudioFont
import com.elytelabs.designstudio.core.StudioTab
import com.elytelabs.designstudio.core.TypographyConfig
import com.elytelabs.designstudio.dialogs.ImagePickerBottomSheet
import com.elytelabs.designstudio.dialogs.TextStudioBottomSheet
import com.elytelabs.designstudio.monetization.ItemLockProvider
import com.elytelabs.designstudio.ui.StudioActivity

/**
 * Universal Entry Point and Facade API for DesignStudio.
 * Provides unified access to:
 * 1. Full-Screen Creative Card Design Studio (StudioActivity)
 * 2. In-Place Text Typography BottomSheet (TextStudioBottomSheet)
 * 3. In-Place Wallpaper and Image Picker BottomSheet (ImagePickerBottomSheet)
 */
object DesignStudio {

    const val EXTRA_QUOTE_TEXT = "EXTRA_STUDIO_QUOTE_TEXT"
    const val EXTRA_AUTHOR = "EXTRA_STUDIO_AUTHOR"
    const val EXTRA_CATEGORY = "EXTRA_STUDIO_CATEGORY"
    const val EXTRA_WATERMARK = "EXTRA_STUDIO_WATERMARK"
    const val EXTRA_APP_NAME = "EXTRA_STUDIO_APP_NAME"

    // Internal Injected Properties & Callbacks
    internal var injectedFonts: List<StudioFont> = emptyList()
    internal var injectedWallpapers: List<Int> = emptyList()
    internal var lockProvider: ItemLockProvider? = null

    internal var onActivityCreated: (((Activity) -> Unit))? = null
    internal var onUnlockWatermarkRequested: (((activity: Activity, onUnlocked: () -> Unit) -> Unit))? = null
    internal var onSaveClicked: (((activity: Activity, onProceed: () -> Unit) -> Unit))? = null
    internal var onShareClicked: (((activity: Activity, onProceed: () -> Unit) -> Unit))? = null
    internal var onExportFinished: (((savedUri: Uri?, isShare: Boolean) -> Unit))? = null
    internal var onBannerContainerReady: (((ViewGroup) -> Unit))? = null

    fun injectFonts(fonts: List<StudioFont>) {
        injectedFonts = fonts
    }

    fun injectWallpapers(wallpapers: List<Int>) {
        injectedWallpapers = wallpapers
    }

    fun setLockProvider(provider: ItemLockProvider?) {
        lockProvider = provider
    }

    internal fun clearSessionCallbacks() {
        onActivityCreated = null
        onUnlockWatermarkRequested = null
        onSaveClicked = null
        onShareClicked = null
        onExportFinished = null
        onBannerContainerReady = null
    }

    // ==========================================
    // 1. Fullscreen Studio Canvas Launchers
    // ==========================================

    class StudioBuilder(private val context: Context) {
        var quoteText: String = ""
        var author: String = ""
        var category: String = ""
        var appName: String = "DesignStudio"
        var watermarkText: String = ""
        var fonts: List<StudioFont> = emptyList()
        var wallpapers: List<Int> = emptyList()
        var lockProvider: ItemLockProvider? = null

        var onUnlockWatermarkRequested: (((activity: Activity, onUnlocked: () -> Unit) -> Unit))? = null
        var onSaveClicked: (((activity: Activity, onProceed: () -> Unit) -> Unit))? = null
        var onShareClicked: (((activity: Activity, onProceed: () -> Unit) -> Unit))? = null
        var onExportFinished: (((savedUri: Uri?, isShare: Boolean) -> Unit))? = null
        var onActivityCreated: (((Activity) -> Unit))? = null
        var onBannerContainerReady: (((ViewGroup) -> Unit))? = null

        fun launch() {
            if (fonts.isNotEmpty()) {
                DesignStudio.injectedFonts = fonts
            }
            if (wallpapers.isNotEmpty()) {
                DesignStudio.injectedWallpapers = wallpapers
            }
            if (lockProvider != null) {
                DesignStudio.lockProvider = lockProvider
            }

            DesignStudio.onActivityCreated = onActivityCreated
            DesignStudio.onUnlockWatermarkRequested = onUnlockWatermarkRequested
            DesignStudio.onSaveClicked = onSaveClicked
            DesignStudio.onShareClicked = onShareClicked
            DesignStudio.onExportFinished = onExportFinished
            DesignStudio.onBannerContainerReady = onBannerContainerReady

            val intent = Intent(context, StudioActivity::class.java).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                putExtra(EXTRA_QUOTE_TEXT, quoteText)
                putExtra(EXTRA_AUTHOR, author)
                putExtra(EXTRA_CATEGORY, category)
                putExtra(EXTRA_APP_NAME, appName)
                if (watermarkText.isNotBlank()) {
                    putExtra(EXTRA_WATERMARK, watermarkText)
                }
            }
            context.startActivity(intent)
        }
    }

    inline fun openStudio(context: Context, block: StudioBuilder.() -> Unit) {
        val builder = StudioBuilder(context)
        builder.block()
        builder.launch()
    }

    inline fun start(context: Context, block: StudioBuilder.() -> Unit) = openStudio(context, block)

    // ==========================================
    // 2. In-Place Modal BottomSheet Launchers
    // ==========================================

    fun showTextStudio(
        context: Context,
        config: TypographyConfig = TypographyConfig(),
        tabs: Set<StudioTab> = StudioTab.DEFAULT,
        onApplied: (TypographyConfig) -> Unit
    ): TextStudioBottomSheet {
        return TextStudioBottomSheet.Builder(context)
            .setConfig(config)
            .setTabs(tabs)
            .apply {
                lockProvider?.let { setLockProvider(it) }
            }
            .setOnTypographyApplied(onApplied)
            .show()
    }

    fun showImagePicker(
        context: Context,
        backgrounds: List<Int> = injectedWallpapers,
        selectedBackgroundResId: Int? = null,
        selectedColor: Int? = null,
        enableGalleryPick: Boolean = true,
        onImageSelected: ((Int) -> Unit)? = null,
        onColorSelected: ((Int) -> Unit)? = null,
        onGalleryClick: (() -> Unit)? = null
    ): ImagePickerBottomSheet {
        return ImagePickerBottomSheet.Builder(context)
            .setBackgrounds(backgrounds)
            .setSelectedBackground(selectedBackgroundResId)
            .setSelectedColor(selectedColor)
            .setEnableGalleryPick(enableGalleryPick, onGalleryClick)
            .apply {
                lockProvider?.let { setLockProvider(it) }
            }
            .apply {
                onImageSelected?.let { setOnImageSelected(it) }
                onColorSelected?.let { setOnColorSelected(it) }
            }
            .show()
    }
}
