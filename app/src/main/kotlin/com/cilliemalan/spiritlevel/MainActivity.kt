package com.cilliemalan.spiritlevel

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import kotlin.math.exp

class MainActivity : Activity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var sensor: Sensor? = null
    private lateinit var levelView: LevelView

    private val gravity = FloatArray(3)
    private var lastTimestamp = 0L
    private var tilt: Tilt? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        levelView = LevelView(this).apply { keepScreenOn = true }
        setContentView(levelView)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        // The gravity sensor is already fused and steadier; fall back to the
        // raw accelerometer on devices without one.
        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onResume() {
        super.onResume()
        lastTimestamp = 0L
        sensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        // Low-pass filter with a fixed time constant, independent of the
        // sensor's actual delivery rate. The first sample is taken as-is.
        val alpha = if (lastTimestamp == 0L) {
            1f
        } else {
            val dt = (event.timestamp - lastTimestamp) / 1e9f
            1f - exp(-dt / SMOOTHING_SECONDS)
        }
        lastTimestamp = event.timestamp
        for (i in 0..2) {
            gravity[i] += alpha * (event.values[i] - gravity[i])
        }
        // The previous result is passed back in: the mode and the readout's
        // rotation are sticky relative to it.
        val next = Tilt.fromGravity(gravity[0], gravity[1], gravity[2], tilt)
        tilt = next
        levelView.tilt = next
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val SMOOTHING_SECONDS = 0.12f
    }
}
