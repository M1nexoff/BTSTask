package uz.m1nex.btstask.presentation.map

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import uz.m1nex.btstask.helper.calculateDistanceKm
import uz.m1nex.btstask.core.mvi.BaseViewModel
import uz.m1nex.btstask.domain.usecase.TrackLocationUseCase
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val trackLocationUseCase: TrackLocationUseCase
) : BaseViewModel<MapContract.State, MapContract.Event, MapContract.Effect>() {

    private val _state = MutableStateFlow(MapContract.State())
    override val state: StateFlow<MapContract.State> = _state.asStateFlow()

    private val _effect = Channel<MapContract.Effect>()
    override val effect: Flow<MapContract.Effect> = _effect.receiveAsFlow()

    override fun eventDispatcher(event: MapContract.Event) {
        when (event) {
            is MapContract.Event.Initialize -> setupMapData(event)
            is MapContract.Event.OnBackClicked -> {
                viewModelScope.launch { _effect.send(MapContract.Effect.NavigateBack) }
            }
        }
    }

    private fun setupMapData(event: MapContract.Event.Initialize) {

        _state.update {
            it.copy(
                isLoading = false,
                orderNumberText = "Order No. F1${event.orderId.toString().padStart(4, '0')}",
                orderLocationName = event.locationName,
                destLat = event.destLat,
                destLng = event.destLng
            )
        }

        viewModelScope.launch {
            trackLocationUseCase().collect { locationCoords ->
                if (locationCoords != null) {

                    val distKm = calculateDistanceKm(
                        lat1 = locationCoords.first,
                        lon1 = locationCoords.second,
                        lat2 = event.destLat,
                        lon2 = event.destLng
                    )

                    _state.update {
                        it.copy(
                            userLat = locationCoords.first,
                            userLng = locationCoords.second,
                            distanceText = String.format(Locale.US, "%.1f KM", distKm)
                        )
                    }
                }
            }
        }
    }
}