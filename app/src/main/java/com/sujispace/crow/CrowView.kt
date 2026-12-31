package com.sujispace.crow

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.View

class CrowView(context: Context) : View(context) {

    private val paint = Paint()
    private val ink = Color.parseColor("#0D0D10")
    private val inkSoft = Color.parseColor("#1C1C22")
    private val eyeRed = Color.parseColor("#FF2A2A")
    private val eyeDark = Color.parseColor("#A80000")

    private var blinking = false
    private var scared = false
    private var lookLeft = false

    private val handler = Handler(Looper.getMainLooper())

    private val blinkLoop = object : Runnable {
        override fun run() {
            if (!scared) blinkNow()
            handler.postDelayed(this, 2400 + (Math.random() * 3400).toLong())
        }
    }

    init {
        handler.postDelayed(blinkLoop, 1600)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacksAndMessages(null)
    }

    fun blinkNow() {
        blinking = true
        invalidate()
        handler.postDelayed({
            blinking = false
            invalidate()
        }, 150)
    }

    fun scaredFace(ms: Long) {
        scared = true
        invalidate()
        handler.postDelayed({
            scared = false
            invalidate()
        }, ms)
    }

    fun faceLeft(left: Boolean) {
        if (lookLeft != left) {
            lookLeft = left
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        if (lookLeft) {
            canvas.save()
            canvas.scale(-1f, 1f, w / 2f, h / 2f)
        }

        val u = w / 16f

        fun px(x: Float, y: Float, ww: Float, hh: Float, c: Int) {
            paint.color = c
            canvas.drawRect(x * u, y * u, (x + ww) * u, (y + hh) * u, paint)
        }

        // 尾巴
        px(11.6f, 6.2f, 4.0f, 1.4f, ink)
        // 身体
        px(4.2f, 5.4f, 8.0f, 7.2f, ink)
        // 头
        px(4.6f, 1.4f, 6.4f, 4.6f, ink)
        // 翅膀
        px(6.4f, 7.2f, 4.4f, 3.4f, inkSoft)
        // 腿
        px(5.6f, 12.4f, 0.9f, 2.4f, ink)
        px(9.2f, 12.4f, 0.9f, 2.4f, ink)
        // 喙（也是黑的）
        px(10.8f, 3.0f, 2.0f, 1.2f, ink)

        // 眼睛
        if (scared) {
            px(5.4f, 2.4f, 0.8f, 0.8f, eyeRed)
            px(6.0f, 3.0f, 0.8f, 0.8f, eyeRed)
            px(5.4f, 3.6f, 0.8f, 0.8f, eyeRed)
            px(8.6f, 2.4f, 0.8f, 0.8f, eyeRed)
            px(9.2f, 3.0f, 0.8f, 0.8f, eyeRed)
            px(8.6f, 3.6f, 0.8f, 0.8f, eyeRed)
        } else if (blinking) {
            px(5.4f, 3.1f, 1.4f, 0.4f, eyeDark)
            px(8.6f, 3.1f, 1.4f, 0.4f, eyeDark)
        } else {
            px(5.4f, 2.6f, 1.4f, 1.4f, eyeRed)
            px(8.6f, 2.6f, 1.4f, 1.4f, eyeRed)
            px(5.9f, 3.0f, 0.6f, 0.6f, eyeDark)
            px(9.1f, 3.0f, 0.6f, 0.6f, eyeDark)
        }

        if (lookLeft) canvas.restore()
    }
}
