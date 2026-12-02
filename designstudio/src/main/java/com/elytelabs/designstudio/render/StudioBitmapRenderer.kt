package com.elytelabs.designstudio.render

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.elytelabs.designstudio.core.*
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.max
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withSave
import androidx.core.graphics.scale

/**
 * High-Resolution 1080p Canvas Bitmap Renderer Engine for DesignStudio.
 * Renders proportional frames, watermarks, typography, and visual effects
 * matching exact preview pixel aspect ratios.
 */
object StudioBitmapRenderer {

    fun drawableToBitmap(drawable: Drawable, targetWidth: Int = 1080, targetHeight: Int = 1920): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else targetWidth
        val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else targetHeight
        val bitmap = createBitmap(w, h)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, w, h)
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * Renders a 1080p high-resolution bitmap with exact card preview matching.
     */
    fun renderCardBitmap(
        context: Context,
        quote: String,
        category: String = "",
        author: String = "",
        watermarkText: String = "",
        bg: BackgroundStyle,
        fontResId: Int = 0,
        fontSizeSp: Float = 24f,
        lineSpacingMultiplier: Float = 1.22f,
        letterSpacing: Float = 0.0f,
        casing: TextCasing = TextCasing.NORMAL,
        textColor: Int = Color.WHITE,
        dimAlpha: Float = 0.4f,
        vignetteAlpha: Float = 0.0f,
        blurRadius: Int = 0,
        filter: FilterEffect = FilterEffect.NONE,
        frameStyle: FrameStyle = FrameStyle.NONE,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_CENTER,
        ratio: CardRatio = CardRatio.PORTRAIT,
        showCategoryBadge: Boolean = true,
        showWatermark: Boolean = true,
        enableTextShadow: Boolean = true
    ): Bitmap {
        val width = ratio.targetWidth
        val height = ratio.targetHeight

        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)

        // 1. Draw Background
        when (bg) {
            is BackgroundStyle.ImageBg -> {
                val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
                var srcBmp: Bitmap? = BitmapFactory.decodeResource(context.resources, bg.resId, opts)
                if (srcBmp == null) {
                    val drawable = ResourcesCompat.getDrawable(context.resources, bg.resId, context.theme)
                    if (drawable != null) {
                        srcBmp = drawableToBitmap(drawable, width, height)
                    }
                }
                if (srcBmp != null) {
                    if (blurRadius > 0) {
                        srcBmp = blurBitmap(srcBmp, blurRadius)
                    }
                    val srcRect = Rect(0, 0, srcBmp.width, srcBmp.height)
                    val dstRect = Rect(0, 0, width, height)
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    canvas.drawBitmap(srcBmp, srcRect, dstRect, paint)
                } else {
                    canvas.drawColor(Color.DKGRAY)
                }
            }
            is BackgroundStyle.GalleryImage -> {
                try {
                    context.contentResolver.openInputStream(bg.uri)?.use { stream ->
                        var srcBmp = BitmapFactory.decodeStream(stream)
                        if (srcBmp != null) {
                            if (blurRadius > 0) {
                                srcBmp = blurBitmap(srcBmp, blurRadius)
                            }
                            val srcRect = Rect(0, 0, srcBmp.width, srcBmp.height)
                            val dstRect = Rect(0, 0, width, height)
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                            canvas.drawBitmap(srcBmp, srcRect, dstRect, paint)
                        }
                    }
                } catch (_: Exception) {
                    canvas.drawColor(Color.DKGRAY)
                }
            }
            is BackgroundStyle.GradientBg -> {
                val shader = when (bg.direction) {
                    GradientDirection.VERTICAL -> LinearGradient(
                        0f, 0f, 0f, height.toFloat(),
                        bg.colors, null, Shader.TileMode.CLAMP
                    )
                    GradientDirection.HORIZONTAL -> LinearGradient(
                        0f, 0f, width.toFloat(), 0f,
                        bg.colors, null, Shader.TileMode.CLAMP
                    )
                    GradientDirection.DIAGONAL -> LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        bg.colors, null, Shader.TileMode.CLAMP
                    )
                    GradientDirection.RADIAL -> RadialGradient(
                        width / 2f, height / 2f,
                        max(width, height) * 0.75f,
                        bg.colors, null, Shader.TileMode.CLAMP
                    )
                }
                val gradPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradPaint)
            }
            is BackgroundStyle.SolidColorBg -> {
                canvas.drawColor(bg.color)
            }
        }

        // 2. Filter Mood Tint
        if (filter != FilterEffect.NONE) {
            canvas.drawColor(filter.tintColorArgb)
        }

        // 3. Dim Overlay
        if (dimAlpha > 0f) {
            val dimColor = Color.argb((dimAlpha * 255).toInt(), 0, 0, 0)
            canvas.drawColor(dimColor)
        }

        // 4. Radial Vignette Overlay
        if (vignetteAlpha > 0f) {
            val radius = max(width, height) * 0.75f
            val darkColor = Color.argb((vignetteAlpha * 255).toInt(), 0, 0, 0)
            val vignetteShader = RadialGradient(
                width / 2f,
                height / 2f,
                radius,
                intArrayOf(0x00000000, darkColor),
                floatArrayOf(0.35f, 1.0f),
                Shader.TileMode.CLAMP
            )
            val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = vignetteShader }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vPaint)
        }

        // 5. Decorative Border / Frame
        val inset = 55f
        when (frameStyle) {
            FrameStyle.MINIMAL_BORDER -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(190, 255, 255, 255)
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                val rectF = RectF(inset, inset, width - inset, height - inset)
                canvas.drawRoundRect(rectF, 24f, 24f, framePaint)
            }
            FrameStyle.DOUBLE_LINE -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(190, 255, 255, 255)
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                }
                canvas.drawRect(inset, inset, width - inset, height - inset, framePaint)
                framePaint.strokeWidth = 3f
                val inset2 = inset + 16f
                canvas.drawRect(inset2, inset2, width - inset2, height - inset2, framePaint)
            }
            FrameStyle.ORNATE_CORNERS -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(235, 255, 215, 0) // Gold
                    style = Paint.Style.STROKE
                    strokeWidth = 8f
                }
                val cLen = 100f
                canvas.drawLine(inset, inset, inset + cLen, inset, framePaint)
                canvas.drawLine(inset, inset, inset, inset + cLen, framePaint)
                canvas.drawLine(width - inset, inset, width - inset - cLen, inset, framePaint)
                canvas.drawLine(width - inset, inset, width - inset, inset + cLen, framePaint)
                canvas.drawLine(inset, height - inset, inset + cLen, height - inset, framePaint)
                canvas.drawLine(inset, height - inset, inset, height - inset - cLen, framePaint)
                canvas.drawLine(width - inset, height - inset, width - inset - cLen, height - inset, framePaint)
                canvas.drawLine(width - inset, height - inset, width - inset, height - inset - cLen, framePaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(235, 255, 215, 0)
                    style = Paint.Style.FILL
                }
                val dotR = 7f
                val dotOffset = 12f
                canvas.drawCircle(inset + dotOffset, inset + dotOffset, dotR, dotPaint)
                canvas.drawCircle(width - inset - dotOffset, inset + dotOffset, dotR, dotPaint)
                canvas.drawCircle(inset + dotOffset, height - inset - dotOffset, dotR, dotPaint)
                canvas.drawCircle(width - inset - dotOffset, height - inset - dotOffset, dotR, dotPaint)
            }
            FrameStyle.GOLD_INSET -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(210, 255, 215, 0)
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                val rectF = RectF(inset, inset, width - inset, height - inset)
                canvas.drawRoundRect(rectF, 28f, 28f, framePaint)
            }
            FrameStyle.ROYAL_DIAMOND -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(220, 255, 215, 0)
                    style = Paint.Style.STROKE
                    strokeWidth = 5f
                }
                val dSize = 38f
                canvas.drawLine(inset + dSize, inset, width - inset - dSize, inset, framePaint)
                canvas.drawLine(inset + dSize, height - inset, width - inset - dSize, height - inset, framePaint)
                canvas.drawLine(inset, inset + dSize, inset, height - inset - dSize, framePaint)
                canvas.drawLine(width - inset, inset + dSize, width - inset, height - inset - dSize, framePaint)

                fun drawDiamond(cx: Float, cy: Float) {
                    val path = Path().apply {
                        moveTo(cx, cy - dSize * 0.7f)
                        lineTo(cx + dSize * 0.7f, cy)
                        lineTo(cx, cy + dSize * 0.7f)
                        lineTo(cx - dSize * 0.7f, cy)
                        close()
                    }
                    canvas.drawPath(path, framePaint)
                }
                drawDiamond(inset + dSize * 0.5f, inset + dSize * 0.5f)
                drawDiamond(width - inset - dSize * 0.5f, inset + dSize * 0.5f)
                drawDiamond(inset + dSize * 0.5f, height - inset - dSize * 0.5f)
                drawDiamond(width - inset - dSize * 0.5f, height - inset - dSize * 0.5f)
            }
            FrameStyle.ARCH_FRAME -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(210, 255, 255, 255)
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                val archR = 75f
                val path = Path().apply {
                    moveTo(inset + archR, inset)
                    lineTo(width - inset - archR, inset)
                    quadTo(width - inset, inset, width - inset, inset + archR)
                    lineTo(width - inset, height - inset - archR)
                    quadTo(width - inset, height - inset, width - inset - archR, height - inset)
                    lineTo(inset + archR, height - inset)
                    quadTo(inset, height - inset, inset, height - inset - archR)
                    lineTo(inset, inset + archR)
                    quadTo(inset, inset, inset + archR, inset)
                    close()
                }
                canvas.drawPath(path, framePaint)
            }
            FrameStyle.ORNATE_BRACKETS -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(230, 255, 215, 0) // Gold
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                val cx = width / 2f
                val cyTop = inset + 18f
                val cyBot = height - inset - 18f

                canvas.drawLine(inset + 35f, cyTop, cx - 45f, cyTop, framePaint)
                canvas.drawLine(cx + 45f, cyTop, width - inset - 35f, cyTop, framePaint)

                canvas.drawLine(inset + 35f, cyBot, cx - 45f, cyBot, framePaint)
                canvas.drawLine(cx + 45f, cyBot, width - inset - 35f, cyBot, framePaint)

                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(230, 255, 215, 0)
                    style = Paint.Style.FILL
                }
                val d = 10f
                val topPath = Path().apply {
                    moveTo(cx, cyTop - d)
                    lineTo(cx + d, cyTop)
                    lineTo(cx, cyTop + d)
                    lineTo(cx - d, cyTop)
                    close()
                }
                canvas.drawPath(topPath, fillPaint)

                val botPath = Path().apply {
                    moveTo(cx, cyBot - d)
                    lineTo(cx + d, cyBot)
                    lineTo(cx, cyBot + d)
                    lineTo(cx - d, cyBot)
                    close()
                }
                canvas.drawPath(botPath, fillPaint)
            }
            FrameStyle.NONE -> {}
        }

        // 6. Typography Typeface
        val typeface: Typeface? = if (fontResId != 0) {
            try {
                ResourcesCompat.getFont(context, fontResId)
            } catch (_: Exception) {
                Typeface.DEFAULT
            }
        } else {
            Typeface.DEFAULT
        }

        // 7. Category Badge (Top)
        if (showCategoryBadge && category.isNotBlank()) {
            val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                this.typeface = typeface
                textSize = 34f
                this.textAlign = Paint.Align.CENTER
            }

            val badgeTextWidth = badgeTextPaint.measureText(category)
            val badgePaddingH = 40f
            val badgePaddingV = 16f
            val badgeWidth = badgeTextWidth + (badgePaddingH * 2)
            val badgeHeight = 65f
            val badgeLeft = (width - badgeWidth) / 2f
            val badgeTop = 90f

            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(100, 0, 0, 0)
                style = Paint.Style.FILL
            }
            val badgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(100, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }

            val badgeRect = RectF(badgeLeft, badgeTop, badgeLeft + badgeWidth, badgeTop + badgeHeight)
            canvas.drawRoundRect(badgeRect, 32f, 32f, badgeBgPaint)
            canvas.drawRoundRect(badgeRect, 32f, 32f, badgeStrokePaint)
            canvas.drawText(category, width / 2f, badgeTop + 44f, badgeTextPaint)
        }

        // 8. Main Quote Text (Centered + Offset)
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            this.typeface = typeface
            textSize = fontSizeSp * 2.85f
            this.letterSpacing = letterSpacing
            if (enableTextShadow) {
                setShadowLayer(22f, 4f, 8f, Color.argb(240, 0, 0, 0))
            }
        }

        val paddingH = 120
        val maxTextWidth = (width - (paddingH * 2)).coerceAtLeast(200)

        val formattedQuote = quote.applyCasing(casing)
        val staticLayout = StaticLayout.Builder.obtain(formattedQuote, 0, formattedQuote.length, textPaint, maxTextWidth)
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMultiplier)
            .setIncludePad(false)
            .build()

        val textY = (height - staticLayout.height) / 2f

        canvas.withSave {
            val textX = when (alignment) {
                Layout.Alignment.ALIGN_OPPOSITE -> (width - paddingH - staticLayout.width).toFloat()
                Layout.Alignment.ALIGN_NORMAL -> paddingH.toFloat()
                else -> (width - staticLayout.width) / 2f
            }
            translate(textX, textY)
            staticLayout.draw(this)
        }

        // 9. Author / Signature
        if (author.isNotBlank()) {
            val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                this.typeface = typeface
                textSize = (fontSizeSp * 2.0f).coerceAtLeast(42f)
                this.letterSpacing = letterSpacing
                this.textAlign = when (alignment) {
                    Layout.Alignment.ALIGN_OPPOSITE -> Paint.Align.RIGHT
                    Layout.Alignment.ALIGN_NORMAL -> Paint.Align.LEFT
                    else -> Paint.Align.CENTER
                }
                if (enableTextShadow) {
                    setShadowLayer(16f, 2f, 6f, Color.argb(220, 0, 0, 0))
                }
            }
            val sigX = when (alignment) {
                Layout.Alignment.ALIGN_OPPOSITE -> (width - paddingH).toFloat()
                Layout.Alignment.ALIGN_NORMAL -> paddingH.toFloat()
                else -> width / 2f
            }
            val sigY = textY + staticLayout.height + 95f
            canvas.drawText(author, sigX, sigY.coerceAtMost(height - 140f), sigPaint)
        }

        // 10. Watermark (Bottom)
        if (showWatermark && watermarkText.isNotBlank()) {
            val wmPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(225, 255, 255, 255)
                textSize = 30f
                setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD))
                textAlign = Paint.Align.CENTER
                setShadowLayer(12f, 1f, 3f, Color.argb(220, 0, 0, 0))
            }
            val wmY = height - 65f
            canvas.drawText("❝ $watermarkText", width / 2f, wmY, wmPaint)
        }

        return bitmap
    }

    fun blurBitmap(sentBitmap: Bitmap, radius: Int): Bitmap {
        if (radius <= 0) return sentBitmap
        val w = sentBitmap.width
        val h = sentBitmap.height
        val scale = 0.20f
        val smallW = (w * scale).toInt().coerceAtLeast(1)
        val smallH = (h * scale).toInt().coerceAtLeast(1)
        val scaled = sentBitmap.scale(smallW, smallH)

        val pix = IntArray(smallW * smallH)
        scaled.getPixels(pix, 0, smallW, 0, 0, smallW, smallH)

        val r = (radius * 0.5f).toInt().coerceIn(1, 40)
        val wm = smallW - 1
        val hm = smallH - 1
        val wh = smallW * smallH
        val div = r + r + 1
        val rSum = IntArray(wh)
        val gSum = IntArray(wh)
        val bSum = IntArray(wh)

        // 3 passes of box blur = true Gaussian blur
        repeat(3) {
            var yw = 0
            var yi = 0
            for (y in 0 until smallH) {
                var rval = 0
                var gval = 0
                var bval = 0
                for (i in -r..r) {
                    val p = pix[yi + i.coerceIn(0, wm)]
                    rval += (p shr 16) and 0xff
                    gval += (p shr 8) and 0xff
                    bval += p and 0xff
                }
                for (x in 0 until smallW) {
                    rSum[yi] = rval / div
                    gSum[yi] = gval / div
                    bSum[yi] = bval / div
                    val p1 = pix[yw + (x + r + 1).coerceAtMost(wm)]
                    val p2 = pix[yw + (x - r).coerceAtLeast(0)]
                    rval += ((p1 shr 16) and 0xff) - ((p2 shr 16) and 0xff)
                    gval += ((p1 shr 8) and 0xff) - ((p2 shr 8) and 0xff)
                    bval += (p1 and 0xff) - (p2 and 0xff)
                    yi++
                }
                yw += smallW
            }
            for (x in 0 until smallW) {
                var rval = 0
                var gval = 0
                var bval = 0
                var yip = x
                for (i in -r..r) {
                    val idx = (x + i.coerceIn(0, hm) * smallW)
                    rval += rSum[idx]
                    gval += gSum[idx]
                    bval += bSum[idx]
                }
                for (y in 0 until smallH) {
                    pix[yip] = (0xff000000.toInt()) or ((rval / div) shl 16) or ((gval / div) shl 8) or (bval / div)
                    val p1 = (x + (y + r + 1).coerceAtMost(hm) * smallW)
                    val p2 = (x + (y - r).coerceAtLeast(0) * smallW)
                    rval += rSum[p1] - rSum[p2]
                    gval += gSum[p1] - gSum[p2]
                    bval += bSum[p1] - bSum[p2]
                    yip += smallW
                }
            }
        }
        scaled.setPixels(pix, 0, smallW, 0, 0, smallW, smallH)
        val result = scaled.scale(w, h)
        if (scaled != sentBitmap) scaled.recycle()
        return result
    }

    fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        folderName: String = "DesignStudio",
        title: String = "Studio_${System.currentTimeMillis()}"
    ): Uri? {
        var uri: Uri? = null
        try {
            val cleanFolder = if (folderName.isNotBlank()) {
                folderName.replace(Regex("[^a-zA-Z0-9 _-]"), "").trim().ifEmpty { "DesignStudio" }
            } else {
                "DesignStudio"
            }
            val filename = "${title}.jpg"
            val fos: OutputStream?

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$cleanFolder")
                }
                val resolver = context.contentResolver
                uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                fos = uri?.let { resolver.openOutputStream(it) }
            } else {
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString() + "/$cleanFolder"
                val file = File(imagesDir)
                if (!file.exists()) file.mkdirs()
                val image = File(imagesDir, filename)
                fos = FileOutputStream(image)
                uri = Uri.fromFile(image)
            }

            fos?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
            }
            showToast(context, "Saved in HD to Gallery ($cleanFolder).")
        } catch (e: Exception) {
            showToast(context, "Failed to save: ${e.message}")
        }
        return uri
    }

    private fun showToast(context: Context, message: String) {
        val appContext = context.applicationContext
        if (Looper.myLooper() == Looper.getMainLooper()) {
            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
        } else {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        quote: String,
        watermarkText: String = "",
        showWatermark: Boolean = true
    ) {
        try {
            val cachePath = File(context.cacheDir, "studio_images")
            cachePath.mkdirs()
            val file = File(cachePath, "share_${System.currentTimeMillis()}.jpg")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
            stream.close()

            val authority = "${context.packageName}.designstudio.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, file)

            val playStoreLink = "https://play.google.com/store/apps/details?id=${context.packageName}"
            val shareCaption = buildString {
                append(quote)
                if (showWatermark && watermarkText.isNotBlank()) {
                    append("\n\n— ").append(watermarkText)
                }
                append("\n\nDownload App:\n").append(playStoreLink)
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, shareCaption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val launchChooser = {
                context.startActivity(Intent.createChooser(shareIntent, "Share Studio Card"))
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                launchChooser()
            } else {
                Handler(Looper.getMainLooper()).post { launchChooser() }
            }
        } catch (e: Exception) {
            showToast(context, "Failed to share: ${e.message}")
        }
    }

    /**
     * Sets the high-resolution bitmap directly as device wallpaper (Home, Lock, or Both).
     */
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
