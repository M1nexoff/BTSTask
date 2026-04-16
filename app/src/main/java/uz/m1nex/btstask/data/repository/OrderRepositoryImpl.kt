package uz.m1nex.btstask.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uz.m1nex.btstask.data.local.OrderDao
import uz.m1nex.btstask.data.local.toDomain
import uz.m1nex.btstask.data.local.toEntity
import uz.m1nex.btstask.domain.model.OrderModel
import uz.m1nex.btstask.domain.repository.OrderRepository
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val dao: OrderDao
) : OrderRepository {

    override suspend fun getOrders(
        query: String,
        userLat: Double,
        userLng: Double,
        limit: Int,
        offset: Int
    ): List<OrderModel> = dao.getOrders(query, userLat, userLng, limit, offset)
        .map { it.toDomain() }

    override suspend fun insertOrder(order: OrderModel) {
        dao.insertOrder(order.toEntity())
    }

    override suspend fun deleteOrder(orderId: Int) {
        dao.deleteOrderById(orderId)
    }
}