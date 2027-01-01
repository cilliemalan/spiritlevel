package com.cilliemalan.spiritlevel

import org.junit.Assert.assertEquals
import org.junit.Test

class TiltTest {
    private val g = 9.81f
    private val eps = 1e-3f

    private fun assertTilt(expectedDegrees: Float, expectedX: Float, expectedY: Float, actual: Tilt) {
        assertEquals("degrees", expectedDegrees, actual.degrees, 0.01f)
        assertEquals("x", expectedX, actual.x, eps)
        assertEquals("y", expectedY, actual.y, eps)
    }

    @Test
    fun flatPutsBubbleInCentre() {
        assertTilt(0f, 0f, 0f, Tilt.fromGravity(0f, 0f, g))
    }

    @Test
    fun standingUprightPutsBubbleAtTopOfScreen() {
        assertTilt(90f, 0f, -1f, Tilt.fromGravity(0f, g, 0f))
    }

    @Test
    fun upsideDownPutsBubbleAtBottomOfScreen() {
        assertTilt(90f, 0f, 1f, Tilt.fromGravity(0f, -g, 0f))
    }

    @Test
    fun rightEdgeRaisedPutsBubbleAtRight() {
        assertTilt(90f, 1f, 0f, Tilt.fromGravity(g, 0f, 0f))
    }

    @Test
    fun leftEdgeRaisedPutsBubbleAtLeft() {
        assertTilt(90f, -1f, 0f, Tilt.fromGravity(-g, 0f, 0f))
    }

    @Test
    fun distanceIsLinearInAngle() {
        // 45 degrees towards the top edge: halfway to the rim.
        assertTilt(45f, 0f, -0.5f, Tilt.fromGravity(0f, g, g))
    }

    @Test
    fun pastNinetyDegreesBubbleStaysOnRim() {
        assertTilt(135f, 0f, -1f, Tilt.fromGravity(0f, g, -g))
    }

    @Test
    fun faceDownReadsOneEighty() {
        assertEquals(180f, Tilt.fromGravity(0f, 0f, -g).degrees, 0.01f)
    }

    @Test
    fun magnitudeDoesNotMatter() {
        assertEquals(Tilt.fromGravity(1f, 2f, 3f).degrees, Tilt.fromGravity(10f, 20f, 30f).degrees, eps)
    }

    @Test
    fun zeroReadingIsTreatedAsFlat() {
        assertEquals(Tilt.FLAT, Tilt.fromGravity(0f, 0f, 0f))
    }
}
