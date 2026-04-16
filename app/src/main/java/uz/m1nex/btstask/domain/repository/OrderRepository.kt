package uz.m1nex.btstask.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.m1nex.btstask.domain.model.OrderModel

interface OrderRepository {
    suspend fun getOrders(
        query: String,
        userLat: Double,
        userLng: Double,
        limit: Int,
        offset: Int
    ): List<OrderModel>
    suspend fun insertOrder(order: OrderModel)
    suspend fun deleteOrder(orderId: Int)
}