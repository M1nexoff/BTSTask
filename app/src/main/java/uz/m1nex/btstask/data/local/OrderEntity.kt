package uz.m1nex.btstask.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import uz.m1nex.btstask.domain.model.OrderModel

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val orderId: Int,
    val orderLocationName: String,
    val destinationLat: Double,
    val destinationLng: Double
)

fun OrderEntity.toDomain(): OrderModel {
    return OrderModel(
        orderId = orderId,
        orderLocationName = orderLocationName,
        destinationLat = destinationLat,
        destinationLng = destinationLng
    )
}

fun OrderModel.toEntity(): OrderEntity {
    return OrderEntity(
        orderId = orderId,
        orderLocationName = orderLocationName,
        destinationLat = destinationLat,
        destinationLng = destinationLng
    )
}