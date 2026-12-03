package com.elytelabs.designstudio.ui

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Layout
import android.view.Gravity
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.elytelabs.designstudio.DesignStudio
import com.elytelabs.designstudio.R
import com.elytelabs.designstudio.core.*
import com.elytelabs.designstudio.databinding.ActivityStudioBinding
import com.elytelabs.designstudio.databinding.DialogStudioEditTextBinding
import com.elytelabs.designstudio.render.StudioBitmapRenderer
import com.elytelabs.designstudio.ui.adapters.*
import com.elytelabs.designstudio.utils.EdgeToEdgeHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout

class StudioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudioBinding

    // State Variables
    private var quoteText: String = "The best preparation for tomorrow is doing your best today."
    private var authorName: String = ""
    private var categoryName: String = "Quote Studio"
    private var watermarkText: String = "DesignStudio By Elyte Labs"
    private var appName: String = "DesignStudio"

    private var currentRatio: CardRatio = CardRatio.PORTRAIT
    private var currentBg: BackgroundStyle = BackgroundStyle.SolidColorBg("#1B2A4A".toColorInt())
    private var currentFontRes: Int = 0
    private var currentFontSizeSp: Float = 22f
    private var currentLineSpacing: Float = 1.22f
    private var currentTextColor: Int = Color.WHITE
    private var currentDimAlpha: Float = 0.40f
    private var currentVignetteAlpha: Float = 0.0f
    private var currentFilter: FilterEffect = FilterEffect.NONE
    private var currentFrame: FrameStyle = FrameStyle.NONE
    private var currentAlignment: Layout.Alignment = Layout.Alignment.ALIGN_CENTER
    private var currentLetterSpacing: Float = 0.0f
    private var currentCasing: TextCasing = TextCasing.NORMAL
    private var currentBlurRadius: Int = 0
    private var currentGradientDir: GradientDirection = GradientDirection.VERTICAL
    private var isCategoryVisible: Boolean = true
    private var isWatermarkVisible: Boolean = true
    private var isTextShadowEnabled: Boolean = true
    private var isWatermarkUnlocked: Boolean = false

    private val pickPhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            currentBg = BackgroundStyle.GalleryImage(uri)
            applyBackdrop(currentBg)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        DesignStudio.onActivityCreated?.invoke(this)
        super.onCreate(savedInstanceState)
        binding = ActivityStudioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        EdgeToEdgeHelper.configureSystemBars(this)

        EdgeToEdgeHelper.applyTopInsets(binding.toolbar)
        EdgeToEdgeHelper.applyBottomInsets(binding.bottomControlsContainer)

        val bannerHook = DesignStudio.onBannerContainerReady
        if (bannerHook != null) {
            bannerHook(binding.containerBannerAd)
        }

        extractIntentData()
        setupToolbar()
        setupRatioChips()
        setupDockTabs()
        setupBackdropPanel()
        setupTypographyPanel()
        setupFxPanel()
        setupFramesPanel()
        setupPalettePanel()
        updateCardUi()
    }

    private fun extractIntentData() {
        intent.getStringExtra(DesignStudio.EXTRA_QUOTE_TEXT)?.let { raw ->
            quoteText = raw.replace(Regex("[\\r\\n]{2,}"), "\n").trim()
        }
        intent.getStringExtra(DesignStudio.EXTRA_AUTHOR)?.let { authorName = it }
        intent.getStringExtra(DesignStudio.EXTRA_CATEGORY)?.let { categoryName = it }
        intent.getStringExtra(DesignStudio.EXTRA_APP_NAME)?.let { appName = it }
        val customWm = intent.getStringExtra(DesignStudio.EXTRA_WATERMARK)
        watermarkText = if (!customWm.isNullOrBlank()) customWm else "$appName By Elyte Labs"
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnEditText.setOnClickListener { showEditTextDialog() }

        binding.btnSetWallpaper.setOnClickListener { showSetWallpaperDialog() }

        binding.btnSaveHd.setOnClickListener {
            val proceedSave = {
                Toast.makeText(this, "Exporting card...", Toast.LENGTH_SHORT).show()
                Thread {
                    val bitmap = renderCurrentBitmap()
                    val uri = StudioBitmapRenderer.saveBitmapToGallery(
                        this,
                        bitmap,
                        appName,
                        "${appName.replace(" ", "_")}_${System.currentTimeMillis()}"
                    )
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            DesignStudio.onExportFinished?.invoke(uri, false)
                        }
                    }
                }.start()
            }

            val saveHook = DesignStudio.onSaveClicked
            if (saveHook != null) {
                saveHook(this) { proceedSave() }
            } else {
                proceedSave()
            }
        }

        binding.btnShare.setOnClickListener {
            val proceedShare = {
                Toast.makeText(this, "Preparing share...", Toast.LENGTH_SHORT).show()
                Thread {
                    val bitmap = renderCurrentBitmap()
                    StudioBitmapRenderer.shareBitmap(
                        this,
                        bitmap,
                        quoteText,
                        watermarkText,
                        isWatermarkVisible
                    )
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            DesignStudio.onExportFinished?.invoke(null, true)
                        }
                    }
                }.start()
            }

            val shareHook = DesignStudio.onShareClicked
            if (shareHook != null) {
                shareHook(this) { proceedShare() }
            } else {
                proceedShare()
            }
        }
    }

    private fun setupRatioChips() {
        binding.chipGroupRatio.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                binding.chipRatio11.id -> applyRatio(CardRatio.SQUARE)
                binding.chipRatio45.id -> applyRatio(CardRatio.PORTRAIT)
                binding.chipRatio916.id -> applyRatio(CardRatio.STORY)
                binding.chipRatio920.id -> applyRatio(CardRatio.WALLPAPER)
            }
        }
    }

    private fun applyRatio(ratio: CardRatio) {
        currentRatio = ratio
        binding.aspectFrameLayout.aspectRatio = ratio.ratio
        binding.toolbar.subtitle = getString(R.string.ds_ratio_subtitle_format, ratio.label, ratio.targetWidth, ratio.targetHeight)
    }

    private fun setupDockTabs() {
        val tabLayout = binding.tabLayoutStudio
        tabLayout.addTab(tabLayout.newTab().setText("Backdrop").setIcon(R.drawable.ic_theme))
        tabLayout.addTab(tabLayout.newTab().setText("Text").setIcon(R.drawable.ic_text))
        tabLayout.addTab(tabLayout.newTab().setText("Mood").setIcon(R.drawable.ic_auto_fix))
        tabLayout.addTab(tabLayout.newTab().setText("Frames").setIcon(R.drawable.ic_crop_free))
        tabLayout.addTab(tabLayout.newTab().setText("Colors").setIcon(R.drawable.ic_palette))

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.panelBackdrop.visibility = View.GONE
                binding.panelTypography.visibility = View.GONE
                binding.panelFx.visibility = View.GONE
                binding.panelFrames.visibility = View.GONE
                binding.panelPalette.visibility = View.GONE

                when (tab?.position) {
                    0 -> binding.panelBackdrop.visibility = View.VISIBLE
                    1 -> binding.panelTypography.visibility = View.VISIBLE
                    2 -> binding.panelFx.visibility = View.VISIBLE
                    3 -> binding.panelFrames.visibility = View.VISIBLE
                    4 -> binding.panelPalette.visibility = View.VISIBLE
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupBackdropPanel() {
        binding.btnPickGalleryPhoto.setOnClickListener {
            pickPhotoLauncher.launch("image/*")
        }

        val backdropPresets = mutableListOf<BackgroundStyle>()
        DesignStudio.injectedWallpapers.forEach { resId ->
            backdropPresets.add(BackgroundStyle.ImageBg(resId))
        }
        backdropPresets.addAll(StudioPalette.defaultGradientPresets)
        backdropPresets.addAll(StudioPalette.defaultSolidColorPresets)

        if (backdropPresets.isNotEmpty()) {
            currentBg = backdropPresets.first()
            applyBackdrop(currentBg)
        }

        val adapter = StudioBackdropAdapter(backdropPresets) { selected ->
            currentBg = selected
            applyBackdrop(selected)
        }
        binding.rvBackdrops.adapter = adapter

        binding.chipGroupGradientDir.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                binding.chipGradVertical.id -> currentGradientDir = GradientDirection.VERTICAL
                binding.chipGradDiagonal.id -> currentGradientDir = GradientDirection.DIAGONAL
                binding.chipGradHorizontal.id -> currentGradientDir = GradientDirection.HORIZONTAL
                binding.chipGradRadial.id -> currentGradientDir = GradientDirection.RADIAL
            }
            if (currentBg is BackgroundStyle.GradientBg) {
                currentBg = (currentBg as BackgroundStyle.GradientBg).copy(direction = currentGradientDir)
                applyBackdrop(currentBg)
            }
        }
    }

    private fun applyBackdrop(bg: BackgroundStyle) {
        when (bg) {
            is BackgroundStyle.ImageBg -> {
                binding.layoutGradientDirections.visibility = View.GONE
                binding.layoutBlurRow.visibility = View.VISIBLE
                binding.ivStudioBg.setImageResource(bg.resId)
            }
            is BackgroundStyle.GalleryImage -> {
                binding.layoutGradientDirections.visibility = View.GONE
                binding.layoutBlurRow.visibility = View.VISIBLE
                binding.ivStudioBg.setImageURI(bg.uri)
            }
            is BackgroundStyle.GradientBg -> {
                binding.layoutGradientDirections.visibility = View.VISIBLE
                binding.layoutBlurRow.visibility = View.GONE
                val orientation = when (currentGradientDir) {
                    GradientDirection.VERTICAL -> GradientDrawable.Orientation.TOP_BOTTOM
                    GradientDirection.DIAGONAL -> GradientDrawable.Orientation.TL_BR
                    GradientDirection.HORIZONTAL -> GradientDrawable.Orientation.LEFT_RIGHT
                    GradientDirection.RADIAL -> GradientDrawable.Orientation.TOP_BOTTOM
                }
                val gd = GradientDrawable(orientation, bg.colors)
                if (currentGradientDir == GradientDirection.RADIAL) {
                    gd.gradientType = GradientDrawable.RADIAL_GRADIENT
                    gd.gradientRadius = 800f
                }
                binding.ivStudioBg.setImageDrawable(gd)
            }
            is BackgroundStyle.SolidColorBg -> {
                binding.layoutGradientDirections.visibility = View.GONE
                binding.layoutBlurRow.visibility = View.GONE
                binding.ivStudioBg.setImageDrawable(null)
                binding.ivStudioBg.setBackgroundColor(bg.color)
            }
        }
        applyBlur(currentBlurRadius)
    }

    private fun applyBlur(radius: Int) {
        currentBlurRadius = radius
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (radius > 0) {
                val blurPx = (radius * 1.0f).coerceAtLeast(1f)
                val blurEffect = RenderEffect.createBlurEffect(
                    blurPx,
                    blurPx,
                    Shader.TileMode.CLAMP
                )
                binding.ivStudioBg.setRenderEffect(blurEffect)
            } else {
                binding.ivStudioBg.setRenderEffect(null)
            }
        } else {
            // Software Blur Fallback for Android 5 to 11
            if (radius > 0) {
                when (val bg = currentBg) {
                    is BackgroundStyle.ImageBg -> {
                        val drawable = ResourcesCompat.getDrawable(resources, bg.resId, theme)
                        if (drawable != null) {
                            val bmp = StudioBitmapRenderer.drawableToBitmap(drawable, 540, 960)
                            val blurred = StudioBitmapRenderer.blurBitmap(bmp, radius)
                            binding.ivStudioBg.setImageBitmap(blurred)
                        }
                    }
                    is BackgroundStyle.GalleryImage -> {
                        try {
                            contentResolver.openInputStream(bg.uri)?.use { stream ->
                                val src = BitmapFactory.decodeStream(stream)
                                if (src != null) {
                                    val blurred = StudioBitmapRenderer.blurBitmap(src, radius)
                                    binding.ivStudioBg.setImageBitmap(blurred)
                                }
                            }
                        } catch (_: Exception) {}
                    }
                    else -> {}
                }
            } else {
                // Restore original unblurred backdrop
                when (val bg = currentBg) {
                    is BackgroundStyle.ImageBg -> binding.ivStudioBg.setImageResource(bg.resId)
                    is BackgroundStyle.GalleryImage -> binding.ivStudioBg.setImageURI(bg.uri)
                    else -> {}
                }
            }
        }
    }

    private fun setupTypographyPanel() {
        val fonts = DesignStudio.injectedFonts.ifEmpty {
            StudioFont.defaultFontCatalog
        }

        val initialFont = fonts.first()
        currentFontRes = initialFont.fontResId
        applyFont(initialFont)

        val adapter = StudioFontAdapter(fonts) { selected ->
            currentFontRes = selected.fontResId
            applyFont(selected)
        }
        binding.rvFonts.adapter = adapter

        binding.sliderFontSize.value = currentFontSizeSp
        binding.tvFontSizeLabel.text = getString(R.string.ds_font_size_format, currentFontSizeSp.toInt())
        binding.sliderFontSize.addOnChangeListener { _, value, _ ->
            currentFontSizeSp = value
            binding.tvFontSizeLabel.text = getString(R.string.ds_font_size_format, value.toInt())
            binding.tvQuoteText.textSize = value
        }

        binding.sliderLineSpacing.value = currentLineSpacing
        binding.tvLineSpacingLabel.text = getString(R.string.ds_line_height_format, currentLineSpacing)
        binding.tvQuoteText.setLineSpacing(0f, currentLineSpacing)
        binding.sliderLineSpacing.addOnChangeListener { _, value, _ ->
            currentLineSpacing = value
            binding.tvLineSpacingLabel.text = getString(R.string.ds_line_height_format, value)
            binding.tvQuoteText.setLineSpacing(0f, currentLineSpacing)
        }

        binding.chipShadowToggle.isChecked = isTextShadowEnabled
        applyShadow(isTextShadowEnabled)
        binding.chipShadowToggle.setOnCheckedChangeListener { _, isChecked ->
            isTextShadowEnabled = isChecked
            applyShadow(isChecked)
        }

        binding.chipGroupAlign.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                binding.chipAlignLeft.id -> {
                    currentAlignment = Layout.Alignment.ALIGN_NORMAL
                    binding.tvQuoteText.gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    binding.tvAuthorSignature.gravity = Gravity.START
                }
                binding.chipAlignCenter.id -> {
                    currentAlignment = Layout.Alignment.ALIGN_CENTER
                    binding.tvQuoteText.gravity = Gravity.CENTER
                    binding.tvAuthorSignature.gravity = Gravity.CENTER
                }
                binding.chipAlignRight.id -> {
                    currentAlignment = Layout.Alignment.ALIGN_OPPOSITE
                    binding.tvQuoteText.gravity = Gravity.END or Gravity.CENTER_VERTICAL
                    binding.tvAuthorSignature.gravity = Gravity.END
                }
            }
        }
    }

    private fun applyFont(font: StudioFont) {
        val tf: Typeface? = if (font.fontResId != 0) {
            try {
                ResourcesCompat.getFont(this, font.fontResId)
            } catch (_: Exception) {
                Typeface.DEFAULT
            }
        } else {
            when (font.id) {
                "default_serif" -> Typeface.SERIF
                "default_mono" -> Typeface.MONOSPACE
                "default_casual" -> Typeface.create("casual", Typeface.NORMAL)
                "default_cursive" -> Typeface.create("cursive", Typeface.NORMAL)
                else -> Typeface.SANS_SERIF
            }
        }
        binding.tvQuoteText.typeface = tf
        binding.tvAuthorSignature.typeface = tf
        binding.tvCategoryBadge.typeface = tf
    }

    private fun applyShadow(enabled: Boolean) {
        if (enabled) {
            binding.tvQuoteText.setShadowLayer(14f, 2f, 5f, "#E6000000".toColorInt())
            binding.tvAuthorSignature.setShadowLayer(10f, 1f, 4f, "#CC000000".toColorInt())
        } else {
            binding.tvQuoteText.setShadowLayer(0f, 0f, 0f, 0)
            binding.tvAuthorSignature.setShadowLayer(0f, 0f, 0f, 0)
        }
    }

    private fun setupFxPanel() {
        binding.sliderBlur.addOnChangeListener { _, value, _ ->
            currentBlurRadius = value.toInt()
            binding.tvBlurLabel.text = getString(R.string.ds_blur_format, value.toInt())
            applyBlur(currentBlurRadius)
        }

        binding.sliderDim.addOnChangeListener { _, value, _ ->
            currentDimAlpha = value / 100f
            binding.tvDimLabel.text = getString(R.string.ds_dim_format, value.toInt())
            val dimColor = Color.argb((currentDimAlpha * 255).toInt(), 0, 0, 0)
            binding.viewDimOverlay.setBackgroundColor(dimColor)
        }

        binding.sliderVignette.addOnChangeListener { _, value, _ ->
            currentVignetteAlpha = value / 100f
            binding.tvVignetteLabel.text = getString(R.string.ds_vignette_format, value.toInt())
            binding.vignetteOverlayView.vignetteAlpha = currentVignetteAlpha
        }

        val filters = FilterEffect.entries
        val adapter = StudioFilterAdapter(filters) { selected ->
            currentFilter = selected
            binding.viewFilterTint.setBackgroundColor(selected.tintColorArgb)
        }
        binding.rvFilters.adapter = adapter
    }

    private fun setupFramesPanel() {
        val frames = FrameStyle.entries
        val adapter = StudioFrameAdapter(frames) { selected ->
            currentFrame = selected
            binding.frameOverlayView.frameStyle = selected
        }
        binding.rvFrames.adapter = adapter

        binding.chipCategoryTagToggle.setOnCheckedChangeListener { _, isChecked ->
            isCategoryVisible = isChecked
            binding.tvCategoryBadge.visibility = if (isChecked && categoryName.isNotBlank()) View.VISIBLE else View.GONE
        }

        binding.chipWatermarkToggle.isChecked = isWatermarkVisible
        binding.chipWatermarkToggle.setOnClickListener {
            onWatermarkToggleClicked()
        }

        binding.layoutWatermark.setOnClickListener {
            onWatermarkToggleClicked()
        }
    }

    private fun onWatermarkToggleClicked() {
        if (isWatermarkUnlocked) {
            isWatermarkVisible = !isWatermarkVisible
            binding.chipWatermarkToggle.isChecked = isWatermarkVisible
            binding.layoutWatermark.visibility = if (isWatermarkVisible) View.VISIBLE else View.GONE
        } else {
            binding.chipWatermarkToggle.isChecked = true
            val unlockHook = DesignStudio.onUnlockWatermarkRequested
            if (unlockHook != null) {
                unlockHook(this) {
                    isWatermarkUnlocked = true
                    isWatermarkVisible = false
                    binding.chipWatermarkToggle.isChecked = false
                    binding.layoutWatermark.visibility = View.GONE
                    Toast.makeText(this, "Watermark removed.", Toast.LENGTH_SHORT).show()
                }
            } else {
                isWatermarkUnlocked = true
                isWatermarkVisible = false
                binding.chipWatermarkToggle.isChecked = false
                binding.layoutWatermark.visibility = View.GONE
            }
        }
    }

    private fun setupPalettePanel() {
        val colors = StudioPalette.defaultColorPalette
        val adapter = StudioColorAdapter(colors) { selected ->
            currentTextColor = selected.color
            binding.tvQuoteText.setTextColor(selected.color)
            binding.tvAuthorSignature.setTextColor(selected.color)
        }
        binding.rvColors.adapter = adapter
    }

    private fun updateCardUi() {
        binding.tvQuoteText.text = quoteText
        binding.tvQuoteText.textSize = currentFontSizeSp

        if (authorName.isNotBlank()) {
            binding.tvAuthorSignature.text = getString(R.string.ds_author_signature_format, authorName)
            binding.tvAuthorSignature.visibility = View.VISIBLE
        } else {
            binding.tvAuthorSignature.visibility = View.GONE
        }

        if (categoryName.isNotBlank() && isCategoryVisible) {
            binding.tvCategoryBadge.text = categoryName
            binding.tvCategoryBadge.visibility = View.VISIBLE
        } else {
            binding.tvCategoryBadge.visibility = View.GONE
        }

        binding.tvWatermark.text = watermarkText
        binding.layoutWatermark.visibility = if (isWatermarkVisible) View.VISIBLE else View.GONE
    }

    private fun showEditTextDialog() {
        val dialogBinding = DialogStudioEditTextBinding.inflate(layoutInflater)
        dialogBinding.etQuote.setText(quoteText)
        dialogBinding.etAuthor.setText(authorName)
        dialogBinding.etCategory.setText(categoryName)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Studio Text")
            .setView(dialogBinding.root)
            .setPositiveButton("Apply") { _, _ ->
                val newQuote = dialogBinding.etQuote.text?.toString().orEmpty().trim()
                val newAuthor = dialogBinding.etAuthor.text?.toString().orEmpty().trim()
                val newCat = dialogBinding.etCategory.text?.toString().orEmpty().trim()

                if (newQuote.isNotBlank()) {
                    quoteText = newQuote.replace(Regex("[\\r\\n]{2,}"), "\n").trim()
                    authorName = newAuthor
                    categoryName = newCat
                    updateCardUi()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSetWallpaperDialog() {
        if (currentRatio != CardRatio.WALLPAPER) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Optimal Wallpaper Format")
                .setMessage("Your current design is in '${currentRatio.label}'. Modern smartphone screens use '9:20 Wallpaper' to fit your screen perfectly without stretching or cropping.")
                .setPositiveButton("Switch to 9:20 & Apply") { _, _ ->
                    applyRatio(CardRatio.WALLPAPER)
                    binding.chipRatio920.isChecked = true
                    showScreenTargetDialog(CardRatio.WALLPAPER)
                }
                .setNeutralButton("Apply Current (${currentRatio.label})") { _, _ ->
                    showScreenTargetDialog(currentRatio)
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            showScreenTargetDialog(CardRatio.WALLPAPER)
        }
    }

    private fun showScreenTargetDialog(ratioToRender: CardRatio) {
        val options = arrayOf("Home Screen", "Lock Screen", "Both (Home & Lock)")
        MaterialAlertDialogBuilder(this)
            .setTitle("Set as Wallpaper")
            .setItems(options) { _, which ->
                val target = when (which) {
                    0 -> WallpaperTarget.HOME_SCREEN
                    1 -> WallpaperTarget.LOCK_SCREEN
                    else -> WallpaperTarget.BOTH
                }
                applyWallpaperAsync(target, ratioToRender)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun applyWallpaperAsync(target: WallpaperTarget, ratioToRender: CardRatio = currentRatio) {
        Toast.makeText(this, "Applying wallpaper...", Toast.LENGTH_SHORT).show()
        Thread {
            val bitmap = renderCustomRatioBitmap(ratioToRender)
            val success = StudioBitmapRenderer.setAsWallpaper(this, bitmap, target)
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    if (success) {
                        Toast.makeText(this, "Wallpaper applied to ${target.label}!", Toast.LENGTH_SHORT).show()
                        DesignStudio.onExportFinished?.invoke(null, false)
                    } else {
                        Toast.makeText(this, "Failed to apply wallpaper.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            DesignStudio.clearSessionCallbacks()
        }
    }

    private fun renderCurrentBitmap() = renderCustomRatioBitmap(currentRatio)

    private fun renderCustomRatioBitmap(ratioToRender: CardRatio) = StudioBitmapRenderer.renderCardBitmap(
        context = this,
        quote = quoteText,
        category = categoryName,
        author = if (authorName.isNotBlank()) "— $authorName" else "",
        watermarkText = watermarkText,
        bg = if (currentBg is BackgroundStyle.GradientBg) {
            (currentBg as BackgroundStyle.GradientBg).copy(direction = currentGradientDir)
        } else {
            currentBg
        },
        fontResId = currentFontRes,
        fontSizeSp = currentFontSizeSp,
        lineSpacingMultiplier = currentLineSpacing,
        letterSpacing = currentLetterSpacing,
        casing = currentCasing,
        textColor = currentTextColor,
        dimAlpha = currentDimAlpha,
        vignetteAlpha = currentVignetteAlpha,
        blurRadius = currentBlurRadius,
        filter = currentFilter,
        frameStyle = currentFrame,
        alignment = currentAlignment,
        ratio = ratioToRender,
        showCategoryBadge = isCategoryVisible,
        showWatermark = isWatermarkVisible,
        enableTextShadow = isTextShadowEnabled
    )
}
