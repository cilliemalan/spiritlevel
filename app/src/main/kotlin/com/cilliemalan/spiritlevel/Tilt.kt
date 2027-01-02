package com.cilliemalan.spiritlevel

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * What the level shows for a given gravity reading.
 *
 * @property mode which kind of surface is being measured, see [Mode].
 * @property degrees the readout. In [Mode.FLAT] it is how far the screen is
 *   from horizontal (face up or face down). In [Mode.EDGE] it is how far the
 *   edge the phone rests on is from level, measured within the plane of the
 *   screen, so leaning the screen forwards or backwards does not change it.
 * @property x bubble offset along the screen's x axis (right is positive), as
 *   a fraction of the circle's radius in -1..1.
 * @property y bubble offset along the screen's y axis (down is positive), same
 *   units.
 * @property rotation clockwise rotation, in degrees (0, 90, 180 or 270), that
 *   makes the readout upright for the edge the phone rests on.
 */
data class Tilt(
    val mode: Mode,
    val degrees: Float,
    val x: Float,
    val y: Float,
    val rotation: Int,
) {
    enum class Mode {
        /** Lying on its back or its face: measures the surface underneath. */
        FLAT,

        /** Standing on one of its four edges: measures along that edge. */
        EDGE,
    }

    companion object {
        val FLAT = Tilt(Mode.FLAT, 0f, 0f, 0f, 0)

        /** Angle from horizontal at which the nearest plane changes. */
        private const val MODE_BOUNDARY_DEGREES = 45f

        /**
         * How far past a boundary the phone must go before the mode or the
         * readout rotation changes, so neither flickers when held near one.
         */
        private const val HYSTERESIS_DEGREES = 5f

        /**
         * Converts an accelerometer/gravity reading in Android device
         * coordinates (x right, y towards the top edge, z out of the screen)
         * into a readout and bubble position.
         *
         * The reading points away from the ground, so its projection onto the
         * screen points at the raised side, which is where a bubble floats
         * to. In flat mode the distance from the centre is linear in the
         * angle and reaches the rim at 45 degrees. In edge mode the bubble is
         * pinned to the rim and only slides around it.
         *
         * @param previous the result for the previous reading, if any. The
         *   mode and rotation are sticky relative to it.
         */
        fun fromGravity(gx: Float, gy: Float, gz: Float, previous: Tilt? = null): Tilt {
            val magnitude = sqrt(gx * gx + gy * gy + gz * gz)
            if (magnitude < 1e-6f) return previous ?: FLAT

            val inclination = Math.toDegrees(
                acos((gz / magnitude).coerceIn(-1f, 1f).toDouble())
            ).toFloat()
            // Face down counts as flat too.
            val fromFlat = min(inclination, 180f - inclination)

            val mode = when (previous?.mode) {
                null -> if (fromFlat >= MODE_BOUNDARY_DEGREES) Mode.EDGE else Mode.FLAT
                Mode.FLAT ->
                    if (fromFlat >= MODE_BOUNDARY_DEGREES + HYSTERESIS_DEGREES) Mode.EDGE else Mode.FLAT
                Mode.EDGE ->
                    if (fromFlat < MODE_BOUNDARY_DEGREES - HYSTERESIS_DEGREES) Mode.FLAT else Mode.EDGE
            }
            val previousRotation = previous?.rotation ?: 0

            val planar = hypot(gx, gy)
            if (planar < 1e-6f) return Tilt(Mode.FLAT, fromFlat, 0f, 0f, previousRotation)
            // Screen y grows downwards while device y grows towards the top.
            val dirX = gx / planar
            val dirY = -gy / planar

            if (mode == Mode.FLAT) {
                val distance = (fromFlat / MODE_BOUNDARY_DEGREES).coerceAtMost(1f)
                return Tilt(mode, fromFlat, dirX * distance, dirY * distance, previousRotation)
            }

            // Direction of "up" within the screen, clockwise from the top edge.
            val heading = Math.toDegrees(atan2(gx.toDouble(), gy.toDouble())).toFloat()
            val nearestQuarter = (heading / 90f).roundToInt() * 90
            val rotation =
                if (angleBetween(heading, previousRotation.toFloat()) <
                    MODE_BOUNDARY_DEGREES + HYSTERESIS_DEGREES
                ) {
                    previousRotation
                } else {
                    ((nearestQuarter % 360) + 360) % 360
                }
            return Tilt(mode, abs(heading - nearestQuarter), dirX, dirY, rotation)
        }

        /** Smallest absolute difference between two angles, in 0..180. */
        private fun angleBetween(a: Float, b: Float): Float {
            val d = abs(a - b) % 360f
            return if (d > 180f) 360f - d else d
        }
    }
}
