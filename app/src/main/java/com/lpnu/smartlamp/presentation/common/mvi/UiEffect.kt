package com.lpnu.smartlamp.presentation.common.mvi

import com.lpnu.smartlamp.core.AppError

/** Спільний ефект для всіх екранів: показати повідомлення (Snackbar). */
sealed interface UiEffect {
    data class ShowMessage(val text: String) : UiEffect

    companion object {
        /** Технічні помилки -> «Something went wrong», бізнес-помилки -> зрозумілий текст. */
        fun error(error: AppError): UiEffect = ShowMessage(error.userMessage)
    }
}
