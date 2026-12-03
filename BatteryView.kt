package com.example.statusbar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class BatteryView(c: Context, a: AttributeSet?) : View(c, a) {
    var segments = 3
        set(v) { field = v; invalidate() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F4F1") }

    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val body = w - w * 0.08f
        p.style = Paint.Style.STROKE; p.strokeWidth = h * 0.09f
        val s = p.strokeWidth / 2
        cv.drawRoundRect(s, s, body - s, h - s, h * 0.08f, h * 0.08f, p)
        p.style = Paint.Style.FILL
        cv.drawRect(body, h * 0.3f, w, h * 0.7f, p)
        val pad = h * 0.22f; val gap = h * 0.1f
        val sw = (body - 2 * pad - 2 * gap) / 3
        for (i in 0 until segments) {
            val l = pad + i * (sw + gap)
            cv.drawRect(l, pad, l + sw, h - pad, p)
        }
    }
}
