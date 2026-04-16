package uz.m1nex.btstask.domain.usecase

import uz.m1nex.btstask.domain.model.OrderModel
import uz.m1nex.btstask.domain.repository.OrderRepository
import javax.inject.Inject

class CreateOrderUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(order: OrderModel) {
        repository.insertOrder(order)
    }
}