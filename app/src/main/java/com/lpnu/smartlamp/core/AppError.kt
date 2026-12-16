package com.lpnu.smartlamp.core

/**
 * Помилки, які бачить користувач.
 *  - бізнес-помилки (немає інтернету, хмару не налаштовано, пам'ять заповнена) — зрозумілий текст;
 *  - технічні (не розібрався JSON, HTTP 500, збій БД) — лише «Something went wrong»,
 *    а оригінальний виняток зі stacktrace іде в Logcat.
 */
sealed class AppError(val userMessage: String, val isTechnical: Boolean) {
    data object NoInternet : AppError("Немає з'єднання з інтернетом. Дані збережено і будуть надіслані пізніше", false)
    data object CloudNotConfigured : AppError("Хмару не налаштовано: додайте FIREBASE_DB_URL у local.properties", false)
    data object StorageFull : AppError("Пам'ять телефона майже заповнена: найстаріші записи видалено", false)
    data object ModelUnavailable : AppError("ML-модель недоступна: працює лише порогова логіка", false)
    data object BleNotConnected : AppError("Реле не підключено: команду не надіслано", false)
    data class Technical(val description: String) : AppError(GENERIC_MESSAGE, true)

    companion object {
        const val GENERIC_MESSAGE = "Something went wrong"
    }
}

/** Виняток, що несе [AppError]. Data-шар загортає в нього «сирі» винятки (IOException, SQLiteFullException…). */
class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.toString(), cause)

/** Будь-який виняток -> помилка для користувача. Невідомі винятки вважаються технічними. */
fun Throwable.toAppError(): AppError =
    (this as? AppException)?.error ?: AppError.Technical(this::class.simpleName ?: "Unknown")
