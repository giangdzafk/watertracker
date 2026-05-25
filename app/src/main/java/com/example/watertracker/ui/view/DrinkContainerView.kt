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
    private var waterLevel = 0.5f
    private var isDragging = false

    // ── Paints ────────────────────────────────────────────────────────
    private val paintContainer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF5F5F5.toInt()      // thân cốc (trắng nhạt)
        style = Paint.Style.FILL
    }
    private val paintContainerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFBBBBBB.toInt()      // viền cốc
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val paintRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFAAAAAA.toInt()      // miệng cốc (đậm hơn để có chiều sâu)
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeCap = Paint.Cap.ROUND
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
    // Hình dạng CỐC NƯỚC: miệng rộng ở trên, đáy hẹp hơn một chút, đáy bo tròn
    private val containerPath = Path()
    private val clipPath = Path()

    // Các hằng số tỉ lệ (% theo chiều rộng/cao của view)
    private val topPaddingRatio = 0.08f     // chừa khoảng trống phía trên cho miệng cốc
    private val bottomPaddingRatio = 0.05f  // chừa khoảng trống phía dưới
    private val leftTopRatio = 0.08f        // mép trái của miệng cốc
    private val rightTopRatio = 0.92f       // mép phải của miệng cốc
    private val leftBottomRatio = 0.20f     // mép trái của đáy cốc (hẹp hơn miệng)
    private val rightBottomRatio = 0.80f    // mép phải của đáy cốc

    private fun buildContainerPath(w: Float, h: Float) {
        val top = h * topPaddingRatio
        val bottom = h * (1 - bottomPaddingRatio)
        val leftTop = w * leftTopRatio
        val rightTop = w * rightTopRatio
        val leftBottom = w * leftBottomRatio
        val rightBottom = w * rightBottomRatio

        containerPath.reset()
        // Miệng cốc (cạnh trên)
        containerPath.moveTo(leftTop, top)
        containerPath.lineTo(rightTop, top)
        // Thành phải (chéo từ miệng xuống đáy)
        containerPath.lineTo(rightBottom, bottom)
        // Đáy cốc bo tròn
        containerPath.quadTo(w / 2f, bottom + h * 0.04f, leftBottom, bottom)
        // Thành trái (đáy lên miệng)
        containerPath.lineTo(leftTop, top)
        containerPath.close()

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

        // 1. Vẽ thân cốc
        canvas.drawPath(containerPath, paintContainer)
        canvas.drawPath(containerPath, paintContainerStroke)

        // 2. Tính Y của đường nước (giờ đo từ miệng cốc tới đáy cốc)
        val containerTop = h * topPaddingRatio
        val containerBottom = h * (1 - bottomPaddingRatio)
        val containerHeight = containerBottom - containerTop
        val waveY = containerBottom - containerHeight * waterLevel

        // 3. Clip vào thân cốc rồi vẽ nước bên trong
        canvas.save()
        canvas.clipPath(clipPath)

        // Sóng nền (nhạt, lệch pha)
        drawWave(canvas, w, h, waveY + 6f, waveOffset * 0.7f, Math.PI.toFloat(), paintWater2)
        // Sóng chính (đậm)
        drawWave(canvas, w, h, waveY, waveOffset, 0f, paintWater1)

        canvas.restore()

        // 4. Vẽ miệng cốc (vạch ngang đậm trên cùng) — tạo cảm giác cốc có độ dày
        val rimY = containerTop
        canvas.drawLine(w * leftTopRatio, rimY, w * rightTopRatio, rimY, paintRim)

        // 5. Vẽ handle tròn tại đường sóng
        val handleR = 22f
        val handleX = w / 2f
        val handleY = waveY

        canvas.drawCircle(handleX, handleY, handleR, paintHandle)

        // Icon ▲▼ bên trong handle
        val arrowSize = 8f
        canvas.drawLine(handleX, handleY - arrowSize - 2, handleX - 6f, handleY - 2f, paintHandleIcon)
        canvas.drawLine(handleX, handleY - arrowSize - 2, handleX + 6f, handleY - 2f, paintHandleIcon)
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
        val containerTop = h * topPaddingRatio
        val containerBottom = h * (1 - bottomPaddingRatio)
        val containerHeight = containerBottom - containerTop
        val waveY = containerBottom - containerHeight * waterLevel
        val handleR = 40f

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