package com.cilliemalan.spiritlevel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import kotlin.math.min
import kotlin.math.roundToInt

/** Draws the level: guide circle, bubble and the inclination readout. */
class LevelView(context: Context) : View(context) {

    var tilt: Tilt = Tilt.FLAT
        set(value) {
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private val guideColor = context.getColor(R.color.guide)
    private val faintColor = context.getColor(R.color.guide_faint)
    private val bubbleColor = context.getColor(R.color.bubble)
    private val levelColor = context.getColor(R.color.level)

    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = guideColor
    }
    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = faintColor
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = guideColor
    }
    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 8f * density
        val bubbleRadius = radius * 0.085f
        // The bubble's centre travels this far, so at 90 degrees its edge
        // touches the rim rather than spilling over it.
        val travel = radius - bubbleRadius

        val level = tilt.degrees < LEVEL_THRESHOLD_DEGREES
        val accent = if (level) levelColor else bubbleColor

        // Guides: rim (90 degrees), rings at 30 and 60, crosshair, centre ring.
        canvas.drawCircle(cx, cy, radius, rimPaint)
        canvas.drawCircle(cx, cy, travel / 3f, guidePaint)
        canvas.drawCircle(cx, cy, travel * 2f / 3f, guidePaint)
        canvas.drawLine(cx - radius, cy, cx + radius, cy, guidePaint)
        canvas.drawLine(cx, cy - radius, cx, cy + radius, guidePaint)
        centerPaint.color = if (level) levelColor else guideColor
        canvas.drawCircle(cx, cy, bubbleRadius * 1.3f, centerPaint)

        // Bubble.
        bubblePaint.color = accent
        bubblePaint.alpha = 0xD0
        canvas.drawCircle(cx + tilt.x * travel, cy + tilt.y * travel, bubbleRadius, bubblePaint)

        // Readout, centred in the space between the circle and the bottom
        // edge (or beside it if the view is wider than it is tall).
        textPaint.color = accent
        textPaint.textSize = radius * 0.32f
        val text = "${tilt.degrees.roundToInt()}°"
        val metrics = textPaint.fontMetrics
        val baselineShift = -(metrics.ascent + metrics.descent) / 2f
        if (height >= width) {
            val gapCenter = (cy + radius + height) / 2f
            canvas.drawText(text, cx, gapCenter + baselineShift, textPaint)
        } else {
            val gapCenter = (cx + radius + width) / 2f
            canvas.drawText(text, gapCenter, cy + baselineShift, textPaint)
        }
    }

    private companion object {
        const val LEVEL_THRESHOLD_DEGREES = 1f
    }
}
