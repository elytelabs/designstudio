package com.elytelabs.designstudio.ui.views

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import com.elytelabs.designstudio.core.FrameStyle
import kotlin.math.max

class AspectFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    var aspectRatio: Float = 0.8f
        set(value) {
            field = value
            requestLayout()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val maxWidth = MeasureSpec.getSize(widthMeasureSpec)
        val maxHeight = MeasureSpec.getSize(heightMeasureSpec)

        var finalWidth = maxWidth
        var finalHeight = (maxWidth / aspectRatio).toInt()

        if (finalHeight > maxHeight) {
            finalHeight = maxHeight
            finalWidth = (maxHeight * aspectRatio).toInt()
        }

        super.onMeasure(
            MeasureSpec.makeMeasureSpec(finalWidth, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(finalHeight, MeasureSpec.EXACTLY)
        )
    }
}

class VignetteOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var vignetteShader: RadialGradient? = null

    var vignetteAlpha: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            updateShader()
            invalidate()
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateShader()
    }

    private fun updateShader() {
        if (width <= 0 || height <= 0 || vignetteAlpha <= 0f) {
            vignetteShader = null
            return
        }
        val radius = max(width, height) * 0.75f
        val darkColor = Color.argb((vignetteAlpha * 255).toInt(), 0, 0, 0)
        vignetteShader = RadialGradient(
            width / 2f,
            height / 2f,
            radius,
            intArrayOf(0x00000000, darkColor),
            floatArrayOf(0.35f, 1.0f),
            Shader.TileMode.CLAMP
        )
        paint.shader = vignetteShader
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (vignetteAlpha > 0f && vignetteShader != null) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        }
    }
}

class FrameOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    var frameStyle: FrameStyle = FrameStyle.NONE
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0 || frameStyle == FrameStyle.NONE) return

        val density = resources.displayMetrics.density
        val inset = 18f * density

        when (frameStyle) {
            FrameStyle.MINIMAL_BORDER -> {
                paint.color = Color.argb(180, 255, 255, 255)
                paint.strokeWidth = 2.5f * density
                val r = 12f * density
                canvas.drawRoundRect(inset, inset, width - inset, height - inset, r, r, paint)
            }
            FrameStyle.DOUBLE_LINE -> {
                paint.color = Color.argb(190, 255, 255, 255)
                paint.strokeWidth = 2f * density
                canvas.drawRect(inset, inset, width - inset, height - inset, paint)
                val inset2 = inset + 4.5f * density
                paint.strokeWidth = 1.2f * density
                canvas.drawRect(inset2, inset2, width - inset2, height - inset2, paint)
            }
            FrameStyle.ORNATE_CORNERS -> {
                paint.color = Color.argb(235, 255, 215, 0)
                paint.strokeWidth = 3f * density
                val cLen = 28f * density
                canvas.drawLine(inset, inset, inset + cLen, inset, paint)
                canvas.drawLine(inset, inset, inset, inset + cLen, paint)
                canvas.drawLine(width - inset, inset, width - inset - cLen, inset, paint)
                canvas.drawLine(width - inset, inset, width - inset, inset + cLen, paint)
                canvas.drawLine(inset, height - inset, inset + cLen, height - inset, paint)
                canvas.drawLine(inset, height - inset, inset, height - inset - cLen, paint)
                canvas.drawLine(width - inset, height - inset, width - inset - cLen, height - inset, paint)
                canvas.drawLine(width - inset, height - inset, width - inset, height - inset - cLen, paint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(235, 255, 215, 0)
                    style = Paint.Style.FILL
                }
                val dotR = 2.5f * density
                canvas.drawCircle(inset + 4f * density, inset + 4f * density, dotR, dotPaint)
                canvas.drawCircle(width - inset - 4f * density, inset + 4f * density, dotR, dotPaint)
                canvas.drawCircle(inset + 4f * density, height - inset - 4f * density, dotR, dotPaint)
                canvas.drawCircle(width - inset - 4f * density, height - inset - 4f * density, dotR, dotPaint)
            }
            FrameStyle.GOLD_INSET -> {
                paint.color = Color.argb(210, 255, 215, 0)
                paint.strokeWidth = 2.5f * density
                val rectF = RectF(inset, inset, width - inset, height - inset)
                canvas.drawRoundRect(rectF, 14f * density, 14f * density, paint)
            }
            FrameStyle.ROYAL_DIAMOND -> {
                paint.color = Color.argb(220, 255, 215, 0)
                paint.strokeWidth = 1.8f * density
                val dSize = 12f * density
                canvas.drawLine(inset + dSize, inset, width - inset - dSize, inset, paint)
                canvas.drawLine(inset + dSize, height - inset, width - inset - dSize, height - inset, paint)
                canvas.drawLine(inset, inset + dSize, inset, height - inset - dSize, paint)
                canvas.drawLine(width - inset, inset + dSize, width - inset, height - inset - dSize, paint)

                fun drawDiamond(cx: Float, cy: Float) {
                    val path = Path().apply {
                        moveTo(cx, cy - dSize * 0.7f)
                        lineTo(cx + dSize * 0.7f, cy)
                        lineTo(cx, cy + dSize * 0.7f)
                        lineTo(cx - dSize * 0.7f, cy)
                        close()
                    }
                    canvas.drawPath(path, paint)
                }
                drawDiamond(inset + dSize * 0.5f, inset + dSize * 0.5f)
                drawDiamond(width - inset - dSize * 0.5f, inset + dSize * 0.5f)
                drawDiamond(inset + dSize * 0.5f, height - inset - dSize * 0.5f)
                drawDiamond(width - inset - dSize * 0.5f, height - inset - dSize * 0.5f)
            }
            FrameStyle.ARCH_FRAME -> {
                paint.color = Color.argb(210, 255, 255, 255)
                paint.strokeWidth = 2f * density
                val archR = 24f * density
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
                canvas.drawPath(path, paint)
            }
            FrameStyle.ORNATE_BRACKETS -> {
                paint.color = Color.argb(230, 255, 215, 0)
                paint.strokeWidth = 2f * density
                val cx = width / 2f
                val cyTop = inset + 6f * density
                val cyBot = height - inset - 6f * density

                canvas.drawLine(inset + 12f * density, cyTop, cx - 18f * density, cyTop, paint)
                canvas.drawLine(cx + 18f * density, cyTop, width - inset - 12f * density, cyTop, paint)

                canvas.drawLine(inset + 12f * density, cyBot, cx - 18f * density, cyBot, paint)
                canvas.drawLine(cx + 18f * density, cyBot, width - inset - 12f * density, cyBot, paint)

                val d = 4f * density
                val topPath = Path().apply {
                    moveTo(cx, cyTop - d)
                    lineTo(cx + d, cyTop)
                    lineTo(cx, cyTop + d)
                    lineTo(cx - d, cyTop)
                    close()
                }
                canvas.drawPath(topPath, paint)

                val botPath = Path().apply {
                    moveTo(cx, cyBot - d)
                    lineTo(cx + d, cyBot)
                    lineTo(cx, cyBot + d)
                    lineTo(cx - d, cyBot)
                    close()
                }
                canvas.drawPath(botPath, paint)
            }
            FrameStyle.NONE -> {}
        }
    }
}
