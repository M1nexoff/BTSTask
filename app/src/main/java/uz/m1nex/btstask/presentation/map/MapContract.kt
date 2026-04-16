package uz.m1nex.btstask.presentation.map

import uz.m1nex.btstask.core.mvi.UiEffect
import uz.m1nex.btstask.core.mvi.UiEvent
import uz.m1nex.btstask.core.mvi.UiState

interface MapContract {
    data class State(
        val isLoading: Boolean = true,
        val orderNumberText: String = "",
        val orderLocationName: String = "",
        val distanceText: String = "-- KM",
        val userLat: Double? = null,
        val userLng: Double? = null,
        val destLat: Double? = null,
        val destLng: Double? = null
    ) : UiState

    sealed interface Event : UiEvent {
        data class Initialize(
            val orderId: Int,
            val locationName: String,
            val destLat: Double,
            val destLng: Double
        ) : Event
        object OnBackClicked : Event
    }

    sealed interface Effect : UiEffect {
        object NavigateBack : Effect
        data class ShowToast(val message: String) : Effect
    }
}