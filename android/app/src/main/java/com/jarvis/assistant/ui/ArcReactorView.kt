package com.jarvis.assistant.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class ArcReactorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var rotationAngle = 0f
    private var pulseScale = 1.0f
    private var isListening = false
    private var isSpeaking = false

    private val cyanPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3300E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.FILL
    }

    private val orangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B00")
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private var animator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    init {
        startAnimations()
    }

    private fun startAnimations() {
        animator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 8000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                rotationAngle = it.animatedValue as Float
                invalidate()
            }
            start()
        }

        pulseAnimator = ValueAnimator.ofFloat(0.92f, 1.08f).apply {
            duration = 1200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener {
                pulseScale = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setState(listening: Boolean, speaking: Boolean) {
        this.isListening = listening
        this.isSpeaking = speaking
        animator?.duration = if (listening || speaking) 3000 else 8000
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val maxRadius = (min(cx, cy) - 10) * pulseScale

        // Outer Glow Ring
        canvas.drawCircle(cx, cy, maxRadius, glowPaint)
        canvas.drawCircle(cx, cy, maxRadius, cyanPaint)

        // Outer Rotating Segments
        canvas.save()
        canvas.rotate(rotationAngle, cx, cy)
        val outerTicks = 12
        for (i in 0 until outerTicks) {
            val angle = Math.toRadians((i * (360.0 / outerTicks)))
            val startX = cx + (maxRadius - 12) * cos(angle).toFloat()
            val startY = cy + (maxRadius - 12) * sin(angle).toFloat()
            val endX = cx + (maxRadius - 2) * cos(angle).toFloat()
            val endY = cy + (maxRadius - 2) * sin(angle).toFloat()
            canvas.drawLine(startX, startY, endX, endY, cyanPaint)
        }
        canvas.restore()

        // Middle Ring (Counter-rotating)
        val midRadius = maxRadius * 0.72f
        canvas.drawCircle(cx, cy, midRadius, cyanPaint)

        canvas.save()
        canvas.rotate(-rotationAngle * 1.5f, cx, cy)
        val midSegments = 6
        for (i in 0 until midSegments) {
            val rect = RectF(cx - midRadius, cy - midRadius, cx + midRadius, cy + midRadius)
            canvas.drawArc(rect, i * 60f + 10f, 40f, false, if (isSpeaking) orangePaint else cyanPaint)
        }
        canvas.restore()

        // Inner Reactor Core
        val innerRadius = maxRadius * 0.42f
        canvas.drawCircle(cx, cy, innerRadius, glowPaint)

        // Center Core Glow
        val coreRadius = innerRadius * 0.65f
        corePaint.color = if (isSpeaking) Color.parseColor("#FF6B00") else Color.parseColor("#00E5FF")
        canvas.drawCircle(cx, cy, coreRadius, corePaint)

        // Inner Triangle / Geometry
        canvas.save()
        canvas.rotate(rotationAngle * 0.5f, cx, cy)
        val triPath = Path()
        for (i in 0..2) {
            val a = Math.toRadians((i * 120.0 - 90.0))
            val px = cx + (coreRadius * 1.35f) * cos(a).toFloat()
            val py = cy + (coreRadius * 1.35f) * sin(a).toFloat()
            if (i == 0) triPath.moveTo(px, py) else triPath.lineTo(px, py)
        }
        triPath.close()
        canvas.drawPath(triPath, cyanPaint)
        canvas.restore()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
        pulseAnimator?.cancel()
    }
}
