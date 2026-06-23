package com.example.watertracker.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import kotlin.math.sin

class WaterLevelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // ── Colors ────────────────────────────────────────────────────────
    // Nền phía trên sóng: xanh nhạt
    private val colorAbove = 0xFFD4EEF7.toInt()
    // Khối nước bên dưới sóng: teal đậm
    private val paintWaterBody = Paint().apply {
        color = 0xFF00B9CA.toInt()
        style = Paint.Style.FILL
    }
    // Sóng foreground
    private val paintWave1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00C8D8.toInt()
        style = Paint.Style.FILL
    }
    // Sóng background (nhạt hơn)
    private val paintWave2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF4DD8E4.toInt()
        style = Paint.Style.FILL
    }

    // ── Wave animation ────────────────────────────────────────────────
    private var waveOffset1 = 0f
    private var waveOffset2 = 0f
    private val amplitude = 24f
    private val waveLength = 1.4f
    private val waveAnimator1 = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3500
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            waveOffset1 = it.animatedFraction * width
            invalidate()

        }
    }

    private val waveAnimator2 = ValueAnimator.ofFloat(1f, 0f).apply {
        duration = 5000
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { waveOffset2 = it.animatedFraction * width }
    }

    private var currentLevel = 0f
    private var levelAnimator: ValueAnimator? = null

    fun setWaterLevel(level: Float, animate: Boolean = true) {
        val target = level.coerceIn(0f, 1.05f)
        if (animate) {
            levelAnimator?.cancel()
            levelAnimator = ValueAnimator.ofFloat(currentLevel, target).apply {
                duration = 800
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    currentLevel = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            currentLevel = target
            invalidate()
        }
    }

    fun getCurrentLevel(): Float = currentLevel

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        waveAnimator1.start()
        waveAnimator2.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        waveAnimator1.cancel()
        waveAnimator2.cancel()
        levelAnimator?.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val waveY = h * (1f - currentLevel)
        canvas.drawColor(colorAbove)
        canvas.drawRect(0f, waveY, w, h, paintWaterBody)
        drawWavePath(canvas, paintWave2, waveOffset2, waveY, Math.PI.toFloat())
        drawWavePath(canvas, paintWave1, waveOffset1, waveY, 0f)
    }

    private fun drawWavePath(
        canvas: Canvas,
        paint: Paint,
        offset: Float,
        baseY: Float,
        phase: Float
    ) {
        val path = Path()
        val w = width.toFloat()
        val h = height.toFloat()

        path.moveTo(-offset, baseY)
        var x = -offset
        while (x <= w + offset) {
            val y = baseY + amplitude * sin(
                (x / w * Math.PI * 2 * waveLength) + phase + (offset / w * Math.PI * 2)
            ).toFloat()
            path.lineTo(x, y)
            x += 4f
        }

        path.lineTo(w + offset, h)
        path.lineTo(-offset, h)
        path.close()

        canvas.drawPath(path, paint)
    }
}