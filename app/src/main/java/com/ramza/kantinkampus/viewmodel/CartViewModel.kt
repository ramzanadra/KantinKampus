package com.ramza.kantinkampus.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.ramza.kantinkampus.data.model.CartItem
import com.ramza.kantinkampus.data.model.MenuItem
import com.ramza.kantinkampus.data.repository.CartRepository

class CartViewModel(private val repository: CartRepository = CartRepository()) : ViewModel() {

    val cartItems: LiveData<List<CartItem>> = repository.cartItems

    fun addToCart(menu: MenuItem, quantity: Int = 1) {
        repository.addToCart(menu, quantity)
    }

    fun updateQuantity(menuId: String, newQuantity: Int) {
        repository.updateQuantity(menuId, newQuantity)
    }

    fun removeFromCart(menuId: String) {
        repository.removeFromCart(menuId)
    }

    fun clearCart() {
        repository.clearCart()
    }

    fun getTotalPrice(): Double {
        return repository.getTotal()
    }
}
