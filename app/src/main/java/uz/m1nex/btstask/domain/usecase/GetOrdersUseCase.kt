package uz.m1nex.btstask.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.m1nex.btstask.domain.model.OrderModel
import uz.m1nex.btstask.domain.repository.OrderRepository
import javax.inject.Inject

class GetOrdersUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(
        query: String,
        userLat: Double,
        userLng: Double,
        limit: Int,
        offset: Int
    ): List<OrderModel> = repository.getOrders(query, userLat, userLng, limit, offset)
}