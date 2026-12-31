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
    private val ink = Color.parseColor("#000000")
    private val eyeRed = Color.parseColor("#FF2A2A")
    private val eyeDark = Color.parseColor("#C40000")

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

        val s = w / 76f

        fun box(x: Float, y: Float, ww: Float, hh: Float, c: Int) {
            paint.color = c
            canvas.drawRect(x * s, y * s, (x + ww) * s, (y + hh) * s, paint)
        }

        // 身体
        box(22f, 32f, 32f, 26f, ink)
        // 头
        box(26f, 14f, 22f, 20f, ink)
        // 喙
        box(46f, 20f, 10f, 6f, ink)
        // 尾羽
        box(8f, 40f, 16f, 10f, ink)
        // 脚
        box(28f, 56f, 5f, 10f, ink)
        box(38f, 56f, 5f, 10f, ink)

        // 眼睛
        if (scared) {
            // 受惊的 ">" 眼
            box(32f, 17f, 2f, 2f, eyeRed)
            box(34f, 19f, 2f, 2f, eyeRed)
            box(36f, 21f, 2f, 2f, eyeRed)
            box(32f, 23f, 2f, 2f, eyeRed)
            box(34f, 21f, 2f, 2f, eyeRed)
            box(36f, 19f, 2f, 2f, eyeRed)
        } else if (blinking) {
            // 眨眼：一条细缝
            box(33f, 20f, 6f, 2f, eyeDark)
        } else {
            // 正常红眼
            box(33f, 17f, 6f, 6f, eyeRed)
            box(34f, 18f, 4f, 4f, eyeDark)
        }

        if (lookLeft) canvas.restore()
    }
}
