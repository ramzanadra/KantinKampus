package com.ramza.kantinkampus.data.model

data class CartItem(
    val menu: MenuItem,
    var quantity: Int = 1
) {
    val subtotal: Double
        get() = menu.price * quantity
}
