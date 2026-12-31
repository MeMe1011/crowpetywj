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
    private val black = Color.parseColor("#000000")
    private val red1 = Color.parseColor("#FF2A2A")
    private val red2 = Color.parseColor("#C40000")

    private var blinking = false
    private var scared = false
    private var lookLeft = false

    private val handler = Handler(Looper.getMainLooper())

    private val blinkLoop = object : Runnable {
        override fun run() {
            if (!scared) blinkNow()
            handler.postDelayed(this, 2500 + (Math.random() * 4000).toLong())
        }
    }

    init {
        handler.postDelayed(blinkLoop, 2000)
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

        val u = w / 76f

        fun px(x: Float, y: Float, ww: Float, hh: Float, c: Int) {
            paint.color = c
            canvas.drawRect(x * u, y * u, (x + ww) * u, (y + hh) * u, paint)
        }

        // 身体
        px(22f, 32f, 32f, 26f, black)
        // 头
        px(26f, 14f, 22f, 20f, black)
        // 喙
        px(46f, 20f, 10f, 6f, black)
        // 尾
        px(8f, 40f, 16f, 10f, black)
        // 两只脚
        px(28f, 56f, 5f, 10f, black)
        px(38f, 56f, 5f, 10f, black)

        // 眼睛
        if (scared) {
            val ex = 32f
            val ey = 17f
            px(ex + 0f, ey + 0f, 2f, 2f, red1)
            px(ex + 2f, ey + 2f, 2f, 2f, red1)
            px(ex + 4f, ey + 4f, 2f, 2f, red1)
            px(ex + 0f, ey + 6f, 2f, 2f, red1)
            px(ex + 2f, ey + 4f, 2f, 2f, red1)
            px(ex + 4f, ey + 2f, 2f, 2f, red1)
        } else if (blinking) {
            px(33f, 20f, 6f, 2f, red2)
        } else {
            px(33f, 17f, 6f, 6f, red1)
            px(34f, 18f, 4f, 4f, red2)
        }

        if (lookLeft) canvas.restore()
    }
}
