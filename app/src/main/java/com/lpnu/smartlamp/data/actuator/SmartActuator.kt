package com.lpnu.smartlamp.data.actuator

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.lpnu.smartlamp.core.Logger
import com.lpnu.smartlamp.domain.repository.ActuatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Л.Р. №4. Актуатор-сервіс: керує «виконавчими пристроями» смартфона.
 *  - ліхтарик (прожектор)  — CameraManager.setTorchMode();
 *  - вібрація              — VibratorManager (API 31+) або Vibrator (API < 31);
 *  - сирена                — ToneGenerator (звук тривоги без окремого аудіофайлу).
 *
 * Перед кожним викликом перевіряємо, чи є апаратна можливість (Error Handling):
 * в емуляторі спалаху немає, тому ліхтарик працює у віртуальному режимі (стан на екрані).
 */
class SmartActuator(context: Context, private val logger: Logger) : ActuatorRepository {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    /** Чи є на пристрої спалах камери. */
    val hasFlash: Boolean =
        appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)

    private val cameraManager: CameraManager? = appContext.getSystemService(CameraManager::class.java)

    /** Id камери зі спалахом або null (тоді ліхтарик віртуальний). */
    private val torchCameraId: String? = if (hasFlash) findTorchCamera() else null

    override val isTorchVirtual: Boolean get() = torchCameraId == null

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        legacyVibrator()
    }

    /** Чи є вібромотор (в емуляторі зазвичай false). */
    override val hasVibrator: Boolean = vibrator?.hasVibrator() == true

    private val _torchOn = MutableStateFlow(false)
    override val torchOn: StateFlow<Boolean> = _torchOn.asStateFlow()

    /** Система повідомляє про реальний стан ліхтарика (його може вимкнути й інший додаток). */
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) _torchOn.value = enabled
        }
    }

    private var toneGenerator: ToneGenerator? = null

    init {
        if (torchCameraId != null) {
            cameraManager?.registerTorchCallback(torchCallback, mainHandler)
        }
        logger.d(TAG, "SmartActuator: flash=$hasFlash (camera=$torchCameraId), vibrator=$hasVibrator")
    }

    /** Тривога: вібрація + сирена. Повертає короткий опис того, що спрацювало. */
    fun triggerAlarm(): String {
        val vibrated = vibrate()
        val siren = playSiren()
        return "вібрація: ${if (vibrated) "так" else "немає мотора"}, сирена: ${if (siren) "так" else "немає звуку"}"
    }

    /** Вібровідгук: тричі коротко-довго. */
    override fun vibrate(): Boolean {
        val v = vibrator
        if (v == null || !v.hasVibrator()) {
            logger.d(TAG, "Вібромотора немає — вібрацію пропущено")
            return false
        }
        val pattern = longArrayOf(0, 400, 200, 400, 200, 800)
        v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        logger.d(TAG, "Вібрація: ${pattern.joinToString()} мс")
        return true
    }

    /** Сирена 2 секунди через ToneGenerator (потік STREAM_ALARM). */
    override fun playSiren(): Boolean = try {
        toneGenerator?.release()
        val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        toneGenerator = tone
        tone.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, SIREN_MS)
        mainHandler.postDelayed({
            tone.release()
            if (toneGenerator === tone) toneGenerator = null
        }, SIREN_MS + 200L)
        logger.d(TAG, "Сирена: $SIREN_MS мс")
        true
    } catch (e: RuntimeException) {
        logger.e(TAG, "Сирена недоступна", e)
        false
    }

    /**
     * Ліхтарик. Повертає true, якщо керували справжнім спалахом,
     * false — якщо його немає і стан змінено лише віртуально.
     */
    override fun setTorch(on: Boolean): Boolean = toggleFlashlight(on)

    fun toggleFlashlight(status: Boolean): Boolean {
        val id = torchCameraId
        val cm = cameraManager
        if (id == null || cm == null) {
            _torchOn.value = status
            logger.d(TAG, "Ліхтарик (віртуальний): ${if (status) "ON" else "OFF"}")
            return false
        }
        return try {
            cm.setTorchMode(id, status)
            _torchOn.value = status
            logger.d(TAG, "Ліхтарик (камера $id): ${if (status) "ON" else "OFF"}")
            true
        } catch (e: CameraAccessException) {
            logger.e(TAG, "Ліхтарик недоступний", e)
            _torchOn.value = status
            false
        }
    }

    /** Звільнення ресурсів (викликається з ViewModel.onCleared). */
    override fun release() {
        if (_torchOn.value) toggleFlashlight(false)
        if (torchCameraId != null) cameraManager?.unregisterTorchCallback(torchCallback)
        toneGenerator?.release()
        toneGenerator = null
    }

    private fun findTorchCamera(): String? {
        val cm = cameraManager ?: return null
        return try {
            cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: CameraAccessException) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun legacyVibrator(): Vibrator? =
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    companion object {
        const val TAG = "SmartLampActuator"
        const val SIREN_MS = 2_000
    }
}
