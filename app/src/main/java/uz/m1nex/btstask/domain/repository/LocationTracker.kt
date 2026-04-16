package uz.m1nex.btstask.domain.repository

import kotlinx.coroutines.flow.Flow

interface LocationTracker {
    fun getLocationUpdates(): Flow<Pair<Double, Double>?>
}