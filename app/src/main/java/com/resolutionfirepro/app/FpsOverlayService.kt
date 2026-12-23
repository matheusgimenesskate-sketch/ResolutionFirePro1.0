package com.resolutionfirepro.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import kotlin.math.roundToInt

class FpsOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var fpsView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var currentPackage: String = ""
    private var textSizeSp: Float = 14f
    private var refreshRate: Float = 60f
    private var running = false

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            updateFps()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val wm = resources.displayMetrics
        refreshRate = if (wm.refreshRate > 0f) wm.refreshRate else 60f
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pkg = intent?.getStringExtra(EXTRA_PACKAGE) ?: ""
        val size = intent?.getFloatExtra(EXTRA_SIZE, 14f) ?: 14f

        if (pkg.isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }

        currentPackage = pkg
        textSizeSp = size

        if (!canDrawOverlay()) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (fpsView == null) {
            addOverlay()
        } else {
            fpsView?.textSize = textSizeSp
        }

        if (!running) {
            running = true
            handler.post(updateRunnable)
        }

        return START_STICKY
    }

    private fun canDrawOverlay(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }

    private fun addOverlay() {
        val wm = windowManager ?: return
        val view = TextView(this).apply {
            text = "60 FPS"
            setTextColor(Color.parseColor("#90EE90"))
            textSize = textSizeSp
            setShadowLayer(3f, 0f, 0f, Color.BLACK)
            setPadding(16, 8, 16, 8)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 32
            y = 96
        }

        try {
            wm.addView(view, params)
            fpsView = view
        } catch (_: Exception) {
        }
    }

    private fun updateFps() {
        var fps = 0
        try {
            if (ShizukuManager.isServiceReady()) {
                val output = ShizukuManager.execShell("dumpsys SurfaceFlinger --latency")
                val lines = output.lines().filter { it.isNotBlank() }
                if (lines.size > 1) {
                    val refreshPeriod = lines[0].trim().toLongOrNull() ?: 0L
                    if (refreshPeriod > 0L) {
                        fps = (1_000_000_000.0 / refreshPeriod).roundToInt()
                    }
                }
            }
        } catch (_: Exception) {
        }

        if (fps <= 0 || fps > 240) {
            fps = refreshRate.roundToInt()
        }

        fpsView?.text = "$fps FPS"
    }

    private fun removeOverlay() {
        val view = fpsView
        val wm = windowManager
        if (view != null && wm != null) {
            try {
                wm.removeView(view)
            } catch (_: Exception) {
            }
        }
        fpsView = null
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(updateRunnable)
        removeOverlay()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Contador de FPS",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Resolution Fire Pro")
            .setContentText("Contador de FPS ativo")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "fps_overlay_channel"
        private const val NOTIFICATION_ID = 2002
        const val EXTRA_PACKAGE = "extra_package"
        const val EXTRA_SIZE = "extra_size"

        fun start(context: Context, packageName: String, size: Float) {
            val intent = Intent(context, FpsOverlayService::class.java).apply {
                putExtra(EXTRA_PACKAGE, packageName)
                putExtra(EXTRA_SIZE, size)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FpsOverlayService::class.java))
        }
    }
}
