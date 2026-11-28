package com.ramza.kantinkampus.data.model

data class OrderItem(
    val menuId: String = "",
    val menuName: String = "",
    val priceAtOrder: Double = 0.0,
    val quantity: Int = 1,
    val subtotal: Double = 0.0,
    val imageUrl: String = ""
)
