package com.example.aimoverlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var aimView: AimOverlayView
    private lateinit var aimParams: WindowManager.LayoutParams
    private lateinit var bubble: Button
    private var state = 0 // 0 = off, 1 = edit, 2 = play

    private val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        addAimView()
        addBubble()
    }

    private fun startAsForeground() {
        val id = "aim_overlay_channel"
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(id, "Aim Overlay", NotificationManager.IMPORTANCE_LOW)
            )
            Notification.Builder(this, id)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        startForeground(
            1,
            builder.setContentTitle("AimOverlay")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build()
        )
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun addAimView() {
        aimParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            baseFlags,
            PixelFormat.TRANSLUCENT
        )
        aimView = AimOverlayView(this)
        aimView.visibility = View.GONE
        windowManager.addView(aimView, aimParams)
    }

    private fun addBubble() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 300
        }

        bubble = Button(this).apply {
            text = "AIM"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#CC1F2937"))
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        bubble.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = e.rawX
                    touchY = e.rawY
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - touchX).toInt()
                    val dy = (e.rawY - touchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) moved = true
                    params.x = startX + dx
                    params.y = startY + dy
                    windowManager.updateViewLayout(v, params)
                }
                MotionEvent.ACTION_UP -> if (!moved) nextState()
            }
            true
        }
        windowManager.addView(bubble, params)
    }

    private fun nextState() {
        state = (state + 1) % 3
        aimView.visibility = if (state == 0) View.GONE else View.VISIBLE
        if (state == 2) {
            aimParams.flags = baseFlags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            aimParams.alpha = 0.8f
        } else {
            aimParams.flags = baseFlags
            aimParams.alpha = 1f
        }
        windowManager.updateViewLayout(aimView, aimParams)
        bubble.text = when (state) {
            1 -> "LOCK"
            2 -> "OFF"
            else -> "AIM"
        }
    }

    override fun onDestroy() {
        windowManager.removeView(aimView)
        windowManager.removeView(bubble)
        super.onDestroy()
    }
}
