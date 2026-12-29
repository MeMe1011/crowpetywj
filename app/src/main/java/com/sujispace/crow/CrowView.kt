包

导入 android.content.Context
导入 android.graphics.Canvas
导入 android.graphics.Color
导入 android.graphics.Paint
导入 android.os.Handler
导入 android.os.Looper
导入 android.view.View

班级 CrowView(context: Context) : View(context) {

私有的值 paint = Paint(Paint.ANTI_ALIAS_FLAG)
私有的值 red = Color.parseColor("#E0261E")

私有的，是 blinkOn = 错误
    私人的 是 害怕 = 错误
私人的 是 scaredUntil =0私有值 handler = Handler(Looper.getMainLooper())

私有值 handler = Handler(Looper.getMainLooper())

私有值 blinkRunnable = 对象 : Runnable {
        覆盖 有趣 运行() {
值 wait = (值.等待).随机().转长整型()
值
                如果(!害怕) {
blinkOn = 正确
                    使无效()
                    handler.postDelayed({
blinkOn = 错误
                        使无效()
                    }, 150)
                }
handler.postDelayed(这个, wait +200)
}, 等待)
        }
    }

    初始化 {
handler.postDelayed(blinkRunnable,2000)
    }

    覆盖 有趣 onDetachedFromWindow() {
超级.onDetachedFromWindow()
handler.removeCallbacks(blinkRunnable)
    }

有趣 blink(ms: Long =150) {
blinkOn = 正确
        使无效()
handler.postDelayed({
blinkOn = 错误
            使无效()
}, 毫秒)
    }

有趣 shakeFace(ms: Long =700) {
害怕 = 正确
scaredUntil = 系统当前时间戳 + 毫秒
        使无效()
handler.postDelayed({
如果 (System.currentTimeMillis() >= scaredUntil) {
害怕 = 错误
                使无效()
            }
}, 毫秒)
    }

    覆盖 有趣 onDraw(canvas: Canvas) {
超级.onDraw(canvas)
值 w = width.toFloat()
值 h = height.toFloat()
如果 (w <=0f|| h <=0f) 返回

        // 通体黑的鸦身（圆润一团）
        paint.color = Color.parseColor("#111111")
画布.drawOval(w *0.12f，h *0.16f， w *0.88f，h *0.88f，油漆）
        // 头顶小尖角/耳朵
画布.drawCircle(w *0.30f，h *0.18f， w *0.10f，油漆）
画布.drawCircle(w *0.70f，h *0.18f， w *0.10f，油漆）
        // 胸腹的灰
        paint.color = Color.parseColor("#2B2B2B")
画布.drawOval(w *0.30f，h *0.52f， w *0.70f，h *0.86f，油漆）

        // 眼睛
paint.color = 红色
        如果 (害怕) {
            // 受惊的 ">" 眼（左）
值 lx = w *0.34f
值 ly = h *0.46f
值 s = w *0.075f
画布.drawRect(lx - s, ly - s *1.5f，lx - s *0.3f，ly - s，颜料）
画布.drawRect(lx - s *0.3f，ly - s，lx + s *0.4f，ly + s *0.4f，油漆）
画布.drawRect(lx - s *0.3f，ly + s *0.4f，lx - s，ly + s *1.5f，油漆）

值 rx = w *0.66f
值 ry = h *0.46f
画布.drawRect(rx + s *0.3f，ry - s *1.5f，rx + s，ry - s，paint）
画布.drawRect(rx - s *0.4f, ry - s, rx + s *0.3f，ry + s *0.4f，油漆）
画布.drawRect(rx + s *0.3f，ry + s *0.4f，rx + s，ry + s *1.5f，油漆）
} 否则，如果（blinkOn）为真{
            画布.drawRect(w *0.28f，h *0.44f， w *0.44f，h *0.48f，油漆）
画布.drawRect(w *0.56f，h *0.44f， w *0.72f，h *0.48f，油漆）
        } 否则 {
canvas.drawCircle(w *0.36f，h *0.46f， w *0.075f，油漆）
            画布.drawCircle(w *0.64f，h *0.46f， w *0.075f，油漆）
        }

        // 小喙
        paint.color = Color.parseColor("#3A3A3A")
        画布.drawRect(w * 0.46f，h *0.55f， w *0.54f，h *0.63f，油漆）
    }
ry}
