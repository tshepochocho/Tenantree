package vc.codeblooded.tenantree.ui.widgets

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class ChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bars = mutableListOf<Float>()   // 0..1
    private val line = mutableListOf<Float>()   // 0..1
    private val labels = mutableListOf<String>()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 28f }

    fun setData(barValues: List<Float>, lineValues: List<Float>?, monthLabels: List<String>) {
        bars.clear(); labels.clear()
        val maxBar = max(1f, (barValues.maxOrNull() ?: 1f))
        bars.addAll(barValues.map { if (maxBar == 0f) 0f else it / maxBar })

        line.clear()
        if (lineValues != null && lineValues.isNotEmpty()) {
            val maxLine = max(1f, (lineValues.maxOrNull() ?: 1f))
            line.addAll(lineValues.map { if (maxLine == 0f) 0f else it / maxLine })
        }
        labels.addAll(monthLabels)
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)

        val w = width.toFloat()
        val h = height.toFloat()
        val pad = 40f
        val chartH = h - pad * 2
        val chartW = w - pad * 2


        val n = bars.size
        if (n == 0) return

        val gap = chartW / (n * 2f)
        val barW = gap

        // bars
        for (i in 0 until n) {
            val x = pad + gap + i * (gap * 2)
            val hFrac = bars[i]
            val top = pad + chartH * (1 - hFrac)
            c.drawRoundRect(x, top, x + barW, pad + chartH, 12f, 12f, barPaint)

            val lbl = labels.getOrNull(i) ?: ""
            val tw = textPaint.measureText(lbl)
            c.drawText(lbl, x + (barW - tw) / 2f, h - 8f, textPaint)
        }

        // line
        if (line.isNotEmpty()) {
            val path = Path()
            for (i in 0 until n) {
                val x = pad + gap + i * (gap * 2) + barW / 2f
                val y = pad + chartH * (1 - line.getOrElse(i) { 0f })
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            c.drawPath(path, linePaint)
        }
    }
}
