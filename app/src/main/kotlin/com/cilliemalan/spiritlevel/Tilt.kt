package com.cilliemalan.spiritlevel

import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * Where the bubble sits for a given gravity reading.
 *
 * @property degrees inclination from lying flat, screen up: 0 is flat, 90 is
 *   on edge, 180 is flat with the screen down.
 * @property x bubble offset along the screen's x axis (right is positive), as
 *   a fraction of the circle's radius in -1..1.
 * @property y bubble offset along the screen's y axis (down is positive), same
 *   units.
 */
data class Tilt(val degrees: Float, val x: Float, val y: Float) {
    companion object {
        val FLAT = Tilt(0f, 0f, 0f)

        /**
         * Converts an accelerometer/gravity reading in Android device
         * coordinates (x right, y towards the top edge, z out of the screen)
         * into a bubble position.
         *
         * The reading points away from the ground, so its projection onto the
         * screen points at the raised side, which is where a bubble floats
         * to. The distance from the centre is linear in the angle and reaches
         * the rim at 90 degrees; beyond that the bubble stays on the rim.
         */
        fun fromGravity(gx: Float, gy: Float, gz: Float): Tilt {
            val magnitude = sqrt(gx * gx + gy * gy + gz * gz)
            if (magnitude < 1e-6f) return FLAT

            val degrees = Math.toDegrees(
                acos((gz / magnitude).coerceIn(-1f, 1f).toDouble())
            ).toFloat()

            val planar = hypot(gx, gy)
            if (planar < 1e-6f) return Tilt(degrees, 0f, 0f)

            val distance = (degrees / 90f).coerceAtMost(1f)
            // Screen y grows downwards while device y grows towards the top.
            return Tilt(degrees, gx / planar * distance, -gy / planar * distance)
        }
    }
}
