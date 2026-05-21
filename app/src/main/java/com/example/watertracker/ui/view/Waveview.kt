package com.example.watertracker.ui.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class WaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Sóng 1 — đậm (foreground)
    private val paintWave1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF33C8D6.toInt()
        style = Paint.Style.FILL
    }

    private val paintWave2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF66D6E0.toInt()
        style = Paint.Style.FILL
    }

    private val path1 = Path()
    private val path2 = Path()

    private var offset1 = 0f
    private var offset2 = 0f

    private val amplitude = 30f
    private val waveLength = 1.2f

    private val animator1 = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3500
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            offset1 = it.animatedFraction * width
            invalidate()
        }
    }

    // Animator 2 chạy ngược chiều → 2 sóng lệch nhau trông tự nhiên hơn
    private val animator2 = ValueAnimator.ofFloat(1f, 0f).apply {
        duration = 4500
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            offset2 = it.animatedFraction * width
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animator1.start()
        animator2.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator1.cancel()
        animator2.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawWave(canvas, path2, paintWave2, offset2, Math.PI.toFloat())
        drawWave(canvas, path1, paintWave1, offset1, 0f)
    }

    /**
     * Vẽ sóng fill từ đường sin XUỐNG ĐÁY View
     * → đặt View ở top màn hình = sóng nằm trên cùng
     */
    private fun drawWave(canvas: Canvas, path: Path, paint: Paint, offset: Float, phase: Float) {
        path.reset()
        path.moveTo(-offset, 0f)

        var x = -offset
        while (x <= width + offset) {
            val y = amplitude * Math.sin(
                (x / width * Math.PI * 2 * waveLength) + phase + (offset / width * Math.PI * 2)
            ).toFloat() + amplitude
            path.lineTo(x, y)
            x += 4f
        }

        path.lineTo(width + offset, height.toFloat())
        path.lineTo(-offset, height.toFloat())
        path.close()

        canvas.drawPath(path, paint)
    }
}