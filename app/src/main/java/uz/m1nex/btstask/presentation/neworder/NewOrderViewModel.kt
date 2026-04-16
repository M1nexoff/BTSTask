package uz.m1nex.btstask.presentation.neworder

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import uz.m1nex.btstask.core.mvi.BaseViewModel
import uz.m1nex.btstask.domain.model.OrderModel
import uz.m1nex.btstask.domain.usecase.CreateOrderUseCase
import javax.inject.Inject

@HiltViewModel
class NewOrderViewModel @Inject constructor(
    private val createOrderUseCase: CreateOrderUseCase
) : BaseViewModel<NewOrderContract.State, NewOrderContract.Event, NewOrderContract.Effect>() {

    private val _state = MutableStateFlow(NewOrderContract.State())
    override val state: StateFlow<NewOrderContract.State> = _state.asStateFlow()

    private val _effect = Channel<NewOrderContract.Effect>()
    override val effect: Flow<NewOrderContract.Effect> = _effect.receiveAsFlow()

    override fun eventDispatcher(event: NewOrderContract.Event) {
        when (event) {
            is NewOrderContract.Event.OnLocationNameChanged -> {
                _state.update { it.copy(locationName = event.name) }
            }
            is NewOrderContract.Event.OnMapClicked -> {
                _state.update { it.copy(selectedPoint = event.point) }
            }
            is NewOrderContract.Event.OnSubmitClicked -> submitOrder()
        }
    }

    private fun submitOrder() {
        val currentState = _state.value

        if (currentState.locationName.isBlank()) {
            sendEffect(NewOrderContract.Effect.ShowToast("Please enter a location name"))
            return
        }
        if (currentState.selectedPoint == null) {
            sendEffect(NewOrderContract.Effect.ShowToast("Please tap the map to select a destination"))
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val newOrder = OrderModel(
                orderId = 0,
                orderLocationName = currentState.locationName,
                destinationLat = currentState.selectedPoint.latitude,
                destinationLng = currentState.selectedPoint.longitude
            )

            createOrderUseCase(newOrder)

            _state.update { it.copy(isLoading = false, locationName = "", selectedPoint = null) }

            sendEffect(NewOrderContract.Effect.ShowToast("Order Created!"))
            sendEffect(NewOrderContract.Effect.NavigateBack)
        }
    }

    private fun sendEffect(effect: NewOrderContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}