package com.lpnu.smartlamp.data.sensor

import android.content.Context
import android.hardware.Sensor
import com.lpnu.smartlamp.core.Logger
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Помічник (helpers/) для роботи з SensorManager.
 *
 * Перетворює "колбеки" SensorEventListener на Kotlin Flow:
 *  - коли хтось починає збирати Flow -> викликається registerListener();
 *  - коли збирання скасовують (наприклад, у onPause) -> спрацьовує awaitClose
 *    і викликається unregisterListener(). Так сенсор не працює у фоні.
 */
class SensorDataSource(context: Context, private val logger: Logger) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    /** Акселерометр: прискорення по осях X, Y, Z (м/с²), включно з гравітацією. */
    val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    /** Датчик наближення: відстань до об'єкта (см), values[0]. */
    val proximity: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    /**
     * Потік значень конкретного сенсора.
     * Кожен елемент — копія масиву event.values.
     */
    fun sensorFlow(
        sensor: Sensor?,
        delay: Int = SensorManager.SENSOR_DELAY_UI,
    ): Flow<FloatArray> = callbackFlow {
        if (sensor == null) {
            // Сенсора немає на пристрої — просто закриваємо потік без значень
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            // Викликається системою щоразу, коли змінюються показники сенсора
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                // values перевикористовується системою, тому відправляємо копію
                trySend(event.values.copyOf())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Зміна точності в цій роботі не використовується
            }
        }

        sensorManager.registerListener(listener, sensor, delay)
        logger.d(TAG, "registerListener -> ${sensor.name}")

        // Блок виконається, коли корутину-збирача скасують (onPause / закриття екрана)
        awaitClose {
            sensorManager.unregisterListener(listener)
            logger.d(TAG, "unregisterListener -> ${sensor.name}")
        }
    }

    companion object {
        const val TAG = "SmartLampSensors"
    }
}
