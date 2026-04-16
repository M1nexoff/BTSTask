package uz.m1nex.btstask.presentation.neworder

import com.yandex.mapkit.geometry.Point
import uz.m1nex.btstask.core.mvi.UiEffect
import uz.m1nex.btstask.core.mvi.UiEvent
import uz.m1nex.btstask.core.mvi.UiState

interface NewOrderContract {
    data class State(
        val isLoading: Boolean = false,
        val locationName: String = "",
        val selectedPoint: Point? = null
    ) : UiState

    sealed interface Event : UiEvent {
        data class OnLocationNameChanged(val name: String) : Event
        data class OnMapClicked(val point: Point) : Event
        object OnSubmitClicked : Event
    }

    sealed interface Effect : UiEffect {
        data class ShowToast(val message: String) : Effect
        object NavigateBack : Effect
    }
}