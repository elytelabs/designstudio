# DesignStudio 🎨✨

[![JitPack](https://jitpack.io/v/elytelabs/designstudio.svg)](https://jitpack.io/#elytelabs/designstudio)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![API](https://img.shields.io/badge/API-25%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=25)

**DesignStudio** is an all-in-one, modern Android creative card design and typography suite. It unifies high-end quote/poetry canvas creation, bottom-sheet typography customizers, and wallpaper selection into a single, cohesive, zero-dependency library.

DesignStudio replaces and merges **DialogHub** and **StudioHub** into a clean, modern architecture built for Android 15+ edge-to-edge experiences.

---

## ✨ Features

- 🖼️ **Full-Screen Canvas Studio (`StudioActivity`)**:
  - **4 Aspect Ratios**: Square (1:1), Portrait (3:4), Story/Reels (9:16), Wallpaper (Phone Fullscreen).
  - **1080p High-Resolution Export**: High-fidelity proportional bitmap renderer with export directly to Android MediaStore gallery or external share intent.
  - **1-Tap Wallpaper Setter**: Set home screen, lock screen, or both directly using `WallpaperManager`.
  - **7 Literary Frames**: Classic border, floral corners, double hairline, vintage bracket, polaroid, clean modern, and minimalist oval.
  - **8 Visual FX Filters**: Warm vintage, cool cinematic, noir monochrome, golden hour, moody desat, dramatic vignette, and dreamy soft.
  - **Interactive Canvas**: Live font sizing, line spacing, alignment, shadow, and watermark toggling.

- ✍️ **In-Place Text Studio BottomSheet (`TextStudioBottomSheet`)**:
  - Modal bottom sheet for typography editing with live preview callbacks and real-time host background preview (`setBackgroundRes`, `setBackgroundColor`, `setBackgroundDrawable`).
  - 4 Canonical Tabs: **Font**, **Color**, **Format**, **Effects** (supports full studio or single-tab picker mode via `setTabs(...)`).
  - Automatic DayNight theming that inherits your app's theme accent (`?attr/colorPrimary` / `?attr/colorAccent`) with luminance-adaptive label contrast, or optional custom `.setAccentColor(...)`.
  - Curated color palettes with category chips (*Motivational Bold, Aesthetic Neon, Sufi Calm, Soft Pastel, Melancholy Dark, Vintage Earthy*).
  - Advanced effects: text outline stroke, shadow radius/color, and ribbon background highlight with custom corner radius.

- 🌄 **Image & Wallpaper Picker BottomSheet (`ImagePickerBottomSheet`)**:
  - Bounded modal bottom sheet grid picker for curated wallpapers, solid colors, and device photo gallery.

- 💎 **Monetization & VIP Pass Engine**:
  - **`TimedPassManager`**: 12-hour VIP pass manager persisted via `SharedPreferences`.
  - **`UsageQuotaManager`**: Daily free edit quota tracking with midnight reset and bonus reward ad extensions.
  - **`DefaultItemLockProvider`**: Fine-grained locking for fonts, backgrounds, colors, feature tabs, frames, filters, and watermarks.

- 🚀 **100% Self-Contained**:
  - Zero proprietary external dependencies. No legacy or deprecated bridges. Pure AndroidX + Material 3.

---

## 📦 Installation

### 1. Add JitPack repository
In your root `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 2. Add dependency
In your app's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.elytelabs:designstudio:1.0.0")
}
```

---

## 🚀 Quick Start

### 1. Launch Full-Screen Studio Canvas

```kotlin
// In your Activity
DesignStudio.openStudio(this) {
    quoteText = "The only true wisdom is in knowing you know nothing."
    author = "Socrates"
    category = "Philosophy"
    watermarkText = "DesignStudio By Elyte Labs"

    // Pass your app's fonts & wallpapers (library ships zero bundled binary assets)
    fonts = StudioFont.defaultFontCatalog + listOf(
        StudioFont("poppins", "Poppins", fontResId = R.font.font_poppins)
    )
    wallpapers = listOf(R.drawable.wallpaper_1, R.drawable.wallpaper_2)

    // Optional: Pass monetization provider
    lockProvider = myItemLockProvider

    // Optional: Callbacks
    onExportFinished = { uri, isShare ->
        Toast.makeText(this@MainActivity, "Card exported: $uri", Toast.LENGTH_SHORT).show()
    }
}
```

### 2. Launch In-Place Text Studio BottomSheet

```kotlin
TextStudioBottomSheet.Builder(this)
    .setConfig(currentTypographyConfig)
    .setPreviewText("Sample Quote / نمونہ کلام")
    .setFonts(listOf(0, R.font.font_poppins, R.font.font_playfair)) // 0 = system default
    .setBackgroundColor(currentBgColor) // Or setBackgroundRes(...) / setBackgroundDrawable(...)
    // Optional: .setTabs(StudioTab.FONT) for single-tab picker mode
    // Optional: .setAccentColor("#0D9488".toColorInt()) (omit to inherit app theme accent)
    .setLockProvider(lockProvider)
    .setOnLockedItemClicked { lockedItem, unlock ->
        // Show reward ad / VIP prompt, then invoke unlock()
    }
    .setOnTypographyApplied { newConfig ->
        currentTypographyConfig = newConfig
        newConfig.applyTo(myTextView)
    }
    .setOnLivePreviewListener { liveConfig ->
        liveConfig.applyTo(myTextView)
    }
    .show()
```

### 3. Launch Wallpaper & Background Picker

```kotlin
ImagePickerBottomSheet.Builder(this)
    .setBackgrounds(listOf(R.drawable.wallpaper_1, R.drawable.wallpaper_2)) // Pass your app's wallpapers
    .setSelectedBackground(currentBgResId)
    .setSelectedColor(currentBgColor)
    .setLockProvider(lockProvider)
    .setOnLockedItemClicked { lockedItem, unlock ->
        // Handle locked wallpaper / color
    }
    .setEnableGalleryPick(true) {
        galleryLauncher.launch("image/*") // Optional: device photo picker
    }
    .setOnImageSelected { resId ->
        myCardView.setImageResource(resId)
    }
    .setOnColorSelected { colorInt ->
        myCardView.setBackgroundColor(colorInt)
    }
    .show()
```

---

## 💎 Monetization Setup

### 12-Hour VIP Timed Pass

```kotlin
val passManager = TimedPassManager(context)

// Check if VIP pass is active
if (passManager.isPassActive()) {
    val remaining = passManager.getRemainingFormatted() // e.g. "11h 45m"
}

// Grant 12 hours VIP pass after rewarded ad
passManager.grantTimedPassHours(12)

// Revoke pass
passManager.revokePass()
```

### Locking Specific Items

```kotlin
val lockProvider = DefaultItemLockProvider(passManager)

// Lock specific premium fonts
lockProvider.lockFonts(R.font.nastaliq_special, R.font.royal_serif)

// Lock specific tabs
lockProvider.lockTab(StudioTab.EFFECTS)

// Attach to DesignStudio
DesignStudio.setLockProvider(lockProvider)
```

---

## 📋 Permissions & FileProvider

DesignStudio declares the wallpaper permission and its FileProvider in its AAR manifest automatically:

```xml
<uses-permission android:name="android.permission.SET_WALLPAPER" />
```

Provider authority: `${applicationId}.designstudio.fileprovider`

---

## 📄 License

```text
Copyright 2026 Elyte Labs

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
