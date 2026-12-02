package com.elytelabs.designstudio.sample

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.elytelabs.designstudio.DesignStudio
import com.elytelabs.designstudio.core.*
import com.elytelabs.designstudio.dialogs.ImagePickerBottomSheet
import com.elytelabs.designstudio.dialogs.TextStudioBottomSheet
import com.elytelabs.designstudio.monetization.DefaultItemLockProvider
import com.elytelabs.designstudio.monetization.LockableItem
import com.elytelabs.designstudio.monetization.TimedPassManager
import com.elytelabs.designstudio.monetization.UsageQuotaManager
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.core.graphics.toColorInt
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import com.elytelabs.designstudio.sample.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.elytelabs.designstudio.R as StudioR

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            currentBackground = BackgroundStyle.GalleryImage(uri)
            applyPreviewState()
            Toast.makeText(this, "Gallery photo applied!", Toast.LENGTH_SHORT).show()
        }
    }

    // Current in-place text typography state
    private var currentTypography = TypographyConfig(
        textSizeSp = 22f,
        textColor = Color.WHITE,
        alignment = TextAlignment.CENTER
    )

    // Current card background
    private var currentBackground: BackgroundStyle = BackgroundStyle.SolidColorBg("#1E293B".toColorInt())

    // Demo sample assets kept exclusively in demo app
    private val customDemoFonts = listOf(
        StudioFont("righteous", "Righteous", fontResId = R.font.righteous),
        StudioFont("salsa", "Salsa", fontResId = R.font.salsa),
        StudioFont("schoolbell", "Schoolbell", fontResId = R.font.schoolbell),
        StudioFont("sofadi_one", "Sofadi One", fontResId = R.font.sofadi_one)
    )

    // Combined catalog demonstrating both system default typefaces and custom TTF fonts
    private val allDemoStudioFonts = StudioFont.defaultFontCatalog + customDemoFonts
    private val allDemoFontResIds = listOf(0, R.font.righteous, R.font.salsa, R.font.schoolbell, R.font.sofadi_one)

    private val sampleWallpapers = listOf(
        R.drawable.bg11,
        R.drawable.bg22,
        R.drawable.bg23,
        R.drawable.bg25,
        R.drawable.bg5
    )

    // Monetization managers
    private lateinit var timedPassManager: TimedPassManager
    private lateinit var usageQuotaManager: UsageQuotaManager
    private lateinit var lockProvider: DefaultItemLockProvider

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDarkModeToggle()
        setupMonetization()
        setupListeners()
        updateMonetizationStatus()
        applyPreviewState()
    }

    private fun setupDarkModeToggle() {
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        binding.btnToggleDarkMode.text = if (isNight) "Light Mode" else "Dark Mode"
        binding.btnToggleDarkMode.setIconResource(if (isNight) StudioR.drawable.ic_theme else StudioR.drawable.ic_contrast_toggle)

        binding.btnToggleDarkMode.setOnClickListener {
            val currentNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val targetMode = if (currentNight) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
            AppCompatDelegate.setDefaultNightMode(targetMode)
        }
    }

    private fun setupMonetization() {
        timedPassManager = TimedPassManager(this)
        usageQuotaManager = UsageQuotaManager(this)
        lockProvider = DefaultItemLockProvider(timedPassManager).apply {
            lockFonts(R.font.sofadi_one)
            lockBackgrounds(R.drawable.bg25)
            lockTabs(StudioTab.EFFECTS)
        }
    }

    private fun handleLockedItemClick(item: LockableItem, onUnlocked: () -> Unit) {
        val label = when (item) {
            is LockableItem.Font -> "this premium font"
            is LockableItem.Background -> "this premium wallpaper"
            is LockableItem.Color -> "this premium color"
            is LockableItem.StudioFeatureTab -> "the ${item.tab.name.lowercase()} tab"
            is LockableItem.Frame -> "this frame style"
            is LockableItem.Watermark -> "watermark removal"
            is LockableItem.Filter -> "this mood filter"
            LockableItem.GalleryPicker -> "gallery photo picking"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("PRO Feature Locked")
            .setMessage("Activate a free 12-hour VIP Pass to unlock $label.")
            .setPositiveButton("Unlock (12h VIP)") { _, _ ->
                timedPassManager.grantTimedPassHours(12)
                updateMonetizationStatus()
                onUnlocked()
                Toast.makeText(this, "12-Hour VIP Pass Activated!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupListeners() {
        // 1. Fullscreen Studio Canvas
        binding.btnOpenStudio.setOnClickListener {
            val passActive = timedPassManager.isPassActive()
            if (!passActive && usageQuotaManager.getRemainingEdits() <= 0) {
                Toast.makeText(this, "Daily quota reached. Grant VIP pass to continue.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (!passActive) {
                usageQuotaManager.consumeEdit()
                updateMonetizationStatus()
            }

            DesignStudio.openStudio(this) {
                quoteText = binding.tvPreviewQuote.text.toString()
                author = binding.tvPreviewAuthor.text.toString().removePrefix("— ")
                watermarkText = "DesignStudio Sample"
                lockProvider = this@MainActivity.lockProvider
                wallpapers = sampleWallpapers
                fonts = allDemoStudioFonts
                onExportFinished = { uri, isShare ->
                    val action = if (isShare) "shared" else "saved"
                    Toast.makeText(this@MainActivity, "Card $action successfully! URI: $uri", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 2. In-Place Text Studio BottomSheet
        binding.btnOpenTextStudio.setOnClickListener {
            openTextStudio()
        }

        // 3. Image & Wallpaper Picker BottomSheet
        binding.btnOpenImagePicker.setOnClickListener {
            val currentBgRes = (currentBackground as? BackgroundStyle.ImageBg)?.resId
            val currentColor = (currentBackground as? BackgroundStyle.SolidColorBg)?.color
                ?: "#1E293B".toColorInt()
            ImagePickerBottomSheet.Builder(this)
                .setBackgrounds(sampleWallpapers)
                .setSelectedBackground(currentBgRes)
                .setSelectedColor(currentColor)
                .setLockProvider(lockProvider)
                .setOnLockedItemClicked { item, unlock -> handleLockedItemClick(item, unlock) }
                .setEnableGalleryPick(true) {
                    galleryLauncher.launch("image/*")
                }
                .setOnImageSelected { resId ->
                    currentBackground = BackgroundStyle.ImageBg(resId)
                    applyPreviewState()
                }
                .setOnColorSelected { color ->
                    currentBackground = BackgroundStyle.SolidColorBg(color)
                    applyPreviewState()
                }
                .show()
        }

        // 3b. Single-Tab Picker & Preset Demos
        binding.btnFontOnlyPicker.setOnClickListener {
            openTextStudio(tabs = setOf(StudioTab.FONT))
        }
        binding.btnColorOnlyPicker.setOnClickListener {
            openTextStudio(tabs = setOf(StudioTab.COLOR))
        }
        binding.btnEffectsOnlyPicker.setOnClickListener {
            openTextStudio(tabs = setOf(StudioTab.EFFECTS))
        }
        binding.btnCustomAccentStudio.setOnClickListener {
            openTextStudio(
                accentColor = "#0D9488".toColorInt(),
                title = "Teal Branded Studio"
            )
        }
        var isRtlQuote = false
        binding.btnToggleRtlQuote.setOnClickListener {
            isRtlQuote = !isRtlQuote
            if (isRtlQuote) {
                binding.tvPreviewQuote.text = "خودی کو کر بلند اتنا کہ ہر تقدیر سے پہلے\nخدا بندے سے خود پوچھے بتا تیری رضا کیا ہے"
                binding.tvPreviewAuthor.text = "— علامہ اقبال"
                binding.btnToggleRtlQuote.text = "Switch to LTR Quote"
            } else {
                binding.tvPreviewQuote.text = "The only true wisdom is in knowing you know nothing."
                binding.tvPreviewAuthor.text = "— Socrates"
                binding.btnToggleRtlQuote.text = "Switch to RTL Quote"
            }
        }

        // 4. Pass Controls
        binding.btnGrantPass.setOnClickListener {
            timedPassManager.grantTimedPassHours(12)
            updateMonetizationStatus()
            Toast.makeText(this, "12-Hour VIP Pass Activated!", Toast.LENGTH_SHORT).show()
        }

        binding.btnRevokePass.setOnClickListener {
            timedPassManager.revokePass()
            updateMonetizationStatus()
            Toast.makeText(this, "VIP Pass Revoked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openTextStudio(
        tabs: Set<StudioTab> = StudioTab.DEFAULT,
        accentColor: Int? = null,
        title: String? = null
    ) {
        val builder = TextStudioBottomSheet.Builder(this)
            .setConfig(currentTypography)
            .setPreviewText(binding.tvPreviewQuote.text.toString())
            .setFonts(allDemoFontResIds)
            .setTabs(tabs)
            .setLockProvider(lockProvider)
            .setOnLockedItemClicked { item, unlock -> handleLockedItemClick(item, unlock) }
            .setOnTypographyApplied { newConfig ->
                currentTypography = newConfig
                applyPreviewState()
                Toast.makeText(this@MainActivity, "Typography applied", Toast.LENGTH_SHORT).show()
            }
            .setOnLivePreviewListener { liveConfig ->
                currentTypography = liveConfig
                applyPreviewState()
            }

        accentColor?.let { builder.setAccentColor(it) }
        title?.let { builder.setTitle(it) }

        when (val bg = currentBackground) {
            is BackgroundStyle.ImageBg -> builder.setBackgroundRes(bg.resId)
            is BackgroundStyle.SolidColorBg -> builder.setBackgroundColor(bg.color)
            is BackgroundStyle.GalleryImage -> {
                try {
                    contentResolver.openInputStream(bg.uri)?.use { stream ->
                        val drawable = android.graphics.drawable.Drawable.createFromStream(stream, bg.uri.toString())
                        builder.setBackgroundDrawable(drawable)
                    }
                } catch (_: Exception) {}
            }
            else -> {}
        }
        builder.show()
    }

    private fun updateMonetizationStatus() {
        val isActive = timedPassManager.isPassActive()
        val remaining = timedPassManager.getRemainingFormatted()
        binding.tvPassStatus.text = if (isActive) {
            "VIP Timed Pass: Active ($remaining remaining)"
        } else {
            "VIP Timed Pass: Inactive"
        }

        val remainingQuota = usageQuotaManager.getRemainingEdits()
        binding.tvQuotaStatus.text = "Free Daily Quota: $remainingQuota/${UsageQuotaManager.DEFAULT_DAILY_FREE_EDITS} remaining"
    }

    private fun applyPreviewState() {
        // Apply typography
        currentTypography.applyTo(binding.tvPreviewQuote)

        // Apply background
        when (val bg = currentBackground) {
            is BackgroundStyle.SolidColorBg -> {
                binding.ivCardBg.visibility = View.GONE
                binding.flCardBackground.setBackgroundColor(bg.color)
            }
            is BackgroundStyle.GradientBg -> {
                binding.ivCardBg.visibility = View.GONE
                val drawable = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    bg.colors
                )
                binding.flCardBackground.background = drawable
            }
            is BackgroundStyle.ImageBg -> {
                binding.ivCardBg.visibility = View.VISIBLE
                binding.ivCardBg.setImageResource(bg.resId)
            }
            is BackgroundStyle.GalleryImage -> {
                binding.ivCardBg.visibility = View.VISIBLE
                binding.ivCardBg.setImageURI(bg.uri)
            }
        }
    }
}
