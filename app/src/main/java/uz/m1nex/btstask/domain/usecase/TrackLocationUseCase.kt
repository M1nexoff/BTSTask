package uz.m1nex.btstask.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.m1nex.btstask.domain.repository.LocationTracker
import javax.inject.Inject

class TrackLocationUseCase @Inject constructor(
    private val locationTracker: LocationTracker
) {
    operator fun invoke(): Flow<Pair<Double, Double>?> {
        return locationTracker.getLocationUpdates()
    }
}