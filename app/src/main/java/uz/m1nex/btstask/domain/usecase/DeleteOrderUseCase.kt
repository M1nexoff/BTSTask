package uz.m1nex.btstask.domain.usecase

import uz.m1nex.btstask.domain.repository.OrderRepository
import javax.inject.Inject

class DeleteOrderUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    suspend operator fun invoke(orderId: Int) {
        repository.deleteOrder(orderId)
    }
}