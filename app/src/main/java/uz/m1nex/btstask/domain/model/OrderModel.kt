package uz.m1nex.btstask.domain.model

data class OrderModel (
    val orderId: Int,
    val orderLocationName: String,
    val destinationLat: Double,
    val destinationLng: Double
)