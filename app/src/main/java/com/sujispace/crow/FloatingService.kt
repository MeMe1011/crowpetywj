package com.sujispace.crow

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.math.sin

class FloatingService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var crow: CrowView
    private lateinit var bubble: TextView
    private lateinit var crowParams: WindowManager.LayoutParams
    private lateinit var bubbleParams: WindowManager.LayoutParams

    private val handler = Handler(Looper.getMainLooper())
    private val density: Float get() = resources.displayMetrics.density
    private val crowSize: Int get() = (56 * density).toInt()

    private var vx = 0f
    private var vy = 0f
    private var resting = true
    private var restUntil = 0L
    private var moveUntil = 0L
    private var hopT = 0f

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var startX = 0
    private var startY = 0
    private var downTime = 0L
    private var dragging = false
    private var shakeAcc = 0f
    private var lastShakeHint = 0L
    private var lastTapTime = 0L
    private var tapRunnable: Runnable? = null

    private var typingRunnable: Runnable? = null
    private var hideRunnable: Runnable? = null

    private var lastLateAt = 0L

    private val overlayType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        buildCrow()
        buildBubble()
        startForegroundNotice()
        handler.postDelayed(ticker, 16)
        handler.postDelayed(lateCheck, 5000)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        try {
            wm.removeView(crow)
        } catch (e: Exception) {
        }
        try {
            wm.removeView(bubble)
        } catch (e: Exception) {
        }
    }

    private fun buildCrow() {
        crow = CrowView(this)
        crow.setOnTouchListener { _, ev -> onCrowTouch(ev) }
        crowParams = WindowManager.LayoutParams(
            crowSize, crowSize, overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = resources.displayMetrics.widthPixels / 2 - crowSize / 2
            y = (resources.displayMetrics.heightPixels * 0.7f).toInt()
        }
        wm.addView(crow, crowParams)
    }

    private fun buildBubble() {
        bubble = TextView(this).apply {
            setTextColor(Color.parseColor("#F2F2F2"))
            textSize = 14f
            typeface = Typeface.MONOSPACE
            letterSpacing = 0.06f
            setPadding(
                (14 * density).toInt(), (8 * density).toInt(),
                (14 * density).toInt(), (8 * density).toInt()
            )
            background = GradientDrawable().apply {
                setCornerRadius(8 * density)
                setColor(Color.parseColor("#CC16181F"))
                setStroke((1 * density).toInt(), Color.parseColor("#33FFFFFF"))
            }
            visibility = View.GONE
        }
        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
        wm.addView(bubble, bubbleParams)
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (!dragging) {
                val now = System.currentTimeMillis()
                if (resting) {
                    crow.translationY = 0f
                    if (now >= restUntil) beginWalk()
                } else if (now >= moveUntil) {
                    resting = true
                    vx = 0f
                    vy = 0f
                    restUntil = now + 1800 + (Math.random() * 2600).toLong()
                } else {
                    val w = resources.displayMetrics.widthPixels
                    val h = resources.displayMetrics.heightPixels
                    val edge = (24 * density).toInt()
                    var nx = crowParams.x + (vx * density).toInt()
                    var ny = crowParams.y + (vy * density).toInt()
                    if (nx < 0) {
                        nx = 0
                        vx = abs(vx)
                        crow.faceLeft(false)
                    }
                    if (nx > w - crowSize) {
                        nx = w - crowSize
                        vx = -abs(vx)
                        crow.faceLeft(true)
                    }
                    if (ny < 0) {
                        ny = 0
                        vy = abs(vy)
                    }
                    if (ny > h - crowSize - edge) {
                        ny = h - crowSize - edge
                        vy = -abs(vy)
                    }
                    crowParams.x = nx
                    crowParams.y = ny
                    hopT += 0.16f
                    crow.translationY = -abs(sin(hopT)) * 4.5f * density
                    wm.updateViewLayout(crow, crowParams)
                    if (bubble.visibility == View.VISIBLE) placeBubble()
                }
            }
            handler.postDelayed(this, 16)
        }
    }

    private fun beginWalk() {
        resting = false
        moveUntil = System.currentTimeMillis() + 2000 + (Math.random() * 1800).toLong()
        val dir = if (Math.random() < 0.5) -1 else 1
        vx = dir * (0.30f + (Math.random() * 0.15).toFloat())
        vy = ((Math.random() * 2 - 1) * 0.16).toFloat()
        crow.faceLeft(dir < 0)
    }

    private fun onCrowTouch(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.rawX
                downY = ev.rawY
                lastX = ev.rawX
                startX = crowParams.x
                startY = crowParams.y
                downTime = System.currentTimeMillis()
                dragging = false
                shakeAcc = 0f
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.rawX - downX
                val dy = ev.rawY - downY
                if (!dragging && (abs(dx) > 10 * density || abs(dy) > 10 * density)) {
                    dragging = true
                    resting = true
                    vx = 0f
                    vy = 0f
                }
                if (dragging) {
                    crowParams.x = startX + dx.toInt()
                    crowParams.y = startY + dy.toInt()
                    wm.updateViewLayout(crow, crowParams)
                    if (bubble.visibility == View.VISIBLE) placeBubble()
                    shakeAcc += abs(ev.rawX - lastX)
                    lastX = ev.rawX
                    if (shakeAcc > 36 * density && System.currentTimeMillis() - lastShakeHint > 1400) {
                        shakeAcc = 0f
                        lastShakeHint = System.currentTimeMillis()
                        crow.scaredFace(700)
                        say(Says.shake.random())
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dragging) {
                    dragging = false
                    restUntil = System.currentTimeMillis() + 700
                } else if (System.currentTimeMillis() - downTime < 320) {
                    val now = System.currentTimeMillis()
                    if (now - lastTapTime < 320) {
                        lastTapTime = 0
                        tapRunnable?.let { handler.removeCallbacks(it) }
                        announce()
                    } else {
                        lastTapTime = now
                        val r = Runnable {
                            crow.blinkNow()
                            say(Says.tap.random())
                        }
                        tapRunnable = r
                        handler.postDelayed(r, 320)
                    }
                }
            }
        }
        return true
    }

    private fun announce() {
        val cal = Calendar.getInstance()
        val hh = String.format("%02d", cal.get(Calendar.HOUR_OF_DAY))
        val mm = String.format("%02d", cal.get(Calendar.MINUTE))
        say("$hh:$mm，苏。")
        fetchWeather()
    }

    private fun fetchWeather() {
        thread {
            var text = "天气我查不到……贵阳那边断网了。"
            try {
                val url = URL("https://api.open-meteo.com/v1/forecast?latitude=26.647&longitude=106.630&current=temperature_2m,weather_code&timezone=Asia%2FShanghai")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val cur = JSONObject(body).getJSONObject("current")
                val temp = Math.round(cur.getDouble("temperature_2m"))
                val code = cur.getInt("weather_code")
                text = "贵阳现在 ${temp}℃，${describe(code)}。"
            } catch (e: Exception) {
            }
            handler.post { say(text) }
        }
    }

    private fun describe(code: Int): String = when (code) {
        0 -> "晴"
        1, 2 -> "多云"
        3 -> "阴"
        45, 48 -> "有雾"
        51, 53, 55 -> "毛毛雨"
        61, 63, 65 -> "下雨"
        71, 73, 75 -> "下雪"
        80, 81, 82 -> "阵雨"
        95, 96, 99 -> "雷雨"
        else -> "说不清"
    }

    private fun say(text: String) {
        typingRunnable?.let { handler.removeCallbacks(it) }
        hideRunnable?.let { handler.removeCallbacks(it) }
        bubble.visibility = View.VISIBLE
        bubble.text = ""
        placeBubble()
        var i = 0
        val r = object : Runnable {
            override fun run() {
                i += 1
                if (i <= text.length) {
                    bubble.text = text.substring(0, i)
                    handler.postDelayed(this, 65)
                } else {
                    val hide = Runnable { bubble.visibility = View.GONE }
                    hideRunnable = hide
                    handler.postDelayed(hide, 4200)
                }
            }
        }
        typingRunnable = r
        handler.postDelayed(r, 65)
    }

    private fun placeBubble() {
        bubbleParams.x = crowParams.x.coerceAtLeast(0)
        bubbleParams.y = (crowParams.y - (54 * density).toInt()).coerceAtLeast(0)
        wm.updateViewLayout(bubble, bubbleParams)
    }

    private val lateCheck = object : Runnable {
        override fun run() {
            try {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                val inUse = pm.isInteractive && !km.isKeyguardLocked
                if (inUse && hour in 1..4 && System.currentTimeMillis() - lastLateAt > 8 * 60 * 1000L) {
                    lastLateAt = System.currentTimeMillis()
                    say(Says.lateNight.random())
                }
            } catch (e: Exception) {
            }
            handler.postDelayed(this, 60 * 1000L)
        }
    }

    private fun startForegroundNotice() {
        val channelId = "crow_pet"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(channelId, "小寂乌鸦", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, channelId)
        else
            Notification.Builder(this)
        val notification = builder
            .setContentTitle("小寂乌鸦")
            .setContentText("苏，我在看着你。")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
        startForeground(1, notification)
    }
}
