package com.elytelabs.designstudio.core

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import java.io.Serializable

enum class TextAlignment(val gravity: Int) {
    LEFT(Gravity.START),
    CENTER(Gravity.CENTER_HORIZONTAL),
    RIGHT(Gravity.END)
}

enum class TextCasing(val label: String) {
    NORMAL("Normal"),
    ALL_CAPS("ALL CAPS"),
    TITLE_CASE("Title Case"),
    LOWERCASE("lowercase")
}

fun String.applyCasing(casing: TextCasing): String = when (casing) {
    TextCasing.NORMAL -> this
    TextCasing.ALL_CAPS -> this.uppercase()
    TextCasing.LOWERCASE -> this.lowercase()
    TextCasing.TITLE_CASE -> this.split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

data class TextStrokeConfig(
    val strokeWidthDp: Float = 0f,
    @param:ColorInt val strokeColor: Int = Color.BLACK,
    val isEnabled: Boolean = false
) : Serializable {
    fun applyTo(textView: TextView) {
        if (!isEnabled || strokeWidthDp <= 0f) {
            textView.setShadowLayer(0f, 0f, 0f, 0)
        } else {
            textView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            val density = textView.resources.displayMetrics.density
            val radius = (strokeWidthDp * density).coerceAtLeast(1f)
            textView.setShadowLayer(radius, 0f, 0f, strokeColor)
        }
    }
}

data class TextHighlightConfig(
    @param:ColorInt val backgroundColor: Int = Color.TRANSPARENT,
    val cornerRadiusDp: Float = 12f,
    val horizontalPaddingDp: Float = 16f,
    val verticalPaddingDp: Float = 8f,
    val isEnabled: Boolean = false
) : Serializable {
    fun applyTo(view: View) {
        if (!isEnabled || Color.alpha(backgroundColor) == 0) {
            view.background = null
        } else {
            val density = view.resources.displayMetrics.density
            val radiusPx = cornerRadiusDp * density
            val hPadPx = (horizontalPaddingDp * density).toInt()
            val vPadPx = (verticalPaddingDp * density).toInt()

            val drawable = GradientDrawable().apply {
                setColor(backgroundColor)
                cornerRadius = radiusPx
            }
            view.background = drawable
            view.setPadding(hPadPx, vPadPx, hPadPx, vPadPx)
        }
    }
}

data class TextEffectConfig(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isAllCaps: Boolean = false,
    val letterSpacing: Float = 0f,
    val lineSpacingMultiplier: Float = 1.0f,
    val shadowRadius: Float = 0f,
    val shadowDx: Float = 2f,
    val shadowDy: Float = 2f,
    @param:ColorInt val shadowColor: Int = "#80000000".toColorInt()
) : Serializable {
    fun applyTo(textView: TextView) {
        val style = when {
            isBold && isItalic -> Typeface.BOLD_ITALIC
            isBold -> Typeface.BOLD
            isItalic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        val currentTypeface = textView.typeface
        if (currentTypeface != null) {
            textView.setTypeface(currentTypeface, style)
        } else {
            textView.setTypeface(null, style)
        }

        if (isUnderline) {
            textView.paintFlags = textView.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        } else {
            textView.paintFlags = textView.paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
        }

        textView.isAllCaps = isAllCaps
        textView.letterSpacing = letterSpacing
        textView.setLineSpacing(0f, lineSpacingMultiplier)

        if (shadowRadius > 0f) {
            textView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            val density = textView.resources.displayMetrics.density
            val radiusPx = (shadowRadius * density).coerceAtLeast(1f)
            val dxPx = shadowDx * density
            val dyPx = shadowDy * density
            textView.setShadowLayer(radiusPx, dxPx, dyPx, shadowColor)
        } else {
            textView.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT)
        }
    }
}

data class TypographyConfig(
    @param:FontRes val fontResId: Int? = null,
    val fontName: String = "Default",
    @param:ColorInt val textColor: Int = Color.WHITE,
    val textSizeSp: Float = 20f,
    val alignment: TextAlignment = TextAlignment.CENTER,
    val casing: TextCasing = TextCasing.NORMAL,
    val effectConfig: TextEffectConfig = TextEffectConfig(),
    val strokeConfig: TextStrokeConfig = TextStrokeConfig(),
    val highlightConfig: TextHighlightConfig = TextHighlightConfig()
) : Serializable {

    fun applyTo(textView: TextView) {
        textView.textSize = textSizeSp
        textView.gravity = alignment.gravity
        textView.paint.shader = null
        textView.setTextColor(textColor)

        if (fontResId != null && fontResId != 0) {
            try {
                textView.typeface = ResourcesCompat.getFont(textView.context, fontResId)
            } catch (_: Exception) {
                textView.typeface = Typeface.DEFAULT
            }
        } else {
            textView.typeface = Typeface.DEFAULT
        }

        effectConfig.applyTo(textView)

        if (strokeConfig.isEnabled && strokeConfig.strokeWidthDp > 0f) {
            strokeConfig.applyTo(textView)
        }

        if (highlightConfig.isEnabled && Color.alpha(highlightConfig.backgroundColor) > 0) {
            highlightConfig.applyTo(textView)
        } else {
            textView.background = null
        }
    }
}

typealias TextTypographyConfig = TypographyConfig
