package com.cilliemalan.spiritlevel

import com.cilliemalan.spiritlevel.Tilt.Mode
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Test

class TiltTest {
    private val g = 9.81f
    private val eps = 1e-3f

    private fun rad(degrees: Float) = Math.toRadians(degrees.toDouble())

    /** Lying on its back, tipped [fromFlat] degrees with the top edge raised. */
    private fun tipped(fromFlat: Float, previous: Tilt? = null) =
        Tilt.fromGravity(0f, g * sin(rad(fromFlat)).toFloat(), g * cos(rad(fromFlat)).toFloat(), previous)

    /**
     * Standing on an edge with "up" pointing [heading] degrees clockwise from
     * the top edge, and the screen leaning [lean] degrees back from vertical.
     */
    private fun onEdge(heading: Float, lean: Float = 0f, previous: Tilt? = null): Tilt {
        val planar = g * cos(rad(lean)).toFloat()
        return Tilt.fromGravity(
            planar * sin(rad(heading)).toFloat(),
            planar * cos(rad(heading)).toFloat(),
            g * sin(rad(lean)).toFloat(),
            previous,
        )
    }

    private fun assertBubble(expectedX: Float, expectedY: Float, actual: Tilt) {
        assertEquals("x", expectedX, actual.x, eps)
        assertEquals("y", expectedY, actual.y, eps)
    }

    // Flat mode.

    @Test
    fun flatPutsBubbleInCentre() {
        val tilt = Tilt.fromGravity(0f, 0f, g)
        assertEquals(Mode.FLAT, tilt.mode)
        assertEquals(0f, tilt.degrees, 0.01f)
        assertBubble(0f, 0f, tilt)
    }

    @Test
    fun flatModeReadsAngleFromHorizontal() {
        val tilt = tipped(18f)
        assertEquals(Mode.FLAT, tilt.mode)
        assertEquals(18f, tilt.degrees, 0.01f)
    }

    @Test
    fun flatModeBubbleReachesRimAtFortyFiveDegrees() {
        // Top edge raised, so the bubble floats towards the top of the screen.
        assertBubble(0f, -0.4f, tipped(18f))
        assertBubble(0f, -0.8f, tipped(36f))
    }

    @Test
    fun flatModeBubbleFloatsTowardsRaisedSide() {
        val tilt = Tilt.fromGravity(g * sin(rad(9f)).toFloat(), 0f, g * cos(rad(9f)).toFloat())
        assertBubble(0.2f, 0f, tilt)
    }

    @Test
    fun faceDownIsFlatToo() {
        val tilt = Tilt.fromGravity(0f, 0f, -g)
        assertEquals(Mode.FLAT, tilt.mode)
        assertEquals(0f, tilt.degrees, 0.01f)
        assertBubble(0f, 0f, tilt)
    }

    @Test
    fun faceDownReadsAngleFromHorizontal() {
        val tilt = tipped(180f - 18f)
        assertEquals(Mode.FLAT, tilt.mode)
        assertEquals(18f, tilt.degrees, 0.01f)
        assertBubble(0f, -0.4f, tilt)
    }

    // Edge mode.

    @Test
    fun standingUprightIsLevelWithBubbleAtTop() {
        val tilt = Tilt.fromGravity(0f, g, 0f)
        assertEquals(Mode.EDGE, tilt.mode)
        assertEquals(0f, tilt.degrees, 0.01f)
        assertBubble(0f, -1f, tilt)
    }

    @Test
    fun eachEdgeIsLevelWithBubbleOnItsCrosshairEnd() {
        assertBubble(1f, 0f, Tilt.fromGravity(g, 0f, 0f))
        assertBubble(0f, 1f, Tilt.fromGravity(0f, -g, 0f))
        assertBubble(-1f, 0f, Tilt.fromGravity(-g, 0f, 0f))
        for (tilt in listOf(
            Tilt.fromGravity(g, 0f, 0f),
            Tilt.fromGravity(0f, -g, 0f),
            Tilt.fromGravity(-g, 0f, 0f),
        )) {
            assertEquals(Mode.EDGE, tilt.mode)
            assertEquals(0f, tilt.degrees, 0.01f)
        }
    }

    @Test
    fun edgeModeReadsInclinationAlongTheEdge() {
        assertEquals(7f, onEdge(7f).degrees, 0.01f)
        assertEquals(7f, onEdge(-7f).degrees, 0.01f)
        assertEquals(7f, onEdge(90f + 7f).degrees, 0.01f)
        assertEquals(7f, onEdge(180f - 7f).degrees, 0.01f)
        assertEquals(7f, onEdge(-90f + 7f).degrees, 0.01f)
    }

