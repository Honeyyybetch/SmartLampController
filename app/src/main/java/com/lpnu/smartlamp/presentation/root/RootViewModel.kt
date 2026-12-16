package com.lpnu.smartlamp.presentation.root

import androidx.lifecycle.viewModelScope
import com.lpnu.smartlamp.domain.system.SmartSystem
import com.lpnu.smartlamp.domain.system.SystemEvent
import com.lpnu.smartlamp.presentation.common.mvi.MviViewModel
import com.lpnu.smartlamp.presentation.common.mvi.UiEffect
import kotlinx.coroutines.launch

/**
 * Корінь: перемикання вкладок, життєвий цикл SmartSystem (старт/пауза)
 * і показ подій системи. Технічні помилки — «Something went wrong».
 */
class RootViewModel(private val system: SmartSystem) : MviViewModel<RootUiState, RootIntent, UiEffect>(RootUiState()) {

    init {
        viewModelScope.launch {
            system.events.collect { event ->
                when (event) {
                    is SystemEvent.Message -> sendEffect(UiEffect.ShowMessage(event.text))
                    is SystemEvent.Error -> sendEffect(UiEffect.error(event.error))
                }
            }
        }
        viewModelScope.launch { system.state.collect { s -> setState { copy(systemState = s.systemState) } } }
    }

    override fun onIntent(intent: RootIntent) {
        when (intent) {
            is RootIntent.SelectTab -> setState { copy(selectedTab = intent.tab) }
            RootIntent.AppStarted -> system.start()
            RootIntent.AppStopped -> system.stop()
        }
    }
}
