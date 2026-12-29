package com.gameboost.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.gameboost.MainActivity
import com.gameboost.data.AppSettings
import com.gameboost.engine.ChargingEngine
import com.gameboost.engine.NetworkEngine
import com.gameboost.shizuku.ShizukuManager
import kotlinx.coroutines.*

class SidebarService : Service() {
    private var wm: WindowManager? = null
    private var view: View? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1002, buildNotification())
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        addSidebar()
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, "gameboost_sidebar")
            .setContentTitle("GameBoost Sidebar")
            .setContentText("Floating controls active")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }

    private fun addSidebar() {
        val ctx = this
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xCC000000.toInt())
            setPadding(24, 24, 24, 24)
        }

        root.addView(TextView(ctx).apply {
            text = "⚡ GameBoost"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            setPadding(0, 0, 0, 12)
        })

        fun addBtn(label: String, onClick: () -> Unit) {
            val b = Button(ctx).apply {
                text = label
                textSize = 12f
                setOnClickListener { onClick() }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
            root.addView(b, lp)
        }

        addBtn("🎮 Performance Mode") {
            ShizukuManager.run("cmd game set --mode 1")
        }
        addBtn("❄ AI Cooling") {
            AppSettings.setCooling(ctx, !AppSettings.isCooling(ctx))
        }
        addBtn("🔌 Bypass Charge") {
            val v = !AppSettings.isBypass(ctx)
            AppSettings.setBypass(ctx, v)
            if (v) ChargingEngine.enable() else ChargingEngine.disable()
        }
        addBtn("🌐 Fast DNS") {
            val v = !AppSettings.isDnsFast(ctx)
            AppSettings.setDnsFast(ctx, v)
            if (v) NetworkEngine.enableFastDns() else NetworkEngine.disableFastDns()
        }
        addBtn("📶 Ping Test") {
            scope.launch {
                val ms = NetworkEngine.pingShell()
                Toast.makeText(ctx, "Ping: $ms ms", Toast.LENGTH_SHORT).show()
            }
        }
        addBtn("❌ Close Sidebar") {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 32
            y = 200
        }

        root.setOnTouchListener(object : View.OnTouchListener {
            var initX = 0
            var initY = 0
            var touchX = 0f
            var touchY = 0f
            override fun onTouch(v: View?, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initX = params.x
                        initY = params.y
                        touchX = e.rawX
                        touchY = e.rawY
                        return false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initX + (e.rawX - touchX).toInt()
                        params.y = initY + (e.rawY - touchY).toInt()
                        wm?.updateViewLayout(view, params)
                        return true
                    }
                }
                return false
            }
        })

        view = root
        wm?.addView(root, params)
    }

    override fun onDestroy() {
        view?.let { runCatching { wm?.removeView(it) } }
        scope.cancel()
        super.onDestroy()
    }
}
