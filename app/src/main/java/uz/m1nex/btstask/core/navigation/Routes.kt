package uz.m1nex.btstask.core.navigation

import kotlinx.serialization.Serializable

@Serializable
object MainScreenRoute

@Serializable
data class MapScreenRoute(
    val orderId: Int,
    val orderLocationName: String,
    val destinationLat: Double,
    val destinationLng: Double
)

@Serializable
object OrderListTab

@Serializable
object NewOrderTab

@Serializable
object ChatTab

@Serializable
object ProfileTab