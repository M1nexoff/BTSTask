package uz.m1nex.btstask.presentation.orderlist

import uz.m1nex.btstask.core.mvi.UiEffect
import uz.m1nex.btstask.core.mvi.UiEvent
import uz.m1nex.btstask.core.mvi.UiState

interface OrderListContract {
    data class State(
        val orders: List<OrderUiModel> = emptyList(),
        val isLoading: Boolean = true,
        val isLoadingMore: Boolean = false,
        val hasMoreItems: Boolean = true,
        val isSearchActive: Boolean = false,
        val searchQuery: String = ""
    ): UiState
    sealed interface Event : UiEvent {
        object ToggleSearch : Event
        data class OnSearchQueryChanged(val query: String) : Event
        data class OnDelete(val orderId: Int) : Event
        data class OnOrderClicked(val orderId: Int, val destLat: Double, val destLng: Double) : Event
        object LoadMore : Event
        object OnRefresh : Event
    }

    sealed interface Effect : UiEffect {
        data class NavigateToMap(val orderId: Int, val destLat: Double, val destLng: Double) : Effect
        data class ShowToast(val message: String) : Effect
    }
}