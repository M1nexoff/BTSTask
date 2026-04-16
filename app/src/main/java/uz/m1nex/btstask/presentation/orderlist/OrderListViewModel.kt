package uz.m1nex.btstask.presentation.orderlist

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import uz.m1nex.btstask.helper.calculateDistanceKm
import uz.m1nex.btstask.core.mvi.BaseViewModel
import uz.m1nex.btstask.domain.usecase.DeleteOrderUseCase
import uz.m1nex.btstask.domain.usecase.GetOrdersUseCase
import uz.m1nex.btstask.domain.usecase.TrackLocationUseCase
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class OrderListViewModel @Inject constructor(
    private val getOrdersUseCase: GetOrdersUseCase,
    private val deleteOrderUseCase: DeleteOrderUseCase,
    private val trackLocationUseCase: TrackLocationUseCase
) : BaseViewModel<OrderListContract.State, OrderListContract.Event, OrderListContract.Effect>() {

    companion object {
        private const val PAGE_SIZE = 20
    }

    private val _state = MutableStateFlow(OrderListContract.State())
    override val state: StateFlow<OrderListContract.State> = _state.asStateFlow()

    private val _effect = Channel<OrderListContract.Effect>()
    override val effect: Flow<OrderListContract.Effect> = _effect.receiveAsFlow()

    private val searchQueryFlow = MutableStateFlow("")

    private var currentLocation: Pair<Double, Double>? = null
    private var currentOffset = 0
    private var isPageLoading = false
    private var hasMoreItems = true

    private var isInitialized = false

    init {
        observeLocation()
        observeSearchQuery()
    }

    private fun observeLocation() {
        viewModelScope.launch {
            trackLocationUseCase().collect { location ->
                currentLocation = location
                isInitialized = true
                loadPage(reset = true)
            }
        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300L)
                .distinctUntilChanged()
                .collect {
                    if (isInitialized) loadPage(reset = true)
                }
        }
    }

    private fun loadPage(reset: Boolean = false) {
        val location = currentLocation ?: return
        if (!reset && (isPageLoading || !hasMoreItems)) return

        if (reset) {
            currentOffset = 0
            hasMoreItems = true
        }

        isPageLoading = true
        _state.update {
            it.copy(
                isLoading = reset && it.orders.isEmpty(),
                isLoadingMore = !it.orders.isEmpty() || !reset
            )
        }

        viewModelScope.launch {
            val newItems = getOrdersUseCase(
                query = searchQueryFlow.value,
                userLat = location.first,
                userLng = location.second,
                limit = PAGE_SIZE,
                offset = currentOffset
            )

            if (newItems.size < PAGE_SIZE) hasMoreItems = false
            currentOffset += newItems.size

            val uiModels = newItems.map { order ->
                val distKm = calculateDistanceKm(
                    lat1 = location.first,
                    lon1 = location.second,
                    lat2 = order.destinationLat,
                    lon2 = order.destinationLng
                )
                OrderUiModel(
                    order = order,
                    distanceText = String.format(Locale.US, "%.1f KM", distKm),
                    orderNumberText = "No. F1${order.orderId.toString().padStart(4, '0')}"
                )
            }

            val combined = if (reset) uiModels else _state.value.orders + uiModels
            _state.update {
                it.copy(
                    orders = combined,
                    isLoading = false,
                    isLoadingMore = false,
                    hasMoreItems = hasMoreItems
                )
            }
            isPageLoading = false
        }
    }

    override fun eventDispatcher(event: OrderListContract.Event) {
        when (event) {
            is OrderListContract.Event.ToggleSearch -> {
                val nowActive = !_state.value.isSearchActive
                _state.update { it.copy(isSearchActive = nowActive, searchQuery = "") }
                val previousQuery = searchQueryFlow.value
                searchQueryFlow.value = ""
                if (!nowActive && previousQuery.isEmpty()) loadPage(reset = true)
            }

            is OrderListContract.Event.OnSearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
                searchQueryFlow.value = event.query
            }

            is OrderListContract.Event.OnRefresh -> {
                if (isInitialized) {
                    loadPage(reset = true)
                }
            }

            is OrderListContract.Event.LoadMore -> loadPage(reset = false)

            is OrderListContract.Event.OnDelete -> deleteOrder(event.orderId)

            is OrderListContract.Event.OnOrderClicked -> {
                viewModelScope.launch {
                    _effect.send(
                        OrderListContract.Effect.NavigateToMap(
                            event.orderId, event.destLat, event.destLng
                        )
                    )
                }
            }
        }
    }

    private fun deleteOrder(orderId: Int) {
        viewModelScope.launch {
            deleteOrderUseCase(orderId)
            _state.update { it.copy(orders = it.orders.filter { m -> m.order.orderId != orderId }) }
            currentOffset = maxOf(0, currentOffset - 1)
            _effect.send(OrderListContract.Effect.ShowToast("Order deleted"))
        }
    }
}