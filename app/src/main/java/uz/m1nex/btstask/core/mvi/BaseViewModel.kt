package uz.m1nex.btstask.core.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

abstract class BaseViewModel<S : UiState, E : UiEvent, F : UiEffect> : ViewModel() {
    abstract val state: StateFlow<S>

    abstract val effect: Flow<F>

    abstract fun eventDispatcher(event: E)
}