    @Test
    fun edgeModeReadingIgnoresLeaningTheScreen() {
        for (lean in listOf(-30f, -10f, 0f, 10f, 30f)) {
            val tilt = onEdge(7f, lean)
            assertEquals(Mode.EDGE, tilt.mode)
            assertEquals("lean $lean", 7f, tilt.degrees, 0.01f)
        }
    }

    @Test
    fun edgeModeBubbleStaysOnRimWhenLeaning() {
        for (lean in listOf(-30f, 0f, 30f)) {
            val tilt = onEdge(7f, lean)
            assertEquals("lean $lean", 1f, hypot(tilt.x, tilt.y), eps)
            assertBubble(sin(rad(7f)).toFloat(), -cos(rad(7f)).toFloat(), tilt)
        }
    }

    @Test
    fun edgeModeReadingPeaksOnACorner() {
        assertEquals(44f, onEdge(44f).degrees, 0.01f)
        assertEquals(44f, onEdge(46f).degrees, 0.01f)
    }

    // Mode hysteresis.

    @Test
    fun firstReadingSwitchesModeAtFortyFiveDegrees() {
        assertEquals(Mode.FLAT, tipped(44f).mode)
        assertEquals(Mode.EDGE, tipped(46f).mode)
    }

    @Test
    fun flatModeSticksUntilFiftyDegrees() {
        val flat = tipped(10f)
        assertEquals(Mode.FLAT, tipped(49f, flat).mode)
        assertEquals(Mode.EDGE, tipped(51f, flat).mode)
    }

    @Test
    fun flatModeBubbleStaysOnRimPastFortyFiveDegrees() {
        val tilt = tipped(49f, tipped(10f))
        assertEquals(49f, tilt.degrees, 0.01f)
        assertBubble(0f, -1f, tilt)
    }

    @Test
    fun edgeModeSticksUntilFortyDegrees() {
        val edge = tipped(80f)
        assertEquals(Mode.EDGE, tipped(41f, edge).mode)
        assertEquals(Mode.FLAT, tipped(39f, edge).mode)
    }

    // Readout rotation.

    @Test
    fun readoutIsUprightForTheEdgeThePhoneRestsOn() {
        assertEquals(0, onEdge(0f).rotation)
        assertEquals(90, onEdge(90f).rotation)
        assertEquals(180, onEdge(180f).rotation)
        assertEquals(270, onEdge(-90f).rotation)
    }

    @Test
    fun rotationSticksUntilFiveDegreesPastTheCorner() {
        val upright = onEdge(0f)
        assertEquals(0, onEdge(49f, previous = upright).rotation)
        assertEquals(90, onEdge(51f, previous = upright).rotation)
        assertEquals(0, onEdge(-49f, previous = upright).rotation)
        assertEquals(270, onEdge(-51f, previous = upright).rotation)

        val onLeftEdge = onEdge(90f)
        assertEquals(90, onEdge(41f, previous = onLeftEdge).rotation)
        assertEquals(0, onEdge(39f, previous = onLeftEdge).rotation)

        val upsideDown = onEdge(180f)
        assertEquals(180, onEdge(-135f, previous = upsideDown).rotation)
        assertEquals(270, onEdge(-129f, previous = upsideDown).rotation)
    }

    @Test
    fun flatModeKeepsTheLastRotation() {
        val onLeftEdge = onEdge(90f)
        val flat = Tilt.fromGravity(0f, 1f, g, onLeftEdge)
        assertEquals(Mode.FLAT, flat.mode)
        assertEquals(90, flat.rotation)
        assertEquals(90, Tilt.fromGravity(0f, 0f, g, flat).rotation)
    }

    @Test
    fun rotationStartsAsPortrait() {
        assertEquals(0, Tilt.fromGravity(g, 0.5f, g * 3f).rotation)
    }

    // Degenerate input.

    @Test
    fun magnitudeDoesNotMatter() {
        assertEquals(Tilt.fromGravity(1f, 2f, 3f).degrees, Tilt.fromGravity(10f, 20f, 30f).degrees, eps)
    }

    @Test
    fun zeroReadingIsTreatedAsFlat() {
        assertEquals(Tilt.FLAT, Tilt.fromGravity(0f, 0f, 0f))
    }

    @Test
    fun zeroReadingKeepsThePreviousResult() {
        val previous = onEdge(90f)
        assertEquals(previous, Tilt.fromGravity(0f, 0f, 0f, previous))
    }
}
