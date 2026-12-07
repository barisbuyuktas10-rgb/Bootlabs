package com.bootlabs.optimizer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.bootlabs.optimizer.util.SystemTools
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FloatingHudService : Service() {

    private var windowManager: WindowManager? = null
    private var hudContainer: LinearLayout? = null
    private var hudText: TextView? = null
    private var stopFps: (() -> Unit)? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var currentFps = 60

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        createFloatingView()
    }

    private fun startForegroundNotification() {
        val channelId = "bootlabs_hud_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "BootLabs Canlı FPS HUD",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("BootLabs Gaming HUD Aktif")
                .setContentText("Canlı FPS, sıcaklık ve ping oyun üstünde gösteriliyor.")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("BootLabs Gaming HUD Aktif")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build()
        }
        startForeground(101, notification)
    }

    private fun createFloatingView() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val bg = GradientDrawable().apply {
            setColor(Color.parseColor("#CC0D1311"))
            cornerRadius = 28f
            setStroke(2, Color.parseColor("#00FF88"))
        }

        hudContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = bg
            setPadding(24, 12, 24, 12)
        }

        hudText = TextView(this).apply {
            text = "⚡ FPS: -- | --°C | -- ms"
            setTextColor(Color.parseColor("#00FF88"))
            textSize = 12f
        }
        hudContainer?.addView(hudText)

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 120
        }

        // Draggable floating HUD
        hudContainer?.setOnTouchListener(object : android.view.View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: android.view.View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(hudContainer, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager?.addView(hudContainer, params)

        stopFps = SystemTools.startFpsMonitor { fps ->
            currentFps = fps
        }

        serviceScope.launch {
            while (isActive) {
                val telemetry = SystemTools.getDeviceTelemetry(this@FloatingHudService)
                val ping = SystemTools.measurePingMs("www.roblox.com", 443)
                val pingStr = if (ping > 0) "${ping}ms" else "N/A"
                hudText?.text = "⚡ ${currentFps} FPS  •  ${telemetry.batteryTempC}°C  •  ${pingStr}"
                delay(1500)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopFps?.invoke()
        if (hudContainer != null) {
            windowManager?.removeView(hudContainer)
        }
    }
}
