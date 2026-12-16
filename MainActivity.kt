package com.zerorei.poolshot

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.MotionEvent
import android.widget.Toast
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(PoolView())
    }

    inner class PoolView : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var cue: Pair<Float, Float>? = null
        private var target: Pair<Float, Float>? = null
        private var pocket: Pair<Float, Float>? = null
        private var step = 0
        private var bank = false

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            c.drawColor(Color.rgb(22, 25, 30))
            val left = width * .08f
            val top = height * .18f
            val right = width * .92f
            val bottom = height * .72f

            p.color = Color.rgb(105, 63, 35)
            c.drawRoundRect(left-18, top-18, right+18, bottom+18, 24f, 24f, p)
            p.color = Color.rgb(16, 105, 68)
            c.drawRoundRect(left, top, right, bottom, 12f, 12f, p)

            val holes = listOf(left to top, (left+right)/2 to top, right to top,
                left to bottom, (left+right)/2 to bottom, right to bottom)
            p.color = Color.BLACK
            holes.forEach { c.drawCircle(it.first, it.second, 19f, p) }

            cue?.let { ball(c, it, Color.WHITE, "Б") }
            target?.let { ball(c, it, Color.YELLOW, "Ц") }
            pocket?.let { ball(c, it, Color.BLACK, "Л") }

            if (cue != null && target != null) {
                val a = cue!!; val b = target!!
                p.color = Color.WHITE; p.strokeWidth = 4f
                c.drawLine(a.first, a.second, b.first, b.second, p)
                if (pocket != null) {
                    val h = pocket!!
                    p.color = Color.YELLOW; p.strokeWidth = 3f
                    if (!bank) c.drawLine(b.first, b.second, h.first, h.second, p)
                    else drawBank(c, b, h, left, top, right, bottom)
                }
            }

            p.color = Color.WHITE; p.textSize = 34f; p.typeface = android.graphics.Typeface.DEFAULT_BOLD
            c.drawText("POOL SHOT HELPER", 28f, 58f, p)
            p.textSize = 23f; p.typeface = android.graphics.Typeface.DEFAULT
            val msg = when(step) {
                0 -> "Торкнись білої кулі"
                1 -> "Торкнись прицільної кулі"
                2 -> "Торкнись лузи"
                else -> "Готово. Натисни «Скинути» для нового удару"
            }
            c.drawText(msg, 28f, height * .80f, p)
            c.drawText(if (bank) "Відскок: УВІМКНЕНО" else "Відскок: ВИМКНЕНО", 28f, height*.85f, p)
            c.drawText("Кнопки: Скинути / Відскок", 28f, height*.90f, p)
        }

        private fun ball(c: Canvas, pt: Pair<Float,Float>, color: Int, label: String) {
            p.color = color; c.drawCircle(pt.first, pt.second, 14f, p)
            p.color = Color.BLACK; p.textSize = 16f
            c.drawText(label, pt.first-6, pt.second+5, p)
        }

        private fun drawBank(c: Canvas, b: Pair<Float,Float>, h: Pair<Float,Float>,
                             l: Float, t: Float, r: Float, bot: Float) {
            // Reflect the pocket across the nearest cushion to draw a one-cushion path.
            val distances = listOf(abs(h.second-t), abs(bot-h.second), abs(h.first-l), abs(r-h.first))
            val side = distances.indices.minByOrNull { distances[it] } ?: 0
            val reflected = when(side) {
                0 -> h.first to (2*t-h.second)
                1 -> h.first to (2*bot-h.second)
                2 -> (2*l-h.first) to h.second
                else -> (2*r-h.first) to h.second
            }
            val dx = reflected.first-b.first
            val dy = reflected.second-b.second
            val k = when {
                abs(dx) > abs(dy) && dx != 0f -> if (reflected.first < l) (l-b.first)/dx else if (reflected.first > r) (r-b.first)/dx else 1f
                dy != 0f -> if (reflected.second < t) (t-b.second)/dy else (bot-b.second)/dy
                else -> 1f
            }.coerceIn(0f,1f)
            val x = b.first + dx*k
            val y = b.second + dy*k
            p.color = Color.CYAN; p.strokeWidth = 3f
            c.drawLine(b.first,b.second,x,y,p)
            c.drawLine(x,y,h.first,h.second,p)
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.action == MotionEvent.ACTION_UP) {
                val l = width*.08f; val r=width*.92f; val t=height*.18f; val b=height*.72f
                if (e.y > height*.87f) {
                    if (e.x < width*.5f) { cue=null; target=null; pocket=null; step=0 }
                    else bank = !bank
                } else if (e.x in l..r && e.y in t..b) {
                    val point = e.x to e.y
                    when(step) {
                        0 -> { cue=point; step=1 }
                        1 -> { target=point; step=2 }
                        2 -> { pocket=point; step=3 }
                    }
                }
                invalidate()
                return true
            }
            return true
        }
    }
}
