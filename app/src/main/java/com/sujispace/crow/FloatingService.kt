包 com.sujispace.crow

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
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import org.json.JSONObject
import java.net.URL
import java.util.Calendar

class FloatingService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var crow: CrowView
    private lateinit var bubble: TextView
    private lateinit var bubbleParams: WindowManager.LayoutParams

private val handler = Handler(Looper.getMainLooper())
    private var typingRunnable: Runnable? = null
    private var hideRunnable: Runnable? = null

    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var downTime = 0L
    private var moved = false
    private var lastTapTime = 0L
    private var lastLateAt = 0L

    private val crowParams by lazy {
        WindowManager.LayoutParams(
            200, 200,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60
            y = 380
        }
    }

    private val lateRunnable = object : Runnable {
        重写 fun run() {
            val cal = Calendar.getInstance()
            if (cal.get(Calendar.HOUR_OF_DAY) == 1 && System.currentTimeMillis() - lastLateAt > 30 * 60 * 1000L) {
                lastLateAt = System.currentTimeMillis()
                say(Says.lateNight.random())
            }
            handler.postDelayed(this, 60 * 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        crow = CrowView(this)
        crow.setOnTouchListener { _, ev -> onCrowTouch(ev) }
        wm.addView(crow, crowParams)

        bubble = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 14f
            setBackgroundColor(Color.parseColor("#B3161B1F"))
            setPadding(24, 14, 24, 14)
            visibility = View.GONE
        }
        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60
            y = 300
        }
        wm.addView(bubble, bubbleParams)

        startForegroundNotice()
        handler.postDelayed(lateRunnable, 5000)
    }

私有的 有趣的 onCrowTouch(ev: MotionEvent): Boolean {
        when(ev.actionMasked) {
MotionEvent.ACTION_DOWN -> {
downX = ev.rawX
downY = ev.rawY
startX = crowParams.x
startY = crowParams.y
downTime = System.currentTimeMillis()
moved = 错误
            }
MotionEvent.ACTION_MOVE -> {
值 dx = ev.rawX - downX
值 dy = ev.rawY - downY
如果 (Math.hypot(dx.toDouble(), dy.toDouble()) >40) {
                    如果 (!moved) {
                        moved = 正确
                        crow.shakeFace(700)
                    }
crowParams.x = (startX + dx).toInt()
crowParams.y = (startY + dy).toInt()
wm.updateViewLayout(crow, crowParams)
                }
            }
            MotionEvent.ACTION_UP -> {
                如果 (已移动) {
说(Says.shake.random())
                    后续隐藏气泡()
} 否则 如果 (System.currentTimeMillis() - downTime <300) {
当前值 = System.currentTimeMillis()
如果 (now - lastTapTime <300) {
lastTapTime =0升
查询天气()
                    } 否则 {
lastTapTime = 现在
                        crow.blink(150)
say(Says.tap.random())
                    }
隐藏气泡
