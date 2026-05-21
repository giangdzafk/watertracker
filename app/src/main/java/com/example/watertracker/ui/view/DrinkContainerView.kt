package com.example.watertracker.ui.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.sin

class DrinkContainerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // ── Callback ──────────────────────────────────────────────────────
    var onLevelChanged: ((level: Float) -> Unit)? = null

    // ── State ──────────────────────────────────────────────────────────
    // level: 0.0 (cạn) → 1.0 (đầy)
    private var waterLevel = 0.5f
    private var isDragging = false

    // ── Paints ────────────────────────────────────────────────────────
    private val paintContainer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFEEEEEE.toInt()
        style = Paint.Style.FILL
    }
    private val paintContainerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFDDDDDD.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val paintWater1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00C8D8.toInt()
        style = Paint.Style.FILL
    }
    private val paintWater2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF33D4E0.toInt()
        style = Paint.Style.FILL
    }
    private val paintHandle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(8f, 0f, 2f, 0x44000000)
    }
    private val paintHandleIcon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }

    // ── Wave animation ────────────────────────────────────────────────
    private var waveOffset = 0f
    private val waveAmplitude = 12f
    private val waveLength = 1.5f

    private val waveAnimator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3000
        repeatCount = android.animation.ValueAnimator.INFINITE
        interpolator = android.view.animation.LinearInterpolator()
        addUpdateListener {
            waveOffset = it.animatedFraction * width
            invalidate()
        }
    }

    // ── Container path ────────────────────────────────────────────────
    // Hình dạng: cốc hình thang (rộng trên, hẹp dưới hơn)
    private val containerPath = Path()
    private val clipPath = Path()

    private fun buildContainerPath(w: Float, h: Float) {
        val topPadding = h * 0.05f
        val bottomPadding = h * 0.02f
        val leftTop = w * 0.05f
        val rightTop = w * 0.95f
        val leftBottom = w * 0.12f
        val rightBottom = w * 0.88f
        val neckH = h * 0.08f  // phần cổ chai

        containerPath.reset()
        // Cổ chai (phần trên hẹp hơn)
        containerPath.moveTo(w * 0.3f, topPadding)
        containerPath.lineTo(w * 0.7f, topPadding)
        // Vai chai
        containerPath.quadTo(rightTop, topPadding + neckH, rightTop, topPadding + neckH * 2)
        // Thân phải
        containerPath.lineTo(rightBottom, h - bottomPadding)
        // Đáy
        containerPath.quadTo(w * 0.5f, h, leftBottom, h - bottomPadding)
        // Thân trái
        containerPath.lineTo(leftTop, topPadding + neckH * 2)
        // Vai trái
        containerPath.quadTo(leftTop, topPadding + neckH, w * 0.3f, topPadding)
        containerPath.close()

        // ClipPath = container path để clip nước bên trong
        clipPath.set(containerPath)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildContainerPath(w.toFloat(), h.toFloat())
        setLayerType(LAYER_TYPE_SOFTWARE, null) // cần cho setShadowLayer
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()

        // 1. Vẽ container (nền xám)
        canvas.drawPath(containerPath, paintContainer)
        canvas.drawPath(containerPath, paintContainerStroke)

        // 2. Tính Y của đường nước
        val containerTop    = h * 0.05f + h * 0.08f * 2
        val containerBottom = h - h * 0.02f
        val containerHeight = containerBottom - containerTop
        val waveY = containerBottom - containerHeight * waterLevel

        // 3. Clip vào container rồi vẽ nước
        canvas.save()
        canvas.clipPath(clipPath)

        // Vẽ sóng background (nhạt, lệch pha)
        drawWave(canvas, w, h, waveY + 6f, waveOffset * 0.7f, Math.PI.toFloat(), paintWater2)
        // Vẽ sóng foreground (đậm)
        drawWave(canvas, w, h, waveY, waveOffset, 0f, paintWater1)

        canvas.restore()

        // 4. Vẽ handle tròn tại đường sóng
        val handleR = 22f
        val handleX = w / 2f
        val handleY = waveY

        canvas.drawCircle(handleX, handleY, handleR, paintHandle)

        // Icon ▲▼ bên trong handle
        val arrowSize = 8f
        // Mũi tên lên
        canvas.drawLine(handleX, handleY - arrowSize - 2, handleX - 6f, handleY - 2f, paintHandleIcon)
        canvas.drawLine(handleX, handleY - arrowSize - 2, handleX + 6f, handleY - 2f, paintHandleIcon)
        // Mũi tên xuống
        canvas.drawLine(handleX, handleY + arrowSize + 2, handleX - 6f, handleY + 2f, paintHandleIcon)
        canvas.drawLine(handleX, handleY + arrowSize + 2, handleX + 6f, handleY + 2f, paintHandleIcon)
    }

    private fun drawWave(
        canvas: Canvas, w: Float, h: Float,
        baseY: Float, offset: Float, phase: Float,
        paint: Paint
    ) {
        val path = Path()
        path.moveTo(-offset, baseY)

        var x = -offset
        while (x <= w + offset) {
            val y = baseY + waveAmplitude * sin(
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

    // ── Touch — kéo handle ────────────────────────────────────────────

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val h = height.toFloat()
        val containerTop    = h * 0.05f + h * 0.08f * 2
        val containerBottom = h - h * 0.02f
        val containerHeight = containerBottom - containerTop
        val waveY = containerBottom - containerHeight * waterLevel
        val handleR = 40f  // vùng chạm rộng hơn để dễ kéo

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val dist = Math.abs(event.y - waveY)
                if (dist < handleR) { isDragging = true; return true }
            }
            MotionEvent.ACTION_MOVE -> {
                if (isDragging) {
                    val newY = event.y.coerceIn(containerTop, containerBottom)
                    waterLevel = ((containerBottom - newY) / containerHeight).coerceIn(0.02f, 1f)
                    onLevelChanged?.invoke(waterLevel)
                    invalidate()
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDragging = false
            }
        }
        return super.onTouchEvent(event)
    }

    // ── Public API ────────────────────────────────────────────────────

    /** Set level từ code (không trigger callback) */
    fun setLevel(level: Float) {
        waterLevel = level.coerceIn(0.02f, 1f)
        invalidate()
    }

    fun getLevel(): Float = waterLevel

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        waveAnimator.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        waveAnimator.cancel()
    }
}