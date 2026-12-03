package com.example.statusbar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class SignalView(c: Context, a: AttributeSet?) : View(c, a) {
    var bars = 3
        set(v) { field = v; invalidate() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F4F1") }

    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        // Antenna
        p.alpha = 255; p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.06f
        cv.drawLine(w * 0.02f, 0f, w * 0.12f, h * 0.35f, p)
        cv.drawLine(w * 0.22f, 0f, w * 0.12f, h * 0.35f, p)
        cv.drawLine(w * 0.12f, h * 0.35f, w * 0.12f, h * 0.85f, p)
        // Bars
        p.style = Paint.Style.FILL
        val heights = floatArrayOf(0.3f, 0.6f, 1f)
        val xs = floatArrayOf(0.30f, 0.52f, 0.74f)
        for (i in 0..2) {
            p.alpha = if (i < bars) 255 else 60
            cv.drawRect(w * xs[i], h * (1 - heights[i]), w * (xs[i] + 0.15f), h, p)
        }
    }
}
