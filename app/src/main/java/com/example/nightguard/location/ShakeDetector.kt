// location/ShakeDetector.kt
package com.example.nightguard.location

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class ShakeDetector(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var onShake: (() -> Unit)? = null
    private var lastShakeTime: Long = 0

    fun startListening(onShakeTriggered: () -> Unit) {
        onShake = onShakeTriggered
        accelerometer?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
        onShake = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val currentEvent = event ?: return

        val gX = currentEvent.values[0] / SensorManager.GRAVITY_EARTH
        val gY = currentEvent.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = currentEvent.values[2] / SensorManager.GRAVITY_EARTH

        val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

        if (gForce > SHAKE_THRESHOLD_G) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > SHAKE_DEBOUNCE_MS) {
                lastShakeTime = now
                onShake?.invoke()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val SHAKE_THRESHOLD_G = 2.7f
        private const val SHAKE_DEBOUNCE_MS = 500L
    }
}