package com.example.aimoverlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class AimOverlayView(context: Context) : View(context) {

    private var cueX = 360f
    private var cueY = 1200f
    private var targetX = 360f
    private var targetY = 700f

    private var draggingCue = false
    private var draggingTarget = false

    private val cuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF9800")
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val aimLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#00E6FF")
        strokeWidth = 5f
        pathEffect = DashPathEffect(floatArrayOf(24f, 14f), 0f)
    }

    private val bounceLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD000")
        strokeWidth = 4f
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            cueX = w * 0.5f
            cueY = h * 0.65f
            targetX = w * 0.5f
            targetY = h * 0.35f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawLine(cueX, cueY, targetX, targetY, aimLinePaint)

        val dx = targetX - cueX
        val dy = targetY - cueY
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = dx / len
        val ny = dy / len

        val bounceLen = 220f
        var bx = targetX + nx * bounceLen
        var by = targetY + ny * bounceLen

        var rnx = nx
        var rny = ny
        if (bx < 0f || bx > width) rnx = -rnx
        if (by < 0f || by > height) rny = -rny
        bx = (targetX + rnx * bounceLen).coerceIn(0f, width.toFloat())
        by = (targetY + rny * bounceLen).coerceIn(0f, height.toFloat())

        canvas.drawLine(targetX, targetY, bx, by, bounceLinePaint)

        canvas.drawCircle(cueX, cueY, 36f, cuePaint)
        canvas.drawCircle(targetX, targetY, 36f, targetPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                draggingCue = hypot(x - cueX, y - cueY) <= 75f
                draggingTarget = !draggingCue && hypot(x - targetX, y - targetY) <= 75f
                return draggingCue || draggingTarget
            }
            MotionEvent.ACTION_MOVE -> {
                if (draggingCue) {
                    cueX = x.coerceIn(0f, width.toFloat())
                    cueY = y.coerceIn(0f, height.toFloat())
                    invalidate()
                    return true
                }
                if (draggingTarget) {
                    targetX = x.coerceIn(0f, width.toFloat())
                    targetY = y.coerceIn(0f, height.toFloat())
                    invalidate()
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                draggingCue = false
                draggingTarget = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
