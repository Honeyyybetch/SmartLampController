package com.lpnu.smartlamp.data.error

import android.database.sqlite.SQLiteFullException
import com.google.gson.JsonParseException
import com.lpnu.smartlamp.core.AppError
import com.lpnu.smartlamp.core.AppException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Перетворює «сирі» винятки бібліотек на [AppException] з помилкою для користувача.
 * Оригінальний виняток зберігається як cause — його stacktrace пишеться в Logcat.
 */
object ErrorMapper {
    fun map(error: Throwable): AppException = when (error) {
        is AppException -> error
        is UnknownHostException, is ConnectException, is SocketTimeoutException -> AppException(AppError.NoInternet, error)
        is SQLiteFullException -> AppException(AppError.StorageFull, error)
        is HttpException -> AppException(AppError.Technical("HTTP ${error.code()}"), error)
        is JsonParseException -> AppException(AppError.Technical("JSON"), error)
        is IOException -> AppException(AppError.NoInternet, error)
        else -> AppException(AppError.Technical(error::class.simpleName ?: "Unknown"), error)
    }
}
