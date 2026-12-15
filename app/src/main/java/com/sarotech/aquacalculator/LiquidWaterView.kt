package com.sarotech.aquacalculator

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.*

/** Lightweight animated water background. Uses Canvas only; no network or assets required. */
class LiquidWaterView(context: Context) : View(context) {
    private var phase = 0f
    private var accent = Color.rgb(55, 205, 220)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 9000L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { phase = it.animatedValue as Float; invalidate() }
    }

    fun setAccent(color: Int) { accent = color; invalidate() }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawColor(Color.rgb(5, 15, 25))
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(w * .78f, h * .18f, w * .9f,
                intArrayOf(withAlpha(accent, 65), Color.TRANSPARENT),
                null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, glow)

        // Deep water gradient
        paint.shader = LinearGradient(0f, 0f, w, h,
            intArrayOf(Color.rgb(6, 25, 39), Color.rgb(7, 34, 49), Color.rgb(4, 14, 25)),
            null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        val layers = 4
        for (layer in 0 until layers) {
            val path = Path()
            val baseline = h * (.66f + layer * .085f)
            val amp = h * (.018f + layer * .008f)
            path.moveTo(0f, h)
            path.lineTo(0f, baseline)
            val step = 12f
            var x = 0f
            while (x <= w + step) {
                val t = x / w
                val y = baseline +
                    sin((t * 2.3 * PI + phase * 2 * PI + layer * .9)).toFloat() * amp +
                    sin((t * 5.2 * PI - phase * 2 * PI * .7 + layer)).toFloat() * amp * .34f
                path.lineTo(x, y)
                x += step
            }
            path.lineTo(w, h)
            path.close()
            val alpha = 25 + layer * 13
            paint.color = withAlpha(accent, alpha)
            paint.style = Paint.Style.FILL
            canvas.drawPath(path, paint)

            // Fine reflective contour
            val line = Path()
            x = 0f
            while (x <= w + step) {
                val t = x / w
                val y = baseline +
                    sin((t * 2.3 * PI + phase * 2 * PI + layer * .9)).toFloat() * amp +
                    sin((t * 5.2 * PI - phase * 2 * PI * .7 + layer)).toFloat() * amp * .34f
                if (x == 0f) line.moveTo(x, y) else line.lineTo(x, y)
                x += step
            }
            paint.color = withAlpha(Color.WHITE, 18 + layer * 4)
            paint.strokeWidth = 1.2f
            paint.style = Paint.Style.STROKE
            canvas.drawPath(line, paint)
            paint.style = Paint.Style.FILL
        }

        // Subtle moving highlights
        for (i in 0..5) {
            val cx = ((i * .23f + phase * .14f) % 1.15f) * w
            val cy = h * (.18f + (i % 3) * .12f)
            paint.color = withAlpha(Color.WHITE, 12)
            paint.strokeWidth = 1f
            canvas.drawLine(cx, cy, cx + w * .12f, cy - 2f, paint)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0,255) shl 24)
}
