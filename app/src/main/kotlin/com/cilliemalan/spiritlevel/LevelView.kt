package com.cilliemalan.spiritlevel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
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
        // The bubble's centre travels this far, so at the rim its edge
        // touches the circle rather than spilling over it.
        val travel = radius - bubbleRadius

        val level = tilt.degrees < LEVEL_THRESHOLD_DEGREES
        val accent = if (level) levelColor else bubbleColor
        val edge = tilt.mode == Tilt.Mode.EDGE

        // Guides: rim (45 degrees), rings at 15 and 30, crosshair, centre ring.
        canvas.drawCircle(cx, cy, radius, rimPaint)
        canvas.drawCircle(cx, cy, travel / 3f, guidePaint)
        canvas.drawCircle(cx, cy, travel * 2f / 3f, guidePaint)
        canvas.drawLine(cx - radius, cy, cx + radius, cy, guidePaint)
        canvas.drawLine(cx, cy - radius, cx, cy + radius, guidePaint)
        centerPaint.color = if (level && !edge) levelColor else guideColor
        canvas.drawCircle(cx, cy, bubbleRadius * 1.3f, centerPaint)

        // Targets on the rim for edge mode: a pair of ticks at each crosshair
        // end that the bubble sits between when that edge is level.
        val tickAngle = asin(bubbleRadius * 1.3f / travel)
        val tickInner = radius - bubbleRadius * 2f
        for (quarter in 0..3) {
            // Unit vector from the centre towards this crosshair end.
            val ax = if (quarter == 1) 1f else if (quarter == 3) -1f else 0f
            val ay = if (quarter == 0) -1f else if (quarter == 2) 1f else 0f
            val nearest = abs(tilt.x - ax) < 0.5f && abs(tilt.y - ay) < 0.5f
            centerPaint.color = if (level && edge && nearest) levelColor else guideColor
            for (side in intArrayOf(-1, 1)) {
                val c = cos(tickAngle)
                val s = sin(tickAngle) * side
                // The axis direction rotated by the tick angle.
                val dx = ax * c - ay * s
                val dy = ay * c + ax * s
                canvas.drawLine(
                    cx + dx * tickInner, cy + dy * tickInner,
                    cx + dx * radius, cy + dy * radius,
                    centerPaint,
                )
            }
        }

        // Bubble.
        bubblePaint.color = accent
        bubblePaint.alpha = 0xD0
        canvas.drawCircle(cx + tilt.x * travel, cy + tilt.y * travel, bubbleRadius, bubblePaint)

        // Readout, centred in the space between the circle and the bottom
        // edge (or beside it if the view is wider than it is tall), turned
        // in place so it reads upright for the edge the phone rests on.
        textPaint.color = accent
        textPaint.textSize = radius * 0.32f
        val text = "${tilt.degrees.roundToInt()}°"
        val metrics = textPaint.fontMetrics
        val baselineShift = -(metrics.ascent + metrics.descent) / 2f
        val textX: Float
        val textY: Float
        if (height >= width) {
            textX = cx
            textY = (cy + radius + height) / 2f
        } else {
            textX = (cx + radius + width) / 2f
            textY = cy
        }
        canvas.save()
        canvas.rotate(tilt.rotation.toFloat(), textX, textY)
        canvas.drawText(text, textX, textY + baselineShift, textPaint)
        canvas.restore()
    }

    private companion object {
        const val LEVEL_THRESHOLD_DEGREES = 1f
    }
}
