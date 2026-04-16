package uz.m1nex.btstask.presentation.orderlist

import uz.m1nex.btstask.domain.model.OrderModel

data class OrderUiModel(
    val order: OrderModel,
    val distanceText: String,
    val orderNumberText: String
)
