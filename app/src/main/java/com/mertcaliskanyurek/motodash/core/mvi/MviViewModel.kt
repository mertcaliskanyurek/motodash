package com.mertcaliskanyurek.motodash.core.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class MviViewModel<S, I, E>(initialState: S) : ViewModel() {
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<E>(extraBufferCapacity = EFFECT_BUFFER_CAPACITY)
    val uiEffect: SharedFlow<E> = _uiEffect.asSharedFlow()

    abstract fun onIntent(intent: I)

    protected fun updateState(reducer: S.() -> S) {
        _uiState.update(reducer)
    }

    protected fun emitEffect(effect: E) {
        _uiEffect.tryEmit(effect)
    }

    private companion object {
        const val EFFECT_BUFFER_CAPACITY = 16
    }
}